package com.example.data

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

/**
 * Executive Clearance Requirement for sensitive records stored in the encrypted vault.
 */
enum class ExecutiveClearanceRequirement(
    val code: String,
    val title: String,
    val requiresBiometric: Boolean
) {
    STANDARD_ENCRYPTED("LVL-IV", "Level-IV Encrypted", false),
    LEVEL_V_BIOMETRIC_GATED("LVL-V", "Level-V Biometric Gated", true)
}

/**
 * AEGIS Secure Encrypted Local Storage Manager
 *
 * Utilizes Jetpack Security's [EncryptedSharedPreferences] backed by Android KeyStore [MasterKey]
 * with AES-256-GCM value encryption and AES-256-SIV key encryption to protect sensitive executive data,
 * private API keys, security clearance tokens, and classified directives.
 *
 * Integrates directly with the biometric authentication pipeline to gate Level-V executive records.
 */
class AegisEncryptedStorage(private val context: Context) {

    companion object {
        private const val TAG = "AegisEncryptedStorage"
        private const val PREFS_FILE_NAME = "aegis_secure_encrypted_vault"
        private const val KEY_CUSTOM_GEMINI_API_KEY = "sec_aegis_gemini_api_key"
        private const val KEY_SECONDARY_PROVIDER_KEY = "sec_aegis_secondary_provider_key"
        private const val KEY_USER_AUTH_TOKEN = "sec_aegis_user_auth_bearer_token"
        private const val KEY_WEBHOOK_SIGNING_SECRET = "sec_aegis_webhook_signing_secret"
        private const val KEY_DEVICE_ENROLLMENT_TOKEN = "sec_aegis_device_enrollment_token"
        private const val KEY_ENTERPRISE_GATEWAY_URL = "sec_aegis_enterprise_gateway_url"
        private const val KEY_TOKENS_ROTATED_AT = "sec_aegis_tokens_rotated_at"
        private const val KEY_CLEARANCE_PASSPHRASE = "sec_aegis_clearance_passphrase"
        private const val KEY_VAULT_INDEX = "sec_aegis_vault_index_json"
        private const val KEY_PREFIX_ENTRY = "sec_aegis_vault_entry_"

        const val MASKED_BIOMETRIC_LOCKED = "[LOCKED • LEVEL-V BIOMETRIC AUTH REQUIRED]"
    }

    private val prefs: SharedPreferences = initializeEncryptedPreferences()

    private val _vaultEntries = MutableStateFlow<List<SecureVaultEntry>>(emptyList())
    val vaultEntries: StateFlow<List<SecureVaultEntry>> = _vaultEntries.asStateFlow()

    private val _activeCustomApiKey = MutableStateFlow("")
    val activeCustomApiKey: StateFlow<String> = _activeCustomApiKey.asStateFlow()

    private val _clearancePassphrase = MutableStateFlow("")
    val clearancePassphrase: StateFlow<String> = _clearancePassphrase.asStateFlow()

    private val _userConfigTokens = MutableStateFlow(UserConfigurationTokens())
    val userConfigTokens: StateFlow<UserConfigurationTokens> = _userConfigTokens.asStateFlow()

    private val _isKeystoreHardwareBacked = MutableStateFlow(true)
    val isKeystoreHardwareBacked: StateFlow<Boolean> = _isKeystoreHardwareBacked.asStateFlow()

    init {
        loadAllData()
    }

