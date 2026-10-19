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
@Config(sdk = [34])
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
    fun testClearAllSecureData() {
        storage.setCustomApiKey("temp_api_key")
        storage.setClearancePassphrase("temp_passphrase")
        storage.clearAllSecureData()

        assertEquals("", storage.getCustomApiKey())
        assertEquals("", storage.getClearancePassphrase())
        assertTrue("Vault entries should be empty after wipe", storage.vaultEntries.value.isEmpty())
    }
}
