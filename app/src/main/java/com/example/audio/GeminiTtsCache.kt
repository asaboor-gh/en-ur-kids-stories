package com.example.audio

import android.content.Context
import android.util.Log
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.security.MessageDigest
import java.util.LinkedHashMap

private const val CACHE_TAG = "GeminiTtsCache"
private const val LEGACY_CACHE_DIR_NAME = "gemini_tts_cache"
private const val CACHE_DIR_NAME = "gemini_tts_cache_v2"
private const val CACHE_KEY_PREFIX = "aoede_v1_"
private const val MAX_MEMORY_BYTES = 24 * 1024 * 1024 // 24 MB hot LRU in memory
private const val MAX_DISK_BYTES = 80L * 1024L * 1024L // 80 MB persistent LRU on disk (~28 min of speech)
private const val MAX_SINGLE_CLIP_BYTES = 3 * 1024 * 1024 // Up to ~3 MB per clip (~60s speech)
private const val HEADER_BYTES = 4 // Big-endian sampleRateHz

/**
 * Two-tier LRU cache (24 MB memory + 80 MB persistent disk in [Context.getCacheDir])
 * for synthesized Gemini Urdu PCM clips.
 *
 * Keeps API usage minimal across app restarts so letters, words, sentences, stories,
 * and "شاباش!" praise are synthesized at most once per device.
 */
class GeminiTtsCache(context: Context) {

    private val cacheDir = File(context.applicationContext.cacheDir, CACHE_DIR_NAME).apply {
        runCatching {
            val legacyDir = File(context.applicationContext.cacheDir, LEGACY_CACHE_DIR_NAME)
            if (legacyDir.exists()) legacyDir.deleteRecursively()
        }
        runCatching { mkdirs() }
    }
    private val memoryLock = Any()
    private val diskLock = Any()
    private var memoryBytesUsed = 0
    private val memoryCache = object : LinkedHashMap<String, GeminiAudioResult>(64, 0.75f, true) {}

    fun normalizeKey(urduText: String): String = Companion.normalizeKey(urduText, "ur-PK")

    fun normalizeKey(text: String, languageCode: String): String = Companion.normalizeKey(text, languageCode)

    fun getMemoryOnly(normalizedKey: String): GeminiAudioResult? = synchronized(memoryLock) {
        memoryCache[normalizedKey]
    }

    fun get(normalizedKey: String): GeminiAudioResult? {
        getMemoryOnly(normalizedKey)?.let { return it }
        val file = fileForKey(normalizedKey)
        val diskAudio = synchronized(diskLock) {
            if (!file.exists() || file.length() <= HEADER_BYTES) return@synchronized null
            runCatching {
                val bytes = file.readBytes()
                if (bytes.size <= HEADER_BYTES) return@runCatching null
                val sampleRate = ByteBuffer.wrap(bytes, 0, HEADER_BYTES).int
                if (sampleRate !in 8_000..48_000) return@runCatching null
                val pcm = bytes.copyOfRange(HEADER_BYTES, bytes.size)
                file.setLastModified(System.currentTimeMillis())
                GeminiAudioResult(pcmBytes = pcm, sampleRateHz = sampleRate)
            }.onFailure {
                Log.w(CACHE_TAG, "Failed reading cached clip; deleting corrupt entry")
                runCatching { file.delete() }
            }.getOrNull()
        } ?: return null

        putInMemory(normalizedKey, diskAudio)
        return diskAudio
    }

    fun has(normalizedKey: String): Boolean {
        if (getMemoryOnly(normalizedKey) != null) return true
        val file = fileForKey(normalizedKey)
        return synchronized(diskLock) {
            file.exists() && file.length() > HEADER_BYTES
        }
    }

