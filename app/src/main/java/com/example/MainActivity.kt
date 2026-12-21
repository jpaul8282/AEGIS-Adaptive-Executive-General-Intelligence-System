package com.example

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.FragmentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Shield
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AegisDeepLinkDestination
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.AegisViewModel
import kotlinx.coroutines.launch

class MainActivity : FragmentActivity() {
    private val viewModel: AegisViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Handle initial deep link launch if app started via intent-filter
        intent?.data?.let { uri ->
            viewModel.handleDeepLink(uri)
        }

        setContent {
            AegisTheme {
                AegisMainScreen(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        // Handle runtime deep link resolution in singleTop mode
        intent.data?.let { uri ->
            viewModel.handleDeepLink(uri)
        }
    }
}

@Composable
fun AegisMainScreen(
    viewModel: AegisViewModel = viewModel()
) {
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val auditLogs by viewModel.auditLogs.collectAsStateWithLifecycle()
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val selectedDomain by viewModel.selectedDomain.collectAsStateWithLifecycle()
    val isProcessing by viewModel.isProcessing.collectAsStateWithLifecycle()
    val lastSecurityStatus by viewModel.lastSecurityStatus.collectAsStateWithLifecycle()
    val queryText by viewModel.currentQueryText.collectAsStateWithLifecycle()
    val authState by viewModel.authState.collectAsStateWithLifecycle()
    val currentSessionId by viewModel.currentSessionId.collectAsStateWithLifecycle()
    val sessions by viewModel.sessions.collectAsStateWithLifecycle()
    val vaultEntries by viewModel.vaultEntries.collectAsStateWithLifecycle()
    val activeCustomApiKey by viewModel.activeCustomApiKey.collectAsStateWithLifecycle()
    val clearancePassphrase by viewModel.clearancePassphrase.collectAsStateWithLifecycle()
    val userConfigTokens by viewModel.userConfigTokens.collectAsStateWithLifecycle()
    val incidentState by viewModel.incidentState.collectAsStateWithLifecycle()

    val biometricCapability by viewModel.biometricCapability.collectAsStateWithLifecycle()
    val isBiometricVerified by viewModel.isBiometricVerified.collectAsStateWithLifecycle()
    val clearanceLevel by viewModel.clearanceLevel.collectAsStateWithLifecycle()
    val biometricTimestamp by viewModel.biometricVerificationTimestamp.collectAsStateWithLifecycle()
    val tacticalTelemetry by viewModel.tacticalTelemetry.collectAsStateWithLifecycle()
    val dexReport by viewModel.dexOptimizationReport.collectAsStateWithLifecycle()
    val isOptimizingDex by viewModel.isOptimizingDex.collectAsStateWithLifecycle()
    val dexOptimizationLog by viewModel.dexOptimizationLog.collectAsStateWithLifecycle()
    val deepLinkDestination by viewModel.deepLinkDestination.collectAsStateWithLifecycle()

    var showTacticalOverview by remember { mutableStateOf(false) }
    var showAuditDialog by remember { mutableStateOf(false) }
    var showTasksDialog by remember { mutableStateOf(false) }
    var showAuthDialog by remember { mutableStateOf(false) }
    var showSessionsDialog by remember { mutableStateOf(false) }
    var showVaultDialog by remember { mutableStateOf(false) }
    var showSsfDialog by remember { mutableStateOf(false) }
    var showBiometricDialog by remember { mutableStateOf(false) }
    var showIncidentDialog by remember { mutableStateOf(false) }
    var ssfInitialTab by remember { mutableIntStateOf(0) }

    // Intercept back button when tactical overview is visible
    BackHandler(enabled = showTacticalOverview) {
        showTacticalOverview = false
    }

    // Observe and dispatch incoming deep links
    LaunchedEffect(deepLinkDestination) {
        when (val dest = deepLinkDestination) {
            is AegisDeepLinkDestination.TacticalOverview -> {
                showTacticalOverview = true
                viewModel.clearDeepLinkDestination()
            }
            is AegisDeepLinkDestination.SecureVault -> {
                showVaultDialog = true
                viewModel.clearDeepLinkDestination()
            }
            is AegisDeepLinkDestination.BiometricClearance -> {
                showBiometricDialog = true
                viewModel.clearDeepLinkDestination()
            }
            is AegisDeepLinkDestination.DexOptimizer -> {
                ssfInitialTab = 0
                showSsfDialog = true
                viewModel.generateDexCodeOptimization()
                viewModel.clearDeepLinkDestination()
            }
            is AegisDeepLinkDestination.RetraceMapping -> {
                ssfInitialTab = 1
                showSsfDialog = true
                viewModel.clearDeepLinkDestination()
            }
            is AegisDeepLinkDestination.NativeSymbols -> {
                ssfInitialTab = 2
                showSsfDialog = true
                viewModel.clearDeepLinkDestination()
            }
            is AegisDeepLinkDestination.SsfTerminal -> {
                ssfInitialTab = dest.initialTab
                showSsfDialog = true
                viewModel.clearDeepLinkDestination()
            }
            is AegisDeepLinkDestination.SecurityIncidentWorkflow -> {
                showIncidentDialog = true
                viewModel.clearDeepLinkDestination()
            }
            is AegisDeepLinkDestination.ChatSession -> {
                showTacticalOverview = false
                viewModel.selectSession(dest.sessionId)
                viewModel.clearDeepLinkDestination()
            }
            is AegisDeepLinkDestination.DomainDirective -> {
                showTacticalOverview = false
                viewModel.selectDomain(dest.domain)
                viewModel.clearDeepLinkDestination()
            }
            is AegisDeepLinkDestination.Unknown -> {
                viewModel.clearDeepLinkDestination()
            }
            null -> {}
        }
    }

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val showScrollToBottom by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex < messages.size - 3
        }
    }

