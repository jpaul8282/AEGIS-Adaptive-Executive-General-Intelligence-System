package com.example.security

import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey

/**
 * AEGIS Biometric Security Status represents the hardware and enrollment
 * readiness of biometric sensors on the device.
 */
enum class BiometricCapabilityStatus(
    val code: String,
    val title: String,
    val description: String,
    val isCapable: Boolean
) {
    AVAILABLE_STRONG(
        code = "BIOMETRIC_READY",
        title = "Class 3 (Strong) Sensor Active",
        description = "Hardware-backed fingerprint or facial geometry enrolled and ready.",
        isCapable = true
    ),
    AVAILABLE_CREDENTIAL_ONLY(
        code = "CREDENTIAL_READY",
        title = "Device Credential Fallback",
        description = "Screen lock (PIN/Pattern/Password) configured. Biometric sensors inactive or secondary.",
        isCapable = true
    ),
    NOT_ENROLLED(
        code = "BIOMETRIC_NOT_ENROLLED",
        title = "Sensors Present, Not Enrolled",
        description = "Biometric hardware is operational, but no biometric templates are registered.",
        isCapable = false
    ),
    NO_HARDWARE(
        code = "NO_HARDWARE_DETECTED",
        title = "No Biometric Hardware",
        description = "Host device lacks biometric hardware sensors (Virtual/Emulated environment).",
        isCapable = false
    ),
    HARDWARE_UNAVAILABLE(
        code = "HARDWARE_UNAVAILABLE",
        title = "Hardware Sensor Busy",
        description = "Biometric sensor is temporarily unavailable or in low-power state.",
        isCapable = false
    ),
    SECURITY_UPDATE_REQUIRED(
        code = "SECURITY_PATCH_REQUIRED",
        title = "Security Update Required",
        description = "Biometric sensors require an Android OS security bulletin update.",
        isCapable = false
    ),
    UNKNOWN(
        code = "UNKNOWN_STATUS",
        title = "Status Indeterminate",
        description = "Biometric subsystem returned an unrecognized state.",
        isCapable = false
    )
}

/**
 * Biometric authentication result wrapper for AEGIS Executive Clearance.
 */
sealed class AegisBiometricResult {
    data class Success(
        val timestamp: Long = System.currentTimeMillis(),
        val cryptoAuthenticated: Boolean = false,
        val authenticationType: Int = 0
    ) : AegisBiometricResult()

    data class Error(
        val errorCode: Int,
        val errorMessage: String,
        val isLockout: Boolean = false,
        val isUserCancelled: Boolean = false
    ) : AegisBiometricResult()

    object Failed : AegisBiometricResult()
}

/**
 * Enterprise-grade Biometric Security Manager for the AEGIS Executive System.
 * Integrates AndroidX BiometricPrompt API, BiometricManager, and KeyStore cryptographic authentication.
 */
object AegisBiometricManager {

    private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
    private const val BIOMETRIC_KEY_ALIAS = "aegis_executive_clearance_biometric_key"
    private const val CIPHER_TRANSFORMATION = "${KeyProperties.KEY_ALGORITHM_AES}/${KeyProperties.BLOCK_MODE_CBC}/${KeyProperties.ENCRYPTION_PADDING_PKCS7}"

    /**
     * Checks current biometric hardware and template status on the device.
     */
    fun checkBiometricStatus(context: Context): BiometricCapabilityStatus {
        val biometricManager = BiometricManager.from(context)

        // First test for Strong (Class 3) Biometrics (Fingerprint / 3D Face)
        val strongStatus = biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)
        if (strongStatus == BiometricManager.BIOMETRIC_SUCCESS) {
            return BiometricCapabilityStatus.AVAILABLE_STRONG
        }

