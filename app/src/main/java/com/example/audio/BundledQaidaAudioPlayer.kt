package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaDataSource
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.util.Log
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

private const val BUNDLED_TAG = "BundledQaidaAudio"
private const val BUNDLED_DIR = "qaida_audio"

/**
 * Plays pre-generated Gemini Urdu clips bundled inside `app/src/main/assets/qaida_audio/`.
 *
 * File names match the exact SHA-256 hash produced by [GeminiTtsCache.hashForUrduText],
 * so bundled assets, memory/disk cache, and the offline generator script always stay aligned.
 * If the folder is absent or empty, [has] cleanly returns false with zero I/O exceptions.
 */
class BundledQaidaAudioPlayer(context: Context) {

    private val assets = context.applicationContext.assets
    private val assetPathsByHash: Map<String, String> = runCatching {
        val supported = setOf("m4a", "ogg", "mp3", "wav")
        val entries = assets.list(BUNDLED_DIR).orEmpty()
        buildMap(entries.size) {
            for (name in entries) {
                val dot = name.lastIndexOf('.')
                if (dot <= 0) continue
                val ext = name.substring(dot + 1).lowercase()
                if (ext in supported) {
                    val hash = name.substring(0, dot).lowercase()
                    put(hash, "$BUNDLED_DIR/$name")
                }
            }
        }
    }.getOrDefault(emptyMap())

    private val playerLock = Any()
    @Volatile
    private var activePlayer: MediaPlayer? = null

    val bundledCount: Int get() = assetPathsByHash.size

    fun has(text: String, languageCode: String = "ur-PK"): Boolean {
        if (assetPathsByHash.isEmpty()) return false
        val clean = text.trim()
        if (clean.isBlank()) return false
        val hash = GeminiTtsCache.hashForNormalizedKey(GeminiTtsCache.normalizeKey(clean, languageCode))
        return assetPathsByHash.containsKey(hash)
    }

    fun stop() {
        val current = synchronized(playerLock) {
            val p = activePlayer
            activePlayer = null
            p
        }
        current?.let { player ->
            runCatching { if (player.isPlaying) player.stop() }
            runCatching { player.release() }
        }
    }

    suspend fun play(
        urduText: String,
        speedRate: Float = 1.0f,
        languageCode: String = "ur-PK",
        isStillCurrent: () -> Boolean
    ): Boolean {
        if (assetPathsByHash.isEmpty() || !isStillCurrent()) return false
        val hash = GeminiTtsCache.hashForNormalizedKey(GeminiTtsCache.normalizeKey(urduText, languageCode))
        val path = assetPathsByHash[hash] ?: return false

        val player = MediaPlayer()
        val registered = synchronized(playerLock) {
            if (isStillCurrent()) {
                activePlayer = player
                true
            } else {
                false
            }
        }
        if (!registered) {
            runCatching { player.release() }
            return false
        }

        val afd = runCatching { assets.openFd(path) }.getOrNull()
        return try {
            player.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            if (afd != null) {
                player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            } else {
                // Safe fallback if a build variant compresses asset files so openFd() is unavailable.
                val bytes = assets.open(path).use { it.readBytes() }
                player.setDataSource(ByteArrayMediaDataSource(bytes))
            }
            player.prepare()
            if (!isStillCurrent()) return false

            val clampedSpeed = speedRate.coerceIn(0.75f, 1.25f)
            val scaledDurationMs = (player.duration / clampedSpeed).toLong()
            val maxWaitMs = (scaledDurationMs + 1_500L).coerceIn(1_500L, 60_000L)

            val completed = withTimeoutOrNull(maxWaitMs) {
                suspendCancellableCoroutine<Boolean> { cont ->
                    // Register listeners BEFORE start()/playbackParams so short clips never miss completion.
                    player.setOnCompletionListener {
                        if (cont.isActive) cont.resume(true)
                    }
                    player.setOnErrorListener { _, what, extra ->
                        Log.w(BUNDLED_TAG, "MediaPlayer error for $path: what=$what extra=$extra")
                        if (cont.isActive) cont.resume(false)
                        true
                    }
                    cont.invokeOnCancellation {
                        runCatching { if (player.isPlaying) player.stop() }
                    }
                    if (!isStillCurrent()) {
                        if (cont.isActive) cont.resume(false)
                        return@suspendCancellableCoroutine
                    }
                    player.start()
                    if (clampedSpeed != 1.0f) {
                        runCatching {
                            player.playbackParams = PlaybackParams().setSpeed(clampedSpeed).setPitch(1.0f)
                        }
                    }
                }
            }
            completed ?: true
        } catch (e: Exception) {
            Log.w(BUNDLED_TAG, "Failed playing bundled clip $path: ${e.message}")
            false
        } finally {
            synchronized(playerLock) {
                if (activePlayer === player) {
                    activePlayer = null
                }
            }
            runCatching { if (player.isPlaying) player.stop() }
            runCatching { player.release() }
            runCatching { afd?.close() }
        }
    }

    private class ByteArrayMediaDataSource(private val data: ByteArray) : MediaDataSource() {
        override fun readAt(position: Long, buffer: ByteArray, offset: Int, size: Int): Int {
            if (position >= data.size) return -1
            val pos = position.toInt()
            val count = minOf(size, data.size - pos)
            System.arraycopy(data, pos, buffer, offset, count)
            return count
        }

        override fun getSize(): Long = data.size.toLong()

        override fun close() = Unit
    }
}