    fun put(normalizedKey: String, audio: GeminiAudioResult) {
        val size = audio.pcmBytes.size
        if (size <= 0 || size > MAX_SINGLE_CLIP_BYTES) return
        putInMemory(normalizedKey, audio)
        val file = fileForKey(normalizedKey)
        synchronized(diskLock) {
            runCatching {
                if (!cacheDir.exists()) cacheDir.mkdirs()
                val temp = File(cacheDir, "${file.name}.tmp")
                FileOutputStream(temp).use { out ->
                    val header = ByteBuffer.allocate(HEADER_BYTES).putInt(audio.sampleRateHz).array()
                    out.write(header)
                    out.write(audio.pcmBytes)
                    out.flush()
                }
                if (file.exists()) {
                    file.delete()
                }
                if (!temp.renameTo(file)) {
                    temp.copyTo(file, overwrite = true)
                    temp.delete()
                }
                file.setLastModified(System.currentTimeMillis())
                evictDiskIfNeeded()
            }.onFailure { e ->
                Log.w(CACHE_TAG, "Failed writing TTS disk cache: ${e.message}")
            }
        }
    }

    private fun putInMemory(key: String, audio: GeminiAudioResult) {
        val size = audio.pcmBytes.size
        if (size <= 0 || size > MAX_SINGLE_CLIP_BYTES) return
        synchronized(memoryLock) {
            memoryCache.remove(key)?.let { memoryBytesUsed -= it.pcmBytes.size }
            while (memoryBytesUsed + size > MAX_MEMORY_BYTES && memoryCache.isNotEmpty()) {
                val eldest = memoryCache.entries.iterator()
                if (eldest.hasNext()) {
                    val entry = eldest.next()
                    memoryBytesUsed -= entry.value.pcmBytes.size
                    eldest.remove()
                }
            }
            memoryCache[key] = audio
            memoryBytesUsed += size
        }
    }

    private fun evictDiskIfNeeded() {
        val files = cacheDir.listFiles { f -> f.isFile && f.name.endsWith(".pcm") } ?: return
        var totalBytes = files.sumOf { it.length() }
        if (totalBytes <= MAX_DISK_BYTES) return
        val oldestFirst = files.sortedBy { it.lastModified() }
        for (file in oldestFirst) {
            if (totalBytes <= MAX_DISK_BYTES) break
            val len = file.length()
            if (runCatching { file.delete() }.getOrDefault(false)) {
                totalBytes -= len
            }
        }
    }

    private fun fileForKey(normalizedKey: String): File {
        return File(cacheDir, "${hashForNormalizedKey(normalizedKey)}.pcm")
    }

    fun clearMemory() {
        synchronized(memoryLock) {
            memoryCache.clear()
            memoryBytesUsed = 0
        }
    }

    fun diskCacheBytes(): Long = synchronized(diskLock) {
        val files = cacheDir.listFiles { f -> f.isFile && f.name.endsWith(".pcm") } ?: return@synchronized 0L
        files.sumOf { it.length() }
    }

    fun clearAll(): Int {
        clearMemory()
        return synchronized(diskLock) {
            val files = cacheDir.listFiles { f -> f.isFile && (f.name.endsWith(".pcm") || f.name.endsWith(".tmp")) }
                ?: return@synchronized 0
            var deleted = 0
            for (file in files) {
                if (runCatching { file.delete() }.getOrDefault(false)) {
                    deleted++
                }
            }
            deleted
        }
    }

    companion object {
        fun normalizeKey(text: String, languageCode: String = "ur-PK"): String {
            val isUrdu = languageCode.startsWith("ur", ignoreCase = true)
            return if (isUrdu) {
                UrduPronunciationHelper.vocalizeForTts(text)
                    .replace(Regex("\\s+"), " ")
                    .trim()
            } else {
                val cleaned = text.replace(Regex("\\s+"), " ").trim().lowercase()
                "en_v1_$languageCode:$cleaned"
            }
        }

        fun hashForNormalizedKey(normalizedKey: String): String {
            val digest = MessageDigest.getInstance("SHA-256")
                .digest((CACHE_KEY_PREFIX + normalizedKey).toByteArray(Charsets.UTF_8))
            return buildString(digest.size * 2) {
                for (b in digest) {
                    val v = b.toInt() and 0xFF
                    append("0123456789abcdef"[v ushr 4])
                    append("0123456789abcdef"[v and 0x0F])
                }
            }
        }

        fun hashForUrduText(urduText: String): String {
            return hashForNormalizedKey(normalizeKey(urduText))
        }
    }
}
