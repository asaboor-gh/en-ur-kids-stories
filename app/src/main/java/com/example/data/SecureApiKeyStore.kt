package com.example.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec

data class ApiKeyConfig(
    val hasKey: Boolean = false,
    val maskedKey: String = "",
    val useGeminiTts: Boolean = false,
    val useAiStoryArt: Boolean = false,
    val hasParentPin: Boolean = false
)

sealed class PinVerifyResult {
    data object Success : PinVerifyResult()
    data class Invalid(val remainingAttempts: Int) : PinVerifyResult()
    data class LockedOut(val remainingSeconds: Int) : PinVerifyResult()
}

sealed class PinChangeResult {
    data object Success : PinChangeResult()
    data class Error(val message: String) : PinChangeResult()
}

/**
 * Stores the user's OWN Gemini API key locally on-device using Android Keystore AES/GCM encryption
 * and protects parent settings with a salted PBKDF2-HMAC-SHA256 PIN hash.
 * - Zero developer keys or default PINs are bundled in this app.
 * - Raw API keys and PINs are never logged, never stored in plaintext, and excluded from backups.
 */
class SecureApiKeyStore(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    private val _config = MutableStateFlow(readConfig())
    val config: StateFlow<ApiKeyConfig> = _config.asStateFlow()

    private fun readConfig(): ApiKeyConfig {
        val raw = getApiKey()
        val hasKey = !raw.isNullOrBlank()
        val useTts = prefs.getBoolean(KEY_USE_GEMINI_TTS, false)
        val useArt = prefs.getBoolean(KEY_USE_AI_STORY_ART, true)
        return ApiKeyConfig(
            hasKey = hasKey,
            maskedKey = raw?.let(::maskKey).orEmpty(),
            useGeminiTts = useTts && hasKey,
            useAiStoryArt = useArt && hasKey,
            hasParentPin = hasParentPin()
        )
    }

    fun getApiKey(): String? {
        val ivB64 = prefs.getString(KEY_IV, null) ?: return null
        val ctB64 = prefs.getString(KEY_CIPHERTEXT, null) ?: return null
        return runCatching {
            val secretKey = getOrCreateKey() ?: return null
            val iv = Base64.decode(ivB64, Base64.NO_WRAP)
            val cipherText = Base64.decode(ctB64, Base64.NO_WRAP)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(GCM_TAG_BITS, iv))
            String(cipher.doFinal(cipherText), Charsets.UTF_8).trim().takeIf { it.isNotBlank() }
        }.getOrNull()
    }

    /**
     * Encrypts and stores the user's Gemini API key using Android Keystore AES-256-GCM.
     * Returns true if encryption and storage succeeded, false otherwise.
     */
    fun saveApiKey(rawKey: String): Boolean {
        val clean = sanitizeApiKeyInput(rawKey)
        if (!validateKeyFormat(clean)) return false
        return runCatching {
            val secretKey = getOrCreateKey() ?: return false
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, secretKey)
            val iv = cipher.iv
            val cipherText = cipher.doFinal(clean.toByteArray(Charsets.UTF_8))
            prefs.edit {
                putString(KEY_IV, Base64.encodeToString(iv, Base64.NO_WRAP))
                putString(KEY_CIPHERTEXT, Base64.encodeToString(cipherText, Base64.NO_WRAP))
                if (!prefs.contains(KEY_USE_GEMINI_TTS)) {
                    putBoolean(KEY_USE_GEMINI_TTS, true)
                }
                if (!prefs.contains(KEY_USE_AI_STORY_ART)) {
                    putBoolean(KEY_USE_AI_STORY_ART, true)
                }
            }
            _config.value = readConfig()
            true
        }.getOrDefault(false)
    }

    fun clearApiKey() {
        prefs.edit {
            remove(KEY_IV)
            remove(KEY_CIPHERTEXT)
            remove(KEY_USE_GEMINI_TTS)
            remove(KEY_USE_AI_STORY_ART)
        }
        _config.value = _config.value.copy(
            hasKey = false,
            maskedKey = "",
            useGeminiTts = false,
            useAiStoryArt = false
        )
    }

    fun setUseGeminiTts(enabled: Boolean) {
        val effective = enabled && !getApiKey().isNullOrBlank()
        prefs.edit { putBoolean(KEY_USE_GEMINI_TTS, effective) }
        _config.value = _config.value.copy(useGeminiTts = effective)
    }

    fun setUseAiStoryArt(enabled: Boolean) {
        val effective = enabled && !getApiKey().isNullOrBlank()
        prefs.edit { putBoolean(KEY_USE_AI_STORY_ART, effective) }
        _config.value = _config.value.copy(useAiStoryArt = effective)
    }

    fun hasParentPin(): Boolean {
        return !prefs.getString(KEY_PIN_SALT, null).isNullOrBlank() &&
            !prefs.getString(KEY_PIN_HASH, null).isNullOrBlank()
    }

    fun setParentPin(rawPin: String): Boolean {
        val pin = rawPin.trim()
        if (!isValidPinFormat(pin)) return false
        return runCatching {
            val salt = ByteArray(PIN_SALT_BYTES).also { SecureRandom().nextBytes(it) }
            val hash = hashPin(pin, salt)
            prefs.edit {
                putString(KEY_PIN_SALT, Base64.encodeToString(salt, Base64.NO_WRAP))
                putString(KEY_PIN_HASH, Base64.encodeToString(hash, Base64.NO_WRAP))
                putInt(KEY_PIN_FAILED_ATTEMPTS, 0)
                putLong(KEY_PIN_LOCKOUT_UNTIL_MS, 0L)
            }
            _config.value = _config.value.copy(hasParentPin = true)
            true
        }.getOrDefault(false)
    }

    fun verifyParentPin(rawPin: String, nowMs: Long = System.currentTimeMillis()): PinVerifyResult {
        val lockoutUntil = prefs.getLong(KEY_PIN_LOCKOUT_UNTIL_MS, 0L)
        if (lockoutUntil > nowMs) {
            val secs = ((lockoutUntil - nowMs + 999L) / 1000L).toInt().coerceAtLeast(1)
            return PinVerifyResult.LockedOut(secs)
        }

        val saltB64 = prefs.getString(KEY_PIN_SALT, null)
        val expectedB64 = prefs.getString(KEY_PIN_HASH, null)
        if (saltB64.isNullOrBlank() || expectedB64.isNullOrBlank()) {
            return PinVerifyResult.Invalid(MAX_PIN_ATTEMPTS)
        }

        val pin = rawPin.trim()
        val matched = isValidPinFormat(pin) && runCatching {
            val salt = Base64.decode(saltB64, Base64.NO_WRAP)
            val expectedHash = Base64.decode(expectedB64, Base64.NO_WRAP)
            val actualHash = hashPin(pin, salt)
            MessageDigest.isEqual(expectedHash, actualHash)
        }.getOrDefault(false)

        if (matched) {
            prefs.edit {
                putInt(KEY_PIN_FAILED_ATTEMPTS, 0)
                putLong(KEY_PIN_LOCKOUT_UNTIL_MS, 0L)
            }
            return PinVerifyResult.Success
        }

        val nextAttempts = prefs.getInt(KEY_PIN_FAILED_ATTEMPTS, 0) + 1
        return if (nextAttempts >= MAX_PIN_ATTEMPTS) {
            prefs.edit {
                putInt(KEY_PIN_FAILED_ATTEMPTS, 0)
                putLong(KEY_PIN_LOCKOUT_UNTIL_MS, nowMs + PIN_LOCKOUT_DURATION_MS)
            }
            PinVerifyResult.LockedOut((PIN_LOCKOUT_DURATION_MS / 1000L).toInt())
        } else {
            prefs.edit {
                putInt(KEY_PIN_FAILED_ATTEMPTS, nextAttempts)
            }
            PinVerifyResult.Invalid(MAX_PIN_ATTEMPTS - nextAttempts)
        }
    }

    fun changeParentPin(currentPin: String, newPin: String): PinChangeResult {
        if (!isValidPinFormat(newPin)) {
            return PinChangeResult.Error("New PIN must be 4 to 8 digits.")
        }
        return when (val verify = verifyParentPin(currentPin)) {
            is PinVerifyResult.LockedOut ->
                PinChangeResult.Error("Too many wrong attempts. Try again in ${verify.remainingSeconds} seconds.")
            is PinVerifyResult.Invalid ->
                PinChangeResult.Error("Current PIN is incorrect (${verify.remainingAttempts} attempts left).")
            PinVerifyResult.Success -> {
                if (setParentPin(newPin)) {
                    PinChangeResult.Success
                } else {
                    PinChangeResult.Error("Could not update PIN. Please try again.")
                }
            }
        }
    }

    private fun hashPin(pin: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(pin.toCharArray(), salt, PIN_HASH_ITERATIONS, PIN_KEY_BITS)
        val factory = SecretKeyFactory.getInstance(PIN_HASH_ALGO)
        return try {
            factory.generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun getOrCreateKey(): SecretKey? {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return existing

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        generator.init(spec)
        return generator.generateKey()
    }

    companion object {
        const val PREFS_NAME = "urdu_qaida_secure_prefs"
        private const val KEY_IV = "gemini_key_iv"
        private const val KEY_CIPHERTEXT = "gemini_key_ct"
        private const val KEY_USE_GEMINI_TTS = "use_gemini_tts"
        private const val KEY_USE_AI_STORY_ART = "use_ai_story_art"
        private const val KEY_PIN_SALT = "parent_pin_salt"
        private const val KEY_PIN_HASH = "parent_pin_hash"
        private const val KEY_PIN_FAILED_ATTEMPTS = "parent_pin_failed_attempts"
        private const val KEY_PIN_LOCKOUT_UNTIL_MS = "parent_pin_lockout_until_ms"

        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val KEY_ALIAS = "urdu_qaida_gemini_byo_aes_key"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val GCM_TAG_BITS = 128

        private const val PIN_HASH_ALGO = "PBKDF2WithHmacSHA256"
        private const val PIN_SALT_BYTES = 16
        private const val PIN_KEY_BITS = 256
        private const val PIN_HASH_ITERATIONS = 12_000
        const val MAX_PIN_ATTEMPTS = 5
        private const val PIN_LOCKOUT_DURATION_MS = 30_000L

        private val INVISIBLE_BIDI_REGEX = Regex("[\\u200B-\\u200F\\u202A-\\u202E\\u2060-\\u206F\\uFEFF]")
        private val VALID_KEY_REGEX = Regex("^[A-Za-z0-9_.\\-]{20,256}$")
        private val VALID_PIN_REGEX = Regex("^[0-9]{4,8}$")

        /**
         * Strips invisible RTL/LTR bidi formatting marks, zero-width chars, wrapping quotes,
         * and surrounding whitespace that commonly sneak in when pasting API keys on mobile.
         */
        fun sanitizeApiKeyInput(raw: String): String {
            return raw
                .replace(INVISIBLE_BIDI_REGEX, "")
                .trim()
                .trim('"', '\'', '`')
                .trim()
        }

        fun validateKeyFormat(raw: String): Boolean {
            val clean = sanitizeApiKeyInput(raw)
            return VALID_KEY_REGEX.matches(clean)
        }

        fun isValidPinFormat(raw: String): Boolean {
            return VALID_PIN_REGEX.matches(raw.trim())
        }

        fun maskKey(raw: String): String {
            val clean = sanitizeApiKeyInput(raw)
            if (clean.length <= 8) return "••••"
            return "${clean.take(4)}••••${clean.takeLast(4)}"
        }
    }
}