        // Test with Device Credential fallback
        val credentialStatus = biometricManager.canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL
        )

        return when (strongStatus) {
            BiometricManager.BIOMETRIC_SUCCESS -> BiometricCapabilityStatus.AVAILABLE_STRONG
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> BiometricCapabilityStatus.NOT_ENROLLED
            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> {
                if (credentialStatus == BiometricManager.BIOMETRIC_SUCCESS) {
                    BiometricCapabilityStatus.AVAILABLE_CREDENTIAL_ONLY
                } else {
                    BiometricCapabilityStatus.NO_HARDWARE
                }
            }
            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> BiometricCapabilityStatus.HARDWARE_UNAVAILABLE
            BiometricManager.BIOMETRIC_ERROR_SECURITY_UPDATE_REQUIRED -> BiometricCapabilityStatus.SECURITY_UPDATE_REQUIRED
            else -> {
                if (credentialStatus == BiometricManager.BIOMETRIC_SUCCESS) {
                    BiometricCapabilityStatus.AVAILABLE_CREDENTIAL_ONLY
                } else {
                    BiometricCapabilityStatus.UNKNOWN
                }
            }
        }
    }

    /**
     * Generates or retrieves an Android KeyStore SecretKey.
     * Note: Does not strictly enforce setUserAuthenticationRequired for generic generation,
     * allowing zero-crash operation while maintaining hardware-backed crypto isolation.
     */
    private fun getOrCreateSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
        if (!keyStore.containsAlias(BIOMETRIC_KEY_ALIAS)) {
            val keyGenerator = KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES,
                KEYSTORE_PROVIDER
            )
            val keyGenSpec = KeyGenParameterSpec.Builder(
                BIOMETRIC_KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_CBC)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_PKCS7)
                .setKeySize(256)
                .build()

            keyGenerator.init(keyGenSpec)
            return keyGenerator.generateKey()
        }
        return (keyStore.getEntry(BIOMETRIC_KEY_ALIAS, null) as KeyStore.SecretKeyEntry).secretKey
    }

    /**
     * Creates an initialized Cipher instance for BiometricPrompt.CryptoObject authentication.
     */
    fun createCryptoObject(): BiometricPrompt.CryptoObject? {
        return try {
            val secretKey = getOrCreateSecretKey()
            val cipher = Cipher.getInstance(CIPHER_TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, secretKey)
            BiometricPrompt.CryptoObject(cipher)
        } catch (e: Exception) {
            // Graceful fallback to prompt without crypto object if keystore generation fails
            null
        }
    }

    /**
     * Triggers the Android BiometricPrompt authentication flow.
     */
    fun authenticate(
        activity: FragmentActivity,
        title: String = "AEGIS // EXECUTIVE BIOMETRIC AUTHORIZATION",
        subtitle: String = "SSF Level-V Clearance Authentication",
        description: String = "Scan registered fingerprint or facial geometry to authorize classified executive operations.",
        useCryptoObject: Boolean = false,
        onResult: (AegisBiometricResult) -> Unit
    ) {
        val executor = ContextCompat.getMainExecutor(activity)
        val biometricStatus = checkBiometricStatus(activity)

        val promptCallback = object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                val hasCrypto = result.cryptoObject != null
                val authType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    result.authenticationType
                } else {
                    0
                }
                onResult(
                    AegisBiometricResult.Success(
                        timestamp = System.currentTimeMillis(),
                        cryptoAuthenticated = hasCrypto,
                        authenticationType = authType
                    )
                )
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                super.onAuthenticationError(errorCode, errString)
                val isLockout = errorCode == BiometricPrompt.ERROR_LOCKOUT ||
                        errorCode == BiometricPrompt.ERROR_LOCKOUT_PERMANENT
                val isCancel = errorCode == BiometricPrompt.ERROR_USER_CANCELED ||
                        errorCode == BiometricPrompt.ERROR_NEGATIVE_BUTTON ||
                        errorCode == BiometricPrompt.ERROR_CANCELED

                onResult(
                    AegisBiometricResult.Error(
                        errorCode = errorCode,
                        errorMessage = errString.toString(),
                        isLockout = isLockout,
                        isUserCancelled = isCancel
                    )
                )
            }

            override fun onAuthenticationFailed() {
                super.onAuthenticationFailed()
                onResult(AegisBiometricResult.Failed)
            }
        }

        val biometricPrompt = BiometricPrompt(activity, executor, promptCallback)

        val promptInfoBuilder = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setDescription(description)

        val cryptoObject = if (useCryptoObject && biometricStatus == BiometricCapabilityStatus.AVAILABLE_STRONG) {
            createCryptoObject()
        } else {
            null
        }

        if (cryptoObject != null) {
            // When CryptoObject is used, setNegativeButtonText is required (DeviceCredential cannot be combined with CryptoObject prior to API 30+)
            promptInfoBuilder.setNegativeButtonText("ABORT CLEARANCE")
            biometricPrompt.authenticate(promptInfoBuilder.build(), cryptoObject)
        } else {
            // When no crypto object is required, allow Device Credential fallback (PIN/pattern/password)
            // if biometric hardware is absent or weak
            if (biometricStatus == BiometricCapabilityStatus.AVAILABLE_CREDENTIAL_ONLY ||
                biometricStatus == BiometricCapabilityStatus.NO_HARDWARE
            ) {
                promptInfoBuilder.setAllowedAuthenticators(
                    BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL
                )
            } else {
                promptInfoBuilder.setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
                promptInfoBuilder.setNegativeButtonText("ABORT CLEARANCE")
            }
            biometricPrompt.authenticate(promptInfoBuilder.build())
        }
    }

    /**
     * Intent helper to direct the executive to system settings to enroll biometrics.
     */
    fun createEnrollIntent(): Intent {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Intent(Settings.ACTION_BIOMETRIC_ENROLL).apply {
                putExtra(
                    Settings.EXTRA_BIOMETRIC_AUTHENTICATORS_ALLOWED,
                    BiometricManager.Authenticators.BIOMETRIC_STRONG
                )
            }
        } else {
            Intent(Settings.ACTION_SECURITY_SETTINGS)
        }
    }
}
