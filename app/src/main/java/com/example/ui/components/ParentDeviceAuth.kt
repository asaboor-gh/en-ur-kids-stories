package com.example.ui.components

import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal

internal fun Context.findActivity(): Activity? {
    var current: Context? = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}

/**
 * Returns true if this device has a secure lock screen (PIN, pattern, password, fingerprint, or face).
 */
internal fun isDeviceLockAvailable(context: Context): Boolean {
    return runCatching {
        val keyguard = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        keyguard?.isDeviceSecure == true
    }.getOrDefault(false)
}

/**
 * Launches Android's built-in BiometricPrompt allowing fingerprint/face or device screen lock
 * (zero extra dependencies, API 30+). Returns false if caller should fall back to
 * [createDeviceCredentialFallbackIntent].
 */
internal fun launchNativeParentAuth(
    context: Context,
    onSuccess: () -> Unit,
    onCancelled: () -> Unit,
    onError: (String) -> Unit
): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return false
    val activity = context.findActivity() ?: return false
    return runCatching {
        val prompt = BiometricPrompt.Builder(activity)
            .setTitle("Parent Verification")
            .setSubtitle("Use your fingerprint, face, or phone lock screen")
            .setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_WEAK or
                    BiometricManager.Authenticators.DEVICE_CREDENTIAL
            )
            .build()

        prompt.authenticate(
            CancellationSignal(),
            activity.mainExecutor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) {
                    onSuccess()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence?) {
                    if (errorCode == BiometricPrompt.BIOMETRIC_ERROR_USER_CANCELED ||
                        errorCode == BiometricPrompt.BIOMETRIC_ERROR_CANCELED
                    ) {
                        onCancelled()
                    } else {
                        onError(errString?.toString()?.takeIf { it.isNotBlank() } ?: "Verification failed.")
                    }
                }
            }
        )
        true
    }.getOrDefault(false)
}

/**
 * Fallback system lock-screen intent for Android 7.0–10 (API 24–29).
 */
@Suppress("DEPRECATION")
internal fun createDeviceCredentialFallbackIntent(context: Context): Intent? {
    return runCatching {
        val keyguard = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        if (keyguard?.isDeviceSecure == true) {
            keyguard.createConfirmDeviceCredentialIntent(
                "Parent Verification",
                "Use your phone lock screen to open Parent Settings"
            )
        } else {
            null
        }
    }.getOrNull()
}