    // Auto-scroll chat to latest message
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("aegis_main_scaffold"),
        topBar = {
            Column {
                AegisHeader(
                    selectedDomain = selectedDomain,
                    lastSecurityStatus = lastSecurityStatus,
                    authState = authState,
                    onOpenAuthDialog = { showAuthDialog = true },
                    onOpenSessions = { showSessionsDialog = true },
                    onOpenAuditLogs = {
                        showAuditDialog = true
                    },
                    onOpenTasks = {
                        showTasksDialog = true
                    },
                    onOpenVault = {
                        showVaultDialog = true
                    },
                    onOpenSsfSecurity = {
                        showSsfDialog = true
                    },
                    isBiometricVerified = isBiometricVerified,
                    onOpenBiometric = {
                        showBiometricDialog = true
                    },
                    onOpenTacticalOverview = {
                        showTacticalOverview = !showTacticalOverview
                    },
                    isTacticalActive = showTacticalOverview
                )

                // High-Contrast Mode Selector Bar: Directives vs Tactical Overview
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AegisSurfaceDark)
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = if (!showTacticalOverview) AegisGoldPrimary.copy(alpha = 0.2f) else AegisSurfaceVariantDark,
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (!showTacticalOverview) AegisGoldPrimary else AegisBorderDark
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { showTacticalOverview = false }
                            .testTag("mode_directives_tab")
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Chat,
                                contentDescription = "Directives",
                                tint = if (!showTacticalOverview) AegisGoldPrimary else AegisTextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "DIRECTIVES",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                    letterSpacing = 1.sp
                                ),
                                color = if (!showTacticalOverview) AegisGoldPrimary else AegisTextSecondary
                            )
                        }
                    }

                    Surface(
                        color = if (showTacticalOverview) AegisCyanAccent.copy(alpha = 0.2f) else AegisSurfaceVariantDark,
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (showTacticalOverview) AegisCyanAccent else AegisBorderDark
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { showTacticalOverview = true }
                            .testTag("mode_tactical_tab")
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Radar,
                                contentDescription = "Tactical Overview",
                                tint = if (showTacticalOverview) AegisCyanAccent else AegisTextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "TACTICAL OVERVIEW",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                    letterSpacing = 1.sp
                                ),
                                color = if (showTacticalOverview) AegisCyanAccent else AegisTextSecondary
                            )
                        }
                    }

                    Surface(
                        color = AegisSecurityGreen.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, AegisSecurityGreen.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .clickable {
                                ssfInitialTab = 3
                                showSsfDialog = true
                            }
                            .testTag("mode_deeplinks_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Link,
                                contentDescription = "Deep Links & SSF Terminal",
                                tint = AegisSecurityGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "LINKS",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                    letterSpacing = 1.sp
                                ),
                                color = AegisSecurityGreen
                            )
                        }
                    }

                    Surface(
                        color = (if (incidentState.isWorkflowRunning) AegisAlertRed else AegisGoldPrimary).copy(alpha = 0.15f),
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (incidentState.isWorkflowRunning) AegisAlertRed else AegisGoldPrimary.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier
                            .clickable { showIncidentDialog = true }
                            .testTag("mode_incident_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (incidentState.isWorkflowRunning) Icons.Default.Warning else Icons.Default.Shield,
                                contentDescription = "Security Response Workflow",
                                tint = if (incidentState.isWorkflowRunning) AegisAlertRed else AegisGoldPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (incidentState.isWorkflowRunning) "DEFCON-1" else "INCIDENT",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                    letterSpacing = 1.sp
                                ),
                                color = if (incidentState.isWorkflowRunning) AegisAlertRed else AegisGoldPrimary
                            )
                        }
                    }
                }

                if (!showTacticalOverview) {
                    DomainSelectorBar(
                        selectedDomain = selectedDomain,
                        onSelectDomain = { viewModel.selectDomain(it) }
                    )
                }
            }
        },
        bottomBar = {
            if (!showTacticalOverview) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    QuickPromptSuggestions(
                        selectedDomain = selectedDomain,
                        onPromptSelected = { prompt ->
                            viewModel.updateQueryText(prompt)
                        }
                    )
                    QueryInputField(
                        queryText = queryText,
                        onQueryChanged = { viewModel.updateQueryText(it) },
                        onSubmit = { viewModel.submitQuery(it) },
                        isProcessing = isProcessing
                    )
                }
            }
        },
        floatingActionButton = {
            AnimatedVisibility(
                visible = !showTacticalOverview && showScrollToBottom && messages.isNotEmpty(),
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut()
            ) {
                FloatingActionButton(
                    onClick = {
                        coroutineScope.launch {
                            listState.animateScrollToItem(messages.size - 1)
                        }
                    },
                    containerColor = AegisGoldPrimary,
                    contentColor = Color.Black,
                    shape = CircleShape,
                    modifier = Modifier
                        .padding(bottom = 16.dp)
                        .testTag("scroll_to_bottom_fab")
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Scroll to latest message"
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            AegisBackgroundCanvas()

            if (showTacticalOverview) {
                TacticalOverviewScreen(
                    telemetry = tacticalTelemetry,
                    auditLogs = auditLogs,
                    incidentState = incidentState,
                    clearanceLevel = clearanceLevel,
                    isBiometricVerified = isBiometricVerified,
                    onExecuteRadarSweep = { viewModel.executeRadarDiagnosticSweep() },
                    onCalibrateNeuralLattice = { viewModel.calibrateNeuralCluster() },
                    onElevateBiometric = { showBiometricDialog = true },
                    onRunKeystoreTest = { viewModel.runKeystoreIntegrityTest() },
                    onNeutralizeThreat = { viewModel.neutralizeRadarThreat(it) },
                    onClose = { showTacticalOverview = false },
                    onOpenIncidentWorkflow = { showIncidentDialog = true },
                    onGenerateDexOptimization = { viewModel.generateDexCodeOptimization() },
                    isOptimizingDex = isOptimizingDex,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    NeuralProcessingIndicator(isProcessing = isProcessing)

                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(top = 8.dp, bottom = 12.dp)
                    ) {
                        items(messages) { message ->
                            ChatMessageItem(message = message)
                        }
                    }
                }
            }
        }

        if (showSessionsDialog) {
            ChatSessionsDialog(
                currentSessionId = currentSessionId,
                sessions = sessions,
                onDismiss = { showSessionsDialog = false },
                onSelectSession = { viewModel.selectSession(it) },
                onCreateNewSession = { viewModel.createNewSession(it) },
                onDeleteSession = { viewModel.deleteSession(it) }
            )
        }

        if (showAuthDialog) {
            AegisAuthDialog(
                authState = authState,
                onDismiss = { showAuthDialog = false },
                onSignInWithGoogle = { viewModel.signInWithGoogle() },
                onSignInWithEmail = { email, pass -> viewModel.signInWithEmail(email, pass) },
                onSignInAnonymously = { viewModel.signInAnonymously() },
                onSignOut = { viewModel.signOut() }
            )
        }

        if (showAuditDialog) {
            SecurityAuditDialog(
                auditLogs = auditLogs,
                onDismiss = { showAuditDialog = false },
                onClearLogs = { viewModel.clearAuditLogs() }
            )
        }

        if (showTasksDialog) {
            ExecutiveTasksDialog(
                tasks = tasks,
                onDismiss = { showTasksDialog = false },
                onAddTask = { title, cat, prio, due ->
                    viewModel.addTask(title, cat, prio, due)
                },
                onToggleTask = { viewModel.toggleTaskCompletion(it) },
                onDeleteTask = { viewModel.deleteTask(it) }
            )
        }

        if (showVaultDialog) {
            AegisVaultDialog(
                activeCustomApiKey = activeCustomApiKey,
                clearancePassphrase = clearancePassphrase,
                vaultEntries = vaultEntries,
                userConfigTokens = userConfigTokens,
                onSaveApiKey = { viewModel.saveCustomApiKey(it) },
                onSaveClearance = { viewModel.saveClearancePassphrase(it) },
                onSaveConfigTokens = { viewModel.saveUserConfigTokens(it) },
                onRotateTokens = { viewModel.rotateConfigurationTokens() },
                onSaveEntry = { alias, secret, category, notes, requirement ->
                    viewModel.saveVaultEntry(alias, secret, category, notes, requirement)
                },
                onDeleteEntry = { viewModel.deleteVaultEntry(it) },
                onClearAll = { viewModel.clearAllVaultData() },
                onRunIntegrityTest = { viewModel.runKeystoreIntegrityTest() },
                onDismiss = { showVaultDialog = false },
                isBiometricVerified = isBiometricVerified,
                onTriggerBiometric = { showBiometricDialog = true }
            )
        }

        if (showSsfDialog) {
            SsfSecurityDossierDialog(
                onDismiss = { showSsfDialog = false },
                dexReport = dexReport,
                isOptimizingDex = isOptimizingDex,
                dexOptimizationLog = dexOptimizationLog,
                onGenerateDexOptimization = { viewModel.generateDexCodeOptimization() },
                initialTab = ssfInitialTab,
                onRetraceStackTrace = { viewModel.retraceStackTrace(it) },
                onDispatchDeepLink = { viewModel.handleDeepLink(it) }
            )
        }

        if (showBiometricDialog) {
            AegisBiometricDialog(
                clearanceLevel = clearanceLevel,
                isBiometricVerified = isBiometricVerified,
                biometricCapability = biometricCapability,
                biometricTimestamp = biometricTimestamp,
                onAuthenticateSuccess = { crypto ->
                    viewModel.onBiometricAuthSuccess(crypto)
                },
                onAuthenticateError = { code, msg ->
                    viewModel.onBiometricAuthError(code, msg)
                },
                onAuthenticateFailed = {
                    viewModel.onBiometricAuthFailed()
                },
                onRevokeClearance = {
                    viewModel.revokeBiometricClearance()
                },
                onDismiss = { showBiometricDialog = false }
            )
        }

        if (showIncidentDialog) {
            AegisSecurityResponseWorkflowDialog(
                incidentState = incidentState,
                onRunScenario = { viewModel.runIncidentWorkflow(it) },
                onAuthorizeCountermeasure = { viewModel.authorizeManualCountermeasure() },
                onToggleBiometricLockdown = { viewModel.toggleIncidentBiometricLockdown() },
                onClearLogs = { viewModel.clearIncidentLogs() },
                onDismiss = { showIncidentDialog = false },
                onElevateBiometric = { showBiometricDialog = true }
            )
        }
    }
}
