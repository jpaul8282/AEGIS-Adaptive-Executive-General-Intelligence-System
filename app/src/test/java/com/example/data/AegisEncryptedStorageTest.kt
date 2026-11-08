package com.example.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AegisEncryptedStorageTest {

    private lateinit var context: Context
    private lateinit var storage: AegisEncryptedStorage

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        storage = AegisEncryptedStorage(context)
    }

    @Test
    fun testStoreAndRetrieveCustomApiKey() {
        val testApiKey = "AIzaSyTestKey_987654321_Secure"
        storage.setCustomApiKey(testApiKey)

        val retrieved = storage.getCustomApiKey()
        assertEquals(testApiKey, retrieved)
        assertEquals(testApiKey, storage.activeCustomApiKey.value)
    }

    @Test
    fun testStoreAndRetrieveClearancePassphrase() {
        val testPassphrase = "TOP_SECRET_AEGIS_DIRECTIVE_99"
        storage.setClearancePassphrase(testPassphrase)

        val retrieved = storage.getClearancePassphrase()
        assertEquals(testPassphrase, retrieved)
        assertEquals(testPassphrase, storage.clearancePassphrase.value)
    }

    @Test
    fun testSaveAndDeleteVaultEntry() {
        val entry = SecureVaultEntry(
            id = "test_custom_id_01",
            alias = "Test Financial Access Token",
            secretValue = "sk-fin-secret-cipher-token-xyz",
            category = VaultCategory.ACCESS_TOKEN,
            notes = "Robolectric encrypted test entry"
        )
        storage.saveVaultEntry(entry)

        val entries = storage.vaultEntries.value
        val found = entries.find { it.id == "test_custom_id_01" }
        assertNotNull("Expected entry to be saved in encrypted storage", found)
        assertEquals("Test Financial Access Token", found?.alias)
        assertEquals("sk-fin-secret-cipher-token-xyz", found?.secretValue)
        assertEquals(VaultCategory.ACCESS_TOKEN, found?.category)

        // Delete test
        storage.deleteVaultEntry("test_custom_id_01")
        val entriesAfterDelete = storage.vaultEntries.value
        assertNull("Entry should be removed from encrypted storage", entriesAfterDelete.find { it.id == "test_custom_id_01" })
    }

    @Test
    fun testEncryptionRoundTripProbe() {
        val probePassed = storage.testEncryptionRoundTrip()
        assertTrue("Cryptographic self-test roundtrip should succeed", probePassed)
    }

    @Test
    fun testBiometricGatedSecretStorageAndAccessControl() {
        val secretId = "exec_sec_bio_001"
        val rawSecret = "ALPHA-DEFCON-TOP-SECRET-KEY-99"
        val entry = SecureVaultEntry(
            id = secretId,
            alias = "Executive Defense Override Directive",
            secretValue = rawSecret,
            category = VaultCategory.ACCESS_TOKEN,
            clearanceRequirement = ExecutiveClearanceRequirement.LEVEL_V_BIOMETRIC_GATED,
            notes = "Level-V Biometric authorization required"
        )
        storage.saveVaultEntry(entry)

        // Verify unverified biometric state returns null for plaintext access
        val unverifiedAccess = storage.getExecutiveSecret(secretId, isBiometricVerified = false)
        assertNull("Unverified biometric access must return null for Level-V gated secret", unverifiedAccess)

        // Verify verified biometric state returns decrypted plaintext
        val verifiedAccess = storage.getExecutiveSecret(secretId, isBiometricVerified = true)
        assertEquals("Verified biometric access must return decrypted secret", rawSecret, verifiedAccess)

        // Verify display masking
        val displayEntriesLocked = storage.getVaultEntriesForDisplay(isBiometricVerified = false)
        val lockedEntry = displayEntriesLocked.find { it.id == secretId }
        assertNotNull(lockedEntry)
        assertEquals(AegisEncryptedStorage.MASKED_BIOMETRIC_LOCKED, lockedEntry?.secretValue)

        val displayEntriesUnlocked = storage.getVaultEntriesForDisplay(isBiometricVerified = true)
        val unlockedEntry = displayEntriesUnlocked.find { it.id == secretId }
        assertNotNull(unlockedEntry)
        assertEquals(rawSecret, unlockedEntry?.secretValue)
    }

    @Test
    fun testStandardSecretNotGatedByBiometric() {
        val standard = storage.storeExecutiveSecret(
            alias = "Public BigQuery API Token",
            secret = "bq-analytics-sample-key-123",
            category = VaultCategory.API_KEY,
            clearanceRequirement = ExecutiveClearanceRequirement.STANDARD_ENCRYPTED,
            notes = "Standard hardware KeyStore encrypted"
        )

        // Standard encrypted secrets do not require biometric verification to read
        val readWithoutBio = storage.getExecutiveSecret(standard.id, isBiometricVerified = false)
        assertEquals("Standard secrets should be readable without biometrics", "bq-analytics-sample-key-123", readWithoutBio)

        val readWithBio = storage.getExecutiveSecret(standard.id, isBiometricVerified = true)
        assertEquals("bq-analytics-sample-key-123", readWithBio)
    }

    @Test
    fun testDefaultSeededDirectivesIncludeBiometricGating() {
        val entries = storage.vaultEntries.value
        val bioGatedCount = entries.count { it.isBiometricGated }
        assertTrue("Initial vault must contain Level-V biometric gated directives", bioGatedCount >= 2)
    }

    @Test
    fun testClearAllSecureData() {
        storage.setCustomApiKey("temp_api_key")
        storage.setClearancePassphrase("temp_passphrase")
        storage.clearAllSecureData()

        assertEquals("", storage.getCustomApiKey())
        assertEquals("", storage.getClearancePassphrase())
        assertTrue("Vault entries should be empty after wipe", storage.vaultEntries.value.isEmpty())
    }

    @Test
    fun testSaveAndRetrieveUserConfigurationTokens() {
        val testTokens = UserConfigurationTokens(
            primaryGeminiApiKey = "AIzaSyTest_PrimaryCognitiveKey_9901",
            secondaryProviderApiKey = "sk-ant-test-claude-gateway-key-7720",
            userAuthBearerToken = "eyJhbGciOiJFUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJleGVjdXRpdmUtMDEiLCJhdWQiOiJhZWdpcyJ9.sig_test",
            webhookSigningSecret = "whsec_hmac_sha256_aes_secure_secret",
            deviceEnrollmentToken = "dev_attest_hardware_tpm_token_4412",
            enterpriseGatewayUrl = "https://gateway.internal.aegis.corp/v1",
            lastRotatedTimestamp = 1700000000000L
        )

        storage.saveUserConfigTokens(testTokens)

        val retrieved = storage.getUserConfigTokens()
        assertEquals("AIzaSyTest_PrimaryCognitiveKey_9901", retrieved.primaryGeminiApiKey)
        assertEquals("sk-ant-test-claude-gateway-key-7720", retrieved.secondaryProviderApiKey)
        assertEquals(testTokens.userAuthBearerToken, retrieved.userAuthBearerToken)
        assertEquals("whsec_hmac_sha256_aes_secure_secret", retrieved.webhookSigningSecret)
        assertEquals("dev_attest_hardware_tpm_token_4412", retrieved.deviceEnrollmentToken)
        assertEquals("https://gateway.internal.aegis.corp/v1", retrieved.enterpriseGatewayUrl)
        assertEquals(1700000000000L, retrieved.lastRotatedTimestamp)

        // Verify state flow is synced
        assertEquals(retrieved, storage.userConfigTokens.value)

        // Verify masking
        assertTrue(retrieved.maskedBearerToken.contains("••••••••"))
        assertTrue(retrieved.maskedWebhookSecret.contains("••••••••"))
        assertTrue(retrieved.isConfigured)
    }

    @Test
    fun testIndividualTokenSetters() {
        storage.setUserAuthBearerToken("bearer_token_single_update")
        assertEquals("bearer_token_single_update", storage.userConfigTokens.value.userAuthBearerToken)

        storage.setSecondaryProviderApiKey("sk-secondary-provider-key")
        assertEquals("sk-secondary-provider-key", storage.userConfigTokens.value.secondaryProviderApiKey)

        storage.setWebhookSigningSecret("whsec_single_secret")
        assertEquals("whsec_single_secret", storage.userConfigTokens.value.webhookSigningSecret)

        storage.setDeviceEnrollmentToken("dev_enrollment_single")
        assertEquals("dev_enrollment_single", storage.userConfigTokens.value.deviceEnrollmentToken)

        storage.setEnterpriseGatewayUrl("https://ai-gateway.aegis.local")
        assertEquals("https://ai-gateway.aegis.local", storage.userConfigTokens.value.enterpriseGatewayUrl)
    }

    @Test
    fun testRotateAllConfigurationTokens() {
        val initialTokens = UserConfigurationTokens(
            primaryGeminiApiKey = "AIzaSyPreservedKey_123",
            secondaryProviderApiKey = "sk-ant-preserved-key",
            userAuthBearerToken = "bearer_auth_token",
            webhookSigningSecret = "whsec_old_nonce",
            deviceEnrollmentToken = "dev_attest_old_nonce",
            lastRotatedTimestamp = 1000L
        )
        storage.saveUserConfigTokens(initialTokens)

        val rotated = storage.rotateAllConfigurationTokens()

        // Preserved keys
        assertEquals("AIzaSyPreservedKey_123", rotated.primaryGeminiApiKey)
        assertEquals("sk-ant-preserved-key", rotated.secondaryProviderApiKey)
        assertEquals("bearer_auth_token", rotated.userAuthBearerToken)

        // Rotated nonces
        assertNotEquals("whsec_old_nonce", rotated.webhookSigningSecret)
        assertNotEquals("dev_attest_old_nonce", rotated.deviceEnrollmentToken)
        assertTrue(rotated.webhookSigningSecret.startsWith("whsec_rot_"))
        assertTrue(rotated.deviceEnrollmentToken.startsWith("dev_attest_rot_"))
        assertTrue(rotated.lastRotatedTimestamp > 1000L)
    }
}
