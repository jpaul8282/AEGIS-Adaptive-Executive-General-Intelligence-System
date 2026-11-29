package com.example.ui.components

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.data.*
import com.example.viewmodel.AegisViewModel
import com.example.viewmodel.ExecutiveClearanceLevel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@OptIn(ExperimentalCoroutinesApi::class)
class TacticalOverviewRobolectricTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var application: Application
    private lateinit var viewModel: AegisViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        application = ApplicationProvider.getApplicationContext()
        viewModel = AegisViewModel(application)
    }

    @After
    fun tearDown() {
        testDispatcher.scheduler.advanceUntilIdle()
        try {
            Dispatchers.resetMain()
        } catch (_: Throwable) {}
    }

    @Test
    fun testDefaultTacticalTelemetryInitialized() {
        val telemetry = viewModel.tacticalTelemetry.value

        assertNotNull(telemetry)
        assertEquals(TacticalThreatLevel.DEFCON_5_NOMINAL, telemetry.threatLevel)
        assertTrue(telemetry.systemHealth.coreIntegrityPercent > 0.95f)
        assertTrue(telemetry.systemHealth.hardwareKeyStoreActive)
        assertEquals(5, telemetry.radarBlips.size)
        assertEquals(6, telemetry.neuralNodes.size)
        assertEquals(6, telemetry.aiMetrics.activeNodesOnline)
    }

    @Test
    fun testRadarDiagnosticSweepExecution() = runTest {
        viewModel.executeRadarDiagnosticSweep(delayMs = 0L)
        advanceUntilIdle()

        val updatedTelemetry = viewModel.tacticalTelemetry.value
        assertFalse(updatedTelemetry.isScanningActive)
        assertTrue(updatedTelemetry.radarBlips.isNotEmpty())
        assertEquals("RADAR-PROBE", updatedTelemetry.radarBlips.first().label.take(11))
        assertTrue(updatedTelemetry.systemHealth.coreIntegrityPercent > 0.90f)
    }

    @Test
    fun testNeuralClusterCalibration() = runTest {
        val initialHistorySize = viewModel.tacticalTelemetry.value.aiMetrics.latencyHistory.size

        viewModel.calibrateNeuralCluster()
        advanceUntilIdle()

        val updatedMetrics = viewModel.tacticalTelemetry.value.aiMetrics
        assertEquals("CALIBRATED • OPTIMAL", updatedMetrics.status)
        assertTrue(updatedMetrics.avgLatencyMs in 100..130)
        assertTrue(updatedMetrics.throughputTokensPerSec in 80..105)
        assertEquals(initialHistorySize, updatedMetrics.latencyHistory.size)
    }

    @Test
    fun testNeutralizeRadarThreat() = runTest {
        val targetBlipId = "blip_02" // PII-FILTER-02

        viewModel.neutralizeRadarThreat(targetBlipId)
        advanceUntilIdle()

        val neutralizedBlip = viewModel.tacticalTelemetry.value.radarBlips.firstOrNull { it.id == targetBlipId }
        assertNotNull(neutralizedBlip)
        assertTrue(neutralizedBlip!!.isNeutralized)
        assertEquals(TacticalThreatLevel.DEFCON_5_NOMINAL, neutralizedBlip.threatLevel)
    }

    @Test
    fun testTelemetryUptimeIncrement() {
        val initialUptime = viewModel.tacticalTelemetry.value.systemHealth.uptimeSeconds

        viewModel.refreshTacticalTelemetry()

        val newUptime = viewModel.tacticalTelemetry.value.systemHealth.uptimeSeconds
        assertEquals(initialUptime + 60, newUptime)
    }

    @Test
    fun testDefaultDexOptimizationReport() {
        val report = viewModel.dexOptimizationReport.value
        assertNotNull(report)
        assertTrue(report.r8FullModeEnabled)
        assertTrue(report.multiDexCompacted)
        assertEquals(54820, report.originalMethodCount)
        assertEquals(21430, report.optimizedMethodCount)
        assertTrue(report.methodReductionPercent > 50f)
        assertTrue(report.sizeReductionPercent > 50f)
        assertEquals(5, report.inliningPasses)
    }

    @Test
    fun testGenerateDexCodeOptimizationExecution() = runTest {
        viewModel.generateDexCodeOptimization(delayMs = 0L)
        advanceUntilIdle()

        assertFalse(viewModel.isOptimizingDex.value)
        val report = viewModel.dexOptimizationReport.value
        assertEquals("DEXCODE_OPTIMIZED // R8 FULL MODE ARMED", report.status)
        assertTrue(viewModel.dexOptimizationLog.value.any { it.contains("DEX CODE OPTIMIZATION COMPLETE") })

        val health = viewModel.tacticalTelemetry.value.systemHealth
        assertTrue(health.dexOptimizationArmed)
        assertEquals(21430, health.dexMethodCount)
        assertTrue(health.dexReductionRatio > 60f)
    }

    @Test
    fun testDeepLinkParsingAndHandling() = runTest {
        val tacticalUri = android.net.Uri.parse("aegis://tactical")
        val parsedTactical = AegisDeepLinkParser.parse(tacticalUri)
        assertTrue(parsedTactical is AegisDeepLinkDestination.TacticalOverview)

        val vaultUri = android.net.Uri.parse("aegis://vault")
        val parsedVault = AegisDeepLinkParser.parse(vaultUri)
        assertTrue(parsedVault is AegisDeepLinkDestination.SecureVault)

        val retraceUri = android.net.Uri.parse("aegis://retrace")
        val parsedRetrace = AegisDeepLinkParser.parse(retraceUri)
        assertTrue(parsedRetrace is AegisDeepLinkDestination.RetraceMapping)

        val symbolsUri = android.net.Uri.parse("aegis://symbols")
        val parsedSymbols = AegisDeepLinkParser.parse(symbolsUri)
        assertTrue(parsedSymbols is AegisDeepLinkDestination.NativeSymbols)

        val webDexOptUri = android.net.Uri.parse("https://aegis.system/dexopt")
        val parsedWebDexOpt = AegisDeepLinkParser.parse(webDexOptUri)
        assertTrue(parsedWebDexOpt is AegisDeepLinkDestination.DexOptimizer)

        val domainUri = android.net.Uri.parse("aegis://directives?domain=HEALTH_WELLNESS")
        val parsedDomain = AegisDeepLinkParser.parse(domainUri)
        assertTrue(parsedDomain is AegisDeepLinkDestination.DomainDirective)
        assertEquals(com.example.data.AegisDomain.HEALTH_WELLNESS, (parsedDomain as AegisDeepLinkDestination.DomainDirective).domain)

        // Test dispatch through ViewModel
        viewModel.handleDeepLink(vaultUri)
        advanceUntilIdle()

        assertEquals("aegis://vault", viewModel.lastHandledDeepLink.value)
        assertTrue(viewModel.deepLinkDestination.value is AegisDeepLinkDestination.SecureVault)

        viewModel.clearDeepLinkDestination()
        assertNull(viewModel.deepLinkDestination.value)
    }

    @Test
    fun testRetraceStackTraceObfuscationMapping() {
        val obfuscatedTrace = """
            java.lang.SecurityException: Executive hardware key expired
                at com.example.shield.a.a(SourceFile:42)
                at com.example.shield.b.a(SourceFile:108)
                at com.example.shield.d.a(SourceFile:215)
        """.trimIndent()

        val retraced = viewModel.retraceStackTrace(obfuscatedTrace)

        assertTrue(retraced.contains("com.example.security.AegisBiometricManager.authenticateExecutive(AegisBiometricManager.kt:42)"))
        assertTrue(retraced.contains("com.example.data.AegisEncryptedStorage.storeSecret(AegisEncryptedStorage.kt:108)"))
        assertTrue(retraced.contains("com.example.viewmodel.AegisViewModel.generateDexCodeOptimization(AegisViewModel.kt:215)"))
        assertFalse(retraced.contains("SourceFile"))
    }
}
