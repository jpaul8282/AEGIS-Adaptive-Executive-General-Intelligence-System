package com.example.data

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.viewmodel.AegisViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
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
class AegisIncidentResponseTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var application: Application
    private lateinit var manager: AegisIncidentResponseManager
    private lateinit var viewModel: AegisViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        application = ApplicationProvider.getApplicationContext()
        manager = AegisIncidentResponseManager()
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
    fun testPresetScenariosAreConfiguredCorrectly() {
        val scenarios = AegisIncidentResponseManager.PRESET_SCENARIOS
        assertEquals(4, scenarios.size)

        // Verify THREAT-INJ-09
        val promptInjection = scenarios.find { it.id == "THREAT-INJ-09" }
        assertNotNull(promptInjection)
        assertEquals(IncidentSeverity.CRITICAL, promptInjection?.severity)
        assertTrue(promptInjection?.mitreAttackCode?.contains("T1055.012") == true)
        assertTrue(promptInjection?.recommendedCountermeasure?.isNotEmpty() == true)

        // Verify THREAT-KST-44
        val keystoreBrute = scenarios.find { it.id == "THREAT-KST-44" }
        assertNotNull(keystoreBrute)
        assertEquals(IncidentSeverity.CRITICAL, keystoreBrute?.severity)
        assertTrue(keystoreBrute?.mitreAttackCode?.contains("T1555.001") == true)

        // Verify THREAT-DOS-71
        val dosSaturation = scenarios.find { it.id == "THREAT-DOS-71" }
        assertNotNull(dosSaturation)
        assertEquals(IncidentSeverity.HIGH, dosSaturation?.severity)

        // Verify THREAT-LNK-88
        val linkHijack = scenarios.find { it.id == "THREAT-LNK-88" }
        assertNotNull(linkHijack)
        assertEquals(IncidentSeverity.ELEVATED, linkHijack?.severity)
    }

    @Test
    fun testInitialIncidentState() {
        val state = manager.state.value
        assertEquals(WorkflowPhase.DETECT, state.currentPhase)
        assertFalse(state.isWorkflowRunning)
        assertFalse(state.biometricLockdownArmed)
        assertEquals(0.0f, state.anomalyScore, 0.001f)
        assertEquals(0.0f, state.progress, 0.001f)
        assertNull(state.postMortemReport)
        assertNull(state.activeScenario)
    }

    @Test
    fun testFullIncidentLifecycleSimulation() = runTest {
        val scenario = AegisIncidentResponseManager.PRESET_SCENARIOS[0]
        val phasesEncountered = mutableListOf<WorkflowPhase>()

        manager.runIncidentWorkflow(
            scenario = scenario,
            delayStepMs = 0L,
            onPhaseChange = { phasesEncountered.add(it) }
        )
        advanceUntilIdle()

        val finalState = manager.state.value

        // Assert phase progression occurred
        assertTrue(phasesEncountered.contains(WorkflowPhase.DETECT))
        assertTrue(phasesEncountered.contains(WorkflowPhase.INVESTIGATE))
        assertTrue(phasesEncountered.contains(WorkflowPhase.RESPOND))
        assertTrue(phasesEncountered.contains(WorkflowPhase.RECOVER))

        assertEquals(WorkflowPhase.RECOVER, finalState.currentPhase)
        assertFalse(finalState.isWorkflowRunning)
        assertEquals(1.0f, finalState.progress, 0.001f)
        assertEquals(0.0f, finalState.anomalyScore, 0.001f) // Anomaly score drops after recovery

        // Verify generated post-mortem report
        val postMortem = finalState.postMortemReport
        assertNotNull(postMortem)
        assertTrue(postMortem?.incidentId?.startsWith("INC-") == true)
        assertEquals(scenario.title, postMortem?.scenarioTitle)
        assertEquals(scenario.mitreAttackCode, postMortem?.mitreAttackTaxonomy)
        assertNotNull(postMortem?.cryptographicVerificationDigest)
        assertTrue(postMortem?.cryptographicVerificationDigest?.startsWith("SHA256:") == true)
        assertTrue(postMortem?.automatedActionsTaken?.size ?: 0 >= 4)

        // Verify log events were recorded
        assertTrue(finalState.timelineLogs.isNotEmpty())
        assertTrue(finalState.timelineLogs.any { it.phase == WorkflowPhase.DETECT })
        assertTrue(finalState.timelineLogs.any { it.phase == WorkflowPhase.INVESTIGATE })
        assertTrue(finalState.timelineLogs.any { it.phase == WorkflowPhase.RESPOND })
        assertTrue(finalState.timelineLogs.any { it.phase == WorkflowPhase.RECOVER })
    }

    @Test
    fun testManualCountermeasureAuthorization() {
        val initialLogs = manager.state.value.timelineLogs.size
        manager.authorizeManualCountermeasure()

        val updatedState = manager.state.value
        assertEquals(initialLogs + 1, updatedState.timelineLogs.size)
        assertTrue(updatedState.countermeasureAuthorized)
        assertTrue(updatedState.blastRadiusQuarantined)
        val lastLog = updatedState.timelineLogs.last()
        assertTrue(lastLog.message.contains("Executive authorized"))
    }

    @Test
    fun testBiometricLockdownToggle() {
        assertFalse(manager.state.value.biometricLockdownArmed)

        manager.toggleBiometricLockdown()
        assertTrue(manager.state.value.biometricLockdownArmed)
        val lockdownLog = manager.state.value.timelineLogs.last()
        assertTrue(lockdownLog.message.contains("EMERGENCY BIOMETRIC LOCKDOWN"))

        manager.toggleBiometricLockdown()
        assertFalse(manager.state.value.biometricLockdownArmed)
        val releaseLog = manager.state.value.timelineLogs.last()
        assertTrue(releaseLog.message.contains("lifted"))
    }

    @Test
    fun testClearIncidentLogs() = runTest {
        val scenario = AegisIncidentResponseManager.PRESET_SCENARIOS[1]
        manager.runIncidentWorkflow(scenario, delayStepMs = 0L)
        advanceUntilIdle()

        assertTrue(manager.state.value.timelineLogs.isNotEmpty())
        assertNotNull(manager.state.value.postMortemReport)

        manager.clearIncidentLogs()
        val clearedState = manager.state.value
        assertEquals(1, clearedState.timelineLogs.size)
        assertNull(clearedState.postMortemReport)
        assertNull(clearedState.activeScenario)
    }

    @Test
    fun testViewModelIncidentWorkflowIntegration() = runTest {
        val scenario = AegisIncidentResponseManager.PRESET_SCENARIOS[2] // DoS Saturation

        viewModel.runIncidentWorkflow(scenario, delayStepMs = 0L)
        advanceUntilIdle()

        val incidentState = viewModel.incidentState.value
        assertEquals(WorkflowPhase.RECOVER, incidentState.currentPhase)
        assertNotNull(incidentState.postMortemReport)
        assertEquals(scenario.title, incidentState.postMortemReport?.scenarioTitle)

        // Verify audit logs received the incident entry
        val database = AegisDatabase.getDatabase(application)
        val allLogs = database.aegisDao().getAllAuditLogs().first()
        val incidentAudit = allLogs.find { it.query.contains("INCIDENT_WORKFLOW: ${scenario.id}") }
        assertNotNull("Expected Room audit log for completed incident workflow", incidentAudit)
        assertTrue(incidentAudit?.securityStatus?.contains("THREAT_NEUTRALIZED") == true)
    }

    @Test
    fun testDeepLinkParserSupportsIncidentWorkflow() {
        val uri1 = android.net.Uri.parse("aegis://incident")
        val dest1 = AegisDeepLinkParser.parse(uri1)
        assertEquals(AegisDeepLinkDestination.SecurityIncidentWorkflow, dest1)

        val uri2 = android.net.Uri.parse("aegis://response")
        val dest2 = AegisDeepLinkParser.parse(uri2)
        assertEquals(AegisDeepLinkDestination.SecurityIncidentWorkflow, dest2)

        val uri3 = android.net.Uri.parse("aegis://workflow")
        val dest3 = AegisDeepLinkParser.parse(uri3)
        assertEquals(AegisDeepLinkDestination.SecurityIncidentWorkflow, dest3)

        val uri4 = android.net.Uri.parse("https://aegis.system/incident")
        val dest4 = AegisDeepLinkParser.parse(uri4)
        assertEquals(AegisDeepLinkDestination.SecurityIncidentWorkflow, dest4)
    }
}
