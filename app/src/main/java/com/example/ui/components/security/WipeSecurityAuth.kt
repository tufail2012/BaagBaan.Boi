package com.example.ui.components.security

import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import android.util.Base64
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Device-local salted SHA-256 PIN store used strictly as a fallback guard for permanent data wipes
 * when the user has neither Email/Password auth, device lock/biometrics, nor App Lock credentials.
 */
internal class WipePinStore(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun hasPin(): Boolean = !prefs.getString(KEY_PIN_HASH, null).isNullOrBlank()

    fun isValidPinFormat(pin: String): Boolean {
        val trimmed = pin.trim()
        return trimmed.length in 4..6 && trimmed.all { it.isDigit() }
    }

    fun savePin(pin: String): Boolean {
        val trimmed = pin.trim()
        if (!isValidPinFormat(trimmed)) return false
        val salt = getOrCreateSalt()
        val digest = computeHash(salt, trimmed)
        prefs.edit()
            .putString(KEY_PIN_HASH, Base64.encodeToString(digest, Base64.NO_WRAP))
            .apply()
        return true
    }

    fun verifyPin(pin: String): Boolean {
        val storedEncoded = prefs.getString(KEY_PIN_HASH, null) ?: return false
        val salt = prefs.getString(KEY_PIN_SALT, null) ?: return false
        return try {
            val storedBytes = Base64.decode(storedEncoded, Base64.NO_WRAP)
            val candidateBytes = computeHash(salt, pin.trim())
            MessageDigest.isEqual(storedBytes, candidateBytes)
        } catch (_: IllegalArgumentException) {
            false
        }
    }

    private fun getOrCreateSalt(): String {
        val existing = prefs.getString(KEY_PIN_SALT, null)
        if (!existing.isNullOrBlank()) return existing
        val random = ByteArray(32)
        SecureRandom().nextBytes(random)
        val encoded = Base64.encodeToString(random, Base64.NO_WRAP)
        prefs.edit().putString(KEY_PIN_SALT, encoded).apply()
        return encoded
    }

    private fun computeHash(salt: String, pin: String): ByteArray {
        val md = MessageDigest.getInstance("SHA-256")
        md.update(salt.toByteArray(Charsets.UTF_8))
        md.update(":".toByteArray(Charsets.UTF_8))
        return md.digest(pin.toByteArray(Charsets.UTF_8))
    }

    companion object {
        private const val PREFS_NAME = "data_wipe_security_prefs"
        private const val KEY_PIN_HASH = "wipe_pin_hash_sha256"
        private const val KEY_PIN_SALT = "wipe_pin_salt_b64"
    }
}

internal fun Context.findFragmentActivity(): FragmentActivity? {
    var current: Context? = this
    while (current is ContextWrapper) {
        if (current is FragmentActivity) return current
        current = current.baseContext
    }
    return current as? FragmentActivity
}

internal fun canAuthenticateDeviceLockForWipe(context: Context): Boolean {
    if (context.findFragmentActivity() == null) return false
    return try {
        val authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG or
            BiometricManager.Authenticators.DEVICE_CREDENTIAL
        BiometricManager.from(context).canAuthenticate(authenticators) ==
            BiometricManager.BIOMETRIC_SUCCESS
    } catch (_: Exception) {
        false
    }
}

internal fun launchDataWipeBiometricPrompt(
    activity: FragmentActivity,
    onAuthenticated: () -> Unit,
    onFailed: () -> Unit,
    onError: (String) -> Unit
): Boolean {
    return try {
        val executor = ContextCompat.getMainExecutor(activity)
        val prompt = BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    onAuthenticated()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    val msg = when (errorCode) {
                        BiometricPrompt.ERROR_USER_CANCELED,
                        BiometricPrompt.ERROR_NEGATIVE_BUTTON,
                        BiometricPrompt.ERROR_CANCELED ->
                            "Verification cancelled — deletion aborted"
                        else ->
                            errString.toString().ifBlank { "Authentication failed — deletion cancelled" }
                    }
                    onError(msg)
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    onFailed()
                }
            }
        )
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Confirm Permanent Data Erase")
            .setSubtitle("Verify your identity to permanently delete selected data from this device and cloud")
            .setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or
                    BiometricManager.Authenticators.DEVICE_CREDENTIAL
            )
            .build()
        prompt.authenticate(promptInfo)
        true
    } catch (_: Exception) {
        onError("Device lock verification unavailable — please use another method")
        false
    }
}
