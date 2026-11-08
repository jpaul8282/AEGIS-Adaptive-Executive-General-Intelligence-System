package com.example.security

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.viewmodel.AegisViewModel
import com.example.viewmodel.ExecutiveClearanceLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AegisBiometricTest {

    @Test
    fun testBiometricCapabilityDetection() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val status = AegisBiometricManager.checkBiometricStatus(context)
        assertNotNull(status)
        // In Robolectric environment without hardware, status should be non-null and structured
        assertTrue(status.code.isNotBlank())
        assertTrue(status.title.isNotBlank())
    }

    @Test
    fun testBiometricClearanceElevation() {
        val app = ApplicationProvider.getApplicationContext<android.app.Application>()
        val viewModel = AegisViewModel(app)

        assertEquals(ExecutiveClearanceLevel.LEVEL_IV_ENCRYPTED, viewModel.clearanceLevel.value)
        assertEquals(false, viewModel.isBiometricVerified.value)

        // Elevate clearance via biometric success
        viewModel.onBiometricAuthSuccess(cryptoAuthenticated = true)

        assertEquals(ExecutiveClearanceLevel.LEVEL_V_BIOMETRIC_VERIFIED, viewModel.clearanceLevel.value)
        assertEquals(true, viewModel.isBiometricVerified.value)
        assertNotNull(viewModel.biometricVerificationTimestamp.value)

        // Revoke clearance
        viewModel.revokeBiometricClearance()
        assertEquals(ExecutiveClearanceLevel.LEVEL_IV_ENCRYPTED, viewModel.clearanceLevel.value)
        assertEquals(false, viewModel.isBiometricVerified.value)
    }

    @Test
    fun testBiometricElevationUnlocksClassifiedExecutiveStorage() {
        val app = ApplicationProvider.getApplicationContext<android.app.Application>()
        val viewModel = AegisViewModel(app)

        val entry = viewModel.storeExecutiveSecret(
            alias = "Top Secret Strategy Directive",
            secret = "TOP_SECRET_BOARD_DIRECTIVE_ZULU",
            category = com.example.data.VaultCategory.CONFIDENTIAL_NOTE,
            clearanceRequirement = com.example.data.ExecutiveClearanceRequirement.LEVEL_V_BIOMETRIC_GATED
        )

        // Before biometric verification, secret is gated
        assertEquals(false, viewModel.isBiometricVerified.value)
        val lockedSecret = viewModel.getExecutiveSecret(entry.id)
        org.junit.Assert.assertNull("Classified secret must be null when biometric is unverified", lockedSecret)

        // Elevate via biometric authentication
        viewModel.onBiometricAuthSuccess(cryptoAuthenticated = true)
        assertEquals(true, viewModel.isBiometricVerified.value)

        // After biometric verification, secret is unsealed
        val unlockedSecret = viewModel.getExecutiveSecret(entry.id)
        assertEquals("TOP_SECRET_BOARD_DIRECTIVE_ZULU", unlockedSecret)

        // Demoting clearance reseals the secret
        viewModel.revokeBiometricClearance()
        assertEquals(false, viewModel.isBiometricVerified.value)
        val resealedSecret = viewModel.getExecutiveSecret(entry.id)
        org.junit.Assert.assertNull("Classified secret must be sealed again after clearance revocation", resealedSecret)
    }
}