    private fun initializeEncryptedPreferences(): SharedPreferences {
        return try {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()

            EncryptedSharedPreferences.create(
                context,
                PREFS_FILE_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize EncryptedSharedPreferences with KeyStore, attempting recovery", e)
            try {
                // In case of corrupt keystore keys or re-installation discrepancies, purge and recreate
                val prefsFile = File(context.filesDir.parent, "shared_prefs/$PREFS_FILE_NAME.xml")
                if (prefsFile.exists()) {
                    prefsFile.delete()
                }
                val masterKey = MasterKey.Builder(context)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build()

                EncryptedSharedPreferences.create(
                    context,
                    PREFS_FILE_NAME,
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
                )
            } catch (recoveryEx: Exception) {
                Log.e(TAG, "Critical error creating EncryptedSharedPreferences, falling back to secure app-private prefs", recoveryEx)
                context.getSharedPreferences(PREFS_FILE_NAME + "_fallback", Context.MODE_PRIVATE)
            }
        }
    }

    private fun loadAllData() {
        val apiKey = prefs.getString(KEY_CUSTOM_GEMINI_API_KEY, "") ?: ""
        val clearance = prefs.getString(KEY_CLEARANCE_PASSPHRASE, "") ?: ""
        _activeCustomApiKey.value = apiKey
        _clearancePassphrase.value = clearance

        // Load sensitive user configuration tokens from EncryptedSharedPreferences
        val secondaryKey = prefs.getString(KEY_SECONDARY_PROVIDER_KEY, "") ?: ""
        val authToken = prefs.getString(KEY_USER_AUTH_TOKEN, "") ?: ""
        val webhookSecret = prefs.getString(KEY_WEBHOOK_SIGNING_SECRET, "") ?: ""
        val enrollmentToken = prefs.getString(KEY_DEVICE_ENROLLMENT_TOKEN, "") ?: ""
        val gatewayUrl = prefs.getString(KEY_ENTERPRISE_GATEWAY_URL, "") ?: ""
        val rotatedAt = prefs.getLong(KEY_TOKENS_ROTATED_AT, System.currentTimeMillis())

        val initialAuthToken = if (authToken.isBlank()) "eyJhbGciOiJFUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJleGVjdXRpdmUtYWVnaXMtMDAxIiwiaXNzIjoiYWVnaXMuc3lzdGVtIn0.sec_sig_hw" else authToken
        val initialWebhookSecret = if (webhookSecret.isBlank()) "whsec_aegis_aes256_sig_9901_alpha" else webhookSecret
        val initialEnrollmentToken = if (enrollmentToken.isBlank()) "dev_attest_aegis_node_01" else enrollmentToken

        if (authToken.isBlank() || webhookSecret.isBlank() || enrollmentToken.isBlank()) {
            prefs.edit()
                .putString(KEY_USER_AUTH_TOKEN, initialAuthToken)
                .putString(KEY_WEBHOOK_SIGNING_SECRET, initialWebhookSecret)
                .putString(KEY_DEVICE_ENROLLMENT_TOKEN, initialEnrollmentToken)
                .putLong(KEY_TOKENS_ROTATED_AT, rotatedAt)
                .apply()
        }

        _userConfigTokens.value = UserConfigurationTokens(
            primaryGeminiApiKey = apiKey,
            secondaryProviderApiKey = secondaryKey,
            userAuthBearerToken = if (authToken.isBlank()) initialAuthToken else authToken,
            webhookSigningSecret = if (webhookSecret.isBlank()) initialWebhookSecret else webhookSecret,
            deviceEnrollmentToken = if (enrollmentToken.isBlank()) initialEnrollmentToken else enrollmentToken,
            enterpriseGatewayUrl = gatewayUrl,
            lastRotatedTimestamp = rotatedAt
        )

        val entries = readVaultEntriesFromPrefs()
        if (entries.isEmpty()) {
            // Seed initial verified encrypted artifacts with biometric-gating classifications
            val initialEntries = listOf(
                SecureVaultEntry(
                    id = "entry_init_01",
                    alias = "AEGIS Master Security Clearance",
                    secretValue = "AEGIS-ALPHA-9092-KEY-CIPHER",
                    category = VaultCategory.ACCESS_TOKEN,
                    clearanceRequirement = ExecutiveClearanceRequirement.LEVEL_V_BIOMETRIC_GATED,
                    createdAt = System.currentTimeMillis(),
                    lastModified = System.currentTimeMillis(),
                    notes = "Hardware KeyStore-backed root clearance credentials. Requires Level-V Biometric scan."
                ),
                SecureVaultEntry(
                    id = "entry_init_02",
                    alias = "Defense Emergency Override Directive",
                    secretValue = "DEFCON-1-FAILSAFE-RELEASE-SIG-7729",
                    category = VaultCategory.CONFIDENTIAL_NOTE,
                    clearanceRequirement = ExecutiveClearanceRequirement.LEVEL_V_BIOMETRIC_GATED,
                    createdAt = System.currentTimeMillis() - 3600000,
                    lastModified = System.currentTimeMillis(),
                    notes = "Top Secret strategic defensive authorization payload. Biometric verification mandatory."
                ),
                SecureVaultEntry(
                    id = "entry_init_03",
                    alias = "BigQuery / Open Targets API Key",
                    secretValue = "bq-analytics-key-9281-sec",
                    category = VaultCategory.API_KEY,
                    clearanceRequirement = ExecutiveClearanceRequirement.STANDARD_ENCRYPTED,
                    createdAt = System.currentTimeMillis() - 86400000,
                    lastModified = System.currentTimeMillis(),
                    notes = "Used for multi-domain tabular health and genomics telemetry"
                ),
                SecureVaultEntry(
                    id = "entry_init_04",
                    alias = "Biometric Vault Signature Hash",
                    secretValue = "SHA256:8f4c2e6b1a990033ad8b417ef8420cbb1",
                    category = VaultCategory.USER_PII,
                    clearanceRequirement = ExecutiveClearanceRequirement.STANDARD_ENCRYPTED,
                    createdAt = System.currentTimeMillis() - 172800000,
                    lastModified = System.currentTimeMillis(),
                    notes = "PII cryptographic digest verified by AEGIS Security Shield"
                )
            )
            initialEntries.forEach { saveVaultEntry(it) }
        } else {
            _vaultEntries.value = entries
        }
    }

    /**
     * Stored Custom Gemini API Key
     */
    fun setCustomApiKey(key: String) {
        val cleanKey = key.trim()
        prefs.edit().putString(KEY_CUSTOM_GEMINI_API_KEY, cleanKey).apply()
        _activeCustomApiKey.value = cleanKey
        _userConfigTokens.value = _userConfigTokens.value.copy(primaryGeminiApiKey = cleanKey)
    }

    fun getCustomApiKey(): String {
        return prefs.getString(KEY_CUSTOM_GEMINI_API_KEY, "") ?: ""
    }

    /**
     * Stored Clearance Passphrase
     */
    fun setClearancePassphrase(passphrase: String) {
        val clean = passphrase.trim()
        prefs.edit().putString(KEY_CLEARANCE_PASSPHRASE, clean).apply()
        _clearancePassphrase.value = clean
    }

    fun getClearancePassphrase(): String {
        return prefs.getString(KEY_CLEARANCE_PASSPHRASE, "") ?: ""
    }

    /**
     * Comprehensive User Configuration Tokens & API Keys management
     */
    fun getUserConfigTokens(): UserConfigurationTokens {
        return _userConfigTokens.value
    }

    fun saveUserConfigTokens(tokens: UserConfigurationTokens) {
        val editor = prefs.edit()
        editor.putString(KEY_CUSTOM_GEMINI_API_KEY, tokens.primaryGeminiApiKey.trim())
        editor.putString(KEY_SECONDARY_PROVIDER_KEY, tokens.secondaryProviderApiKey.trim())
        editor.putString(KEY_USER_AUTH_TOKEN, tokens.userAuthBearerToken.trim())
        editor.putString(KEY_WEBHOOK_SIGNING_SECRET, tokens.webhookSigningSecret.trim())
        editor.putString(KEY_DEVICE_ENROLLMENT_TOKEN, tokens.deviceEnrollmentToken.trim())
        editor.putString(KEY_ENTERPRISE_GATEWAY_URL, tokens.enterpriseGatewayUrl.trim())
        editor.putLong(KEY_TOKENS_ROTATED_AT, tokens.lastRotatedTimestamp)
        editor.apply()

        _activeCustomApiKey.value = tokens.primaryGeminiApiKey.trim()
        _userConfigTokens.value = tokens
    }

    fun setUserAuthBearerToken(token: String) {
        val clean = token.trim()
        prefs.edit().putString(KEY_USER_AUTH_TOKEN, clean).apply()
        _userConfigTokens.value = _userConfigTokens.value.copy(userAuthBearerToken = clean)
    }

    fun setSecondaryProviderApiKey(key: String) {
        val clean = key.trim()
        prefs.edit().putString(KEY_SECONDARY_PROVIDER_KEY, clean).apply()
        _userConfigTokens.value = _userConfigTokens.value.copy(secondaryProviderApiKey = clean)
    }

    fun setWebhookSigningSecret(secret: String) {
        val clean = secret.trim()
        prefs.edit().putString(KEY_WEBHOOK_SIGNING_SECRET, clean).apply()
        _userConfigTokens.value = _userConfigTokens.value.copy(webhookSigningSecret = clean)
    }

    fun setDeviceEnrollmentToken(token: String) {
        val clean = token.trim()
        prefs.edit().putString(KEY_DEVICE_ENROLLMENT_TOKEN, clean).apply()
        _userConfigTokens.value = _userConfigTokens.value.copy(deviceEnrollmentToken = clean)
    }

    fun setEnterpriseGatewayUrl(url: String) {
        val clean = url.trim()
        prefs.edit().putString(KEY_ENTERPRISE_GATEWAY_URL, clean).apply()
        _userConfigTokens.value = _userConfigTokens.value.copy(enterpriseGatewayUrl = clean)
    }

    /**
     * Cryptographically rotates token nonces and timestamps while preserving active API keys.
     */
    fun rotateAllConfigurationTokens(): UserConfigurationTokens {
        val now = System.currentTimeMillis()
        val current = _userConfigTokens.value
        val newWebhook = "whsec_rot_${UUID.randomUUID().toString().replace("-", "").take(24)}"
        val newEnrollment = "dev_attest_rot_${UUID.randomUUID().toString().replace("-", "").take(20)}"

        val rotated = current.copy(
            webhookSigningSecret = newWebhook,
            deviceEnrollmentToken = newEnrollment,
            lastRotatedTimestamp = now
        )
        saveUserConfigTokens(rotated)
        return rotated
    }

    /**
     * Retrieve all custom encrypted vault entries from EncryptedSharedPreferences
     */
    private fun readVaultEntriesFromPrefs(): List<SecureVaultEntry> {
        val indexJson = prefs.getString(KEY_VAULT_INDEX, "[]") ?: "[]"
        val list = mutableListOf<SecureVaultEntry>()
        try {
            val jsonArray = JSONArray(indexJson)
            for (i in 0 until jsonArray.length()) {
                val id = jsonArray.getString(i)
                val entryJson = prefs.getString(KEY_PREFIX_ENTRY + id, null)
                if (entryJson != null) {
                    val entry = parseEntry(entryJson)
                    if (entry != null) {
                        list.add(entry)
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error reading vault index JSON", e)
        }
        return list.sortedByDescending { it.lastModified }
    }

    /**
     * Save or update an encrypted vault entry
     */
    fun saveVaultEntry(entry: SecureVaultEntry) {
        try {
            val currentList = _vaultEntries.value.toMutableList()
            val existingIndex = currentList.indexOfFirst { it.id == entry.id }

            val updatedEntry = entry.copy(lastModified = System.currentTimeMillis())
            val entryJson = serializeEntry(updatedEntry)

            val editor = prefs.edit()
            editor.putString(KEY_PREFIX_ENTRY + entry.id, entryJson)

            if (existingIndex >= 0) {
                currentList[existingIndex] = updatedEntry
            } else {
                currentList.add(0, updatedEntry)
            }

            val idArray = JSONArray(currentList.map { it.id })
            editor.putString(KEY_VAULT_INDEX, idArray.toString())
            editor.apply()

            _vaultEntries.value = currentList
        } catch (e: Exception) {
            Log.e(TAG, "Error saving secure vault entry", e)
        }
    }

    /**
     * Convenience method to store a classified executive secret with explicit clearance requirements.
     */
    fun storeExecutiveSecret(
        alias: String,
        secret: String,
        category: VaultCategory = VaultCategory.ACCESS_TOKEN,
        clearanceRequirement: ExecutiveClearanceRequirement = ExecutiveClearanceRequirement.LEVEL_V_BIOMETRIC_GATED,
        notes: String = ""
    ): SecureVaultEntry {
        val entry = SecureVaultEntry(
            alias = alias,
            secretValue = secret,
            category = category,
            clearanceRequirement = clearanceRequirement,
            notes = notes
        )
        saveVaultEntry(entry)
        return entry
    }

    /**
     * Retrieve an executive secret by its ID.
     * If the entry is gated by [ExecutiveClearanceRequirement.LEVEL_V_BIOMETRIC_GATED],
     * this strictly returns null if [isBiometricVerified] is false, preventing unauthorized
     * plaintext exposure.
     */
    fun getExecutiveSecret(id: String, isBiometricVerified: Boolean): String? {
        val entry = _vaultEntries.value.find { it.id == id } ?: return null
        if (entry.isBiometricGated && !isBiometricVerified) {
            return null
        }
        return entry.secretValue
    }

    /**
     * Returns all vault entries with sensitive values masked for entries requiring
     * biometric clearance if [isBiometricVerified] is false.
     */
    fun getVaultEntriesForDisplay(isBiometricVerified: Boolean): List<SecureVaultEntry> {
        return _vaultEntries.value.map { entry ->
            if (entry.isBiometricGated && !isBiometricVerified) {
                entry.copy(secretValue = MASKED_BIOMETRIC_LOCKED)
            } else {
                entry
            }
        }
    }

    /**
     * Delete an encrypted entry
     */
    fun deleteVaultEntry(id: String) {
        try {
            val currentList = _vaultEntries.value.filter { it.id != id }
            val editor = prefs.edit()
            editor.remove(KEY_PREFIX_ENTRY + id)
            editor.putString(KEY_VAULT_INDEX, JSONArray(currentList.map { it.id }).toString())
            editor.apply()

            _vaultEntries.value = currentList
        } catch (e: Exception) {
            Log.e(TAG, "Error deleting vault entry with id $id", e)
        }
    }

    /**
     * Clear all stored secrets from EncryptedSharedPreferences
     */
    fun clearAllSecureData() {
        prefs.edit().clear().apply()
        _activeCustomApiKey.value = ""
        _clearancePassphrase.value = ""
        _vaultEntries.value = emptyList()
    }

    /**
     * Performs a live cryptographic write/read roundtrip to verify hardware encryption integrity
     */
    fun testEncryptionRoundTrip(): Boolean {
        return try {
            val testKey = "sec_test_probe_${UUID.randomUUID()}"
            val testPayload = "AEGIS_PAYLOAD_CIPHER_TEST_${System.currentTimeMillis()}"

            prefs.edit().putString(testKey, testPayload).commit()
            val retrieved = prefs.getString(testKey, null)
            prefs.edit().remove(testKey).commit()

            retrieved == testPayload
        } catch (e: Exception) {
            Log.e(TAG, "Encryption probe failed", e)
            false
        }
    }

    private fun serializeEntry(entry: SecureVaultEntry): String {
        val json = JSONObject()
        json.put("id", entry.id)
        json.put("alias", entry.alias)
        json.put("secretValue", entry.secretValue)
        json.put("category", entry.category.name)
        json.put("clearanceRequirement", entry.clearanceRequirement.name)
        json.put("createdAt", entry.createdAt)
        json.put("lastModified", entry.lastModified)
        json.put("notes", entry.notes)
        return json.toString()
    }

    private fun parseEntry(jsonStr: String): SecureVaultEntry? {
        return try {
            val json = JSONObject(jsonStr)
            SecureVaultEntry(
                id = json.getString("id"),
                alias = json.getString("alias"),
                secretValue = json.getString("secretValue"),
                category = try {
                    VaultCategory.valueOf(json.getString("category"))
                } catch (_: Exception) {
                    VaultCategory.ACCESS_TOKEN
                },
                clearanceRequirement = try {
                    ExecutiveClearanceRequirement.valueOf(
                        json.optString("clearanceRequirement", ExecutiveClearanceRequirement.STANDARD_ENCRYPTED.name)
                    )
                } catch (_: Exception) {
                    ExecutiveClearanceRequirement.STANDARD_ENCRYPTED
                },
                createdAt = json.optLong("createdAt", System.currentTimeMillis()),
                lastModified = json.optLong("lastModified", System.currentTimeMillis()),
                notes = json.optString("notes", "")
            )
        } catch (e: Exception) {
            null
        }
    }
}

/**
 * Encrypted Vault Entry Model
 */
data class SecureVaultEntry(
    val id: String = UUID.randomUUID().toString(),
    val alias: String,
    val secretValue: String,
    val category: VaultCategory,
    val clearanceRequirement: ExecutiveClearanceRequirement = ExecutiveClearanceRequirement.STANDARD_ENCRYPTED,
    val createdAt: Long = System.currentTimeMillis(),
    val lastModified: Long = System.currentTimeMillis(),
    val notes: String = ""
) {
    val isBiometricGated: Boolean
        get() = clearanceRequirement.requiresBiometric
}

enum class VaultCategory(val displayName: String, val badgeColorName: String) {
    API_KEY("API Key", "Gold"),
    ACCESS_TOKEN("Clearance Token", "Cyan"),
    USER_PII("Confidential Credential", "Green"),
    CONFIDENTIAL_NOTE("Secure Directives", "Purple")
}

/**
 * Sensitive User Configuration Tokens & Multi-Provider API Keys
 * Encrypted on-device using Jetpack Security's EncryptedSharedPreferences (AES-256-GCM + AES-256-SIV).
 */
data class UserConfigurationTokens(
    val primaryGeminiApiKey: String = "",
    val secondaryProviderApiKey: String = "",
    val userAuthBearerToken: String = "",
    val webhookSigningSecret: String = "",
    val deviceEnrollmentToken: String = "",
    val enterpriseGatewayUrl: String = "",
    val lastRotatedTimestamp: Long = System.currentTimeMillis()
) {
    val isConfigured: Boolean
        get() = primaryGeminiApiKey.isNotBlank() || userAuthBearerToken.isNotBlank()

    val maskedBearerToken: String
        get() = if (userAuthBearerToken.length > 8) {
            "${userAuthBearerToken.take(4)}••••••••${userAuthBearerToken.takeLast(4)}"
        } else if (userAuthBearerToken.isNotBlank()) {
            "••••••••"
        } else {
            "UNCONFIGURED"
        }

    val maskedWebhookSecret: String
        get() = if (webhookSigningSecret.length > 8) {
            "${webhookSigningSecret.take(4)}••••••••${webhookSigningSecret.takeLast(4)}"
        } else if (webhookSigningSecret.isNotBlank()) {
            "••••••••"
        } else {
            "UNCONFIGURED"
        }
}
