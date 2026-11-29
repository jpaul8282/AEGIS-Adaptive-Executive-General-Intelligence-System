package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.*
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun AegisSecurityResponseWorkflowDialog(
    incidentState: IncidentResponseState,
    onRunScenario: (IncidentScenario) -> Unit,
    onAuthorizeCountermeasure: () -> Unit,
    onToggleBiometricLockdown: () -> Unit,
    onClearLogs: () -> Unit,
    onDismiss: () -> Unit,
    onElevateBiometric: () -> Unit = {}
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val logListState = rememberLazyListState()

    var selectedScenarioIndex by remember { mutableIntStateOf(0) }
    val currentScenario = AegisIncidentResponseManager.PRESET_SCENARIOS[selectedScenarioIndex]

    // Auto-scroll log feed as new events arrive
    LaunchedEffect(incidentState.timelineLogs.size) {
        if (incidentState.timelineLogs.isNotEmpty()) {
            logListState.animateScrollToItem(incidentState.timelineLogs.size - 1)
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "IncidentPulse")
    val alertAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alertAlpha"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .fillMaxHeight(0.94f)
                .clip(RoundedCornerShape(20.dp))
                .border(
                    width = 1.5.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            if (incidentState.isWorkflowRunning) AegisAlertRed else AegisGoldPrimary,
                            AegisCyanAccent.copy(alpha = 0.5f),
                            AegisBorderDark
                        )
                    ),
                    shape = RoundedCornerShape(20.dp)
                )
                .testTag("aegis_incident_response_dialog"),
            color = AegisSurfaceDark
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    if (incidentState.isWorkflowRunning) {
                                        AegisAlertRed.copy(alpha = alertAlpha * 0.4f)
                                    } else {
                                        AegisSecurityGreen.copy(alpha = 0.2f)
                                    }
                                )
                                .border(
                                    1.dp,
                                    if (incidentState.isWorkflowRunning) AegisAlertRed else AegisSecurityGreen,
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (incidentState.isWorkflowRunning) Icons.Default.Warning else Icons.Default.Shield,
                                contentDescription = "Security Status",
                                tint = if (incidentState.isWorkflowRunning) AegisAlertRed else AegisSecurityGreen,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "AEGIS Security Response Workflow",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = AegisGoldPrimary
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = if (incidentState.isWorkflowRunning) AegisAlertRed else AegisSecurityGreen
                                ) {
                                    Text(
                                        text = if (incidentState.isWorkflowRunning) "DEFCON-1 • ACTIVE BREACH" else "SENTINEL ONLINE",
                                        color = Color.Black,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 8.sp,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Autonomous Threat Detection • Neural Triaging • Active Countermeasures",
                                style = MaterialTheme.typography.labelSmall,
                                color = AegisTextSecondary
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_incident_dialog_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Response Center",
                            tint = AegisTextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Telemetry Quick Stats Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(AegisSurfaceVariantDark)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    QuickStat(label = "MTTM", value = "${incidentState.meanTimeToMitigateMs}ms", color = AegisCyanAccent)
                    QuickStat(label = "INCIDENTS NEUTRALIZED", value = "${incidentState.totalIncidentsHandled}", color = AegisSecurityGreen)
                    QuickStat(
                        label = "ANOMALY SCORE",
                        value = "${incidentState.anomalyScore.toInt()}%",
                        color = if (incidentState.anomalyScore > 60) AegisAlertRed else if (incidentState.anomalyScore > 20) AegisGoldPrimary else AegisSecurityGreen
                    )
                    QuickStat(
                        label = "BIOMETRIC LOCKDOWN",
                        value = if (incidentState.biometricLockdownArmed) "ARMED" else "OFF",
                        color = if (incidentState.biometricLockdownArmed) AegisAlertRed else AegisTextSecondary
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 4-Phase Visual Pipeline Stepper
                WorkflowPipelineStepper(
                    currentPhase = incidentState.currentPhase,
                    progress = incidentState.progress,
                    isRunning = incidentState.isWorkflowRunning
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Scrollable Body Content
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Scenario Selector & Launcher
                    item {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = AegisSurfaceVariantDark),
                            border = androidx.compose.foundation.BorderStroke(1.dp, AegisBorderDark),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "SIMULATE REAL-TIME THREAT INJECTION",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace
                                        ),
                                        color = AegisGoldPrimary
                                    )
                                    Text(
                                        text = "Select Attack Vector",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AegisTextSecondary
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                // Scenarios Horizontal Selector
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    AegisIncidentResponseManager.PRESET_SCENARIOS.forEachIndexed { index, scenario ->
                                        val isSelected = selectedScenarioIndex == index
                                        Surface(
                                            color = if (isSelected) AegisAlertRed.copy(alpha = 0.2f) else AegisBorderDark,
                                            shape = RoundedCornerShape(8.dp),
                                            border = androidx.compose.foundation.BorderStroke(
                                                1.dp,
                                                if (isSelected) AegisAlertRed else Color.Transparent
                                            ),
                                            modifier = Modifier
                                                .clickable { selectedScenarioIndex = index }
                                                .testTag("scenario_btn_$index")
                                        ) {
                                            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                                Text(
                                                    text = scenario.id,
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 10.sp,
                                                        fontFamily = FontFamily.Monospace
                                                    ),
                                                    color = if (isSelected) AegisAlertRed else AegisGoldPrimary
                                                )
                                                Text(
                                                    text = scenario.title.take(24) + "...",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                    color = if (isSelected) AegisTextPrimary else AegisTextSecondary
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // Active Scenario Details Card
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color.Black.copy(alpha = 0.4f),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, AegisBorderDark),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = currentScenario.title,
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                                color = AegisTextPrimary
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(4.dp),
                                                color = AegisAlertRed.copy(alpha = 0.2f),
                                                border = androidx.compose.foundation.BorderStroke(1.dp, AegisAlertRed)
                                            ) {
                                                Text(
                                                    text = currentScenario.severity.label,
                                                    fontSize = 8.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = AegisAlertRed,
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = currentScenario.description,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = AegisTextSecondary
                                        )

                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "INTERCEPTED MALICIOUS PAYLOAD:",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 9.sp,
                                                fontFamily = FontFamily.Monospace
                                            ),
                                            color = AegisAlertRed
                                        )
                                        Text(
                                            text = currentScenario.rawPayload,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 9.sp,
                                                fontFamily = FontFamily.Monospace
                                            ),
                                            color = Color.White.copy(alpha = 0.8f),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(AegisSurfaceDark)
                                                .padding(6.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // Trigger Button
                                Button(
                                    onClick = { onRunScenario(currentScenario) },
                                    enabled = !incidentState.isWorkflowRunning,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AegisAlertRed,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("trigger_scenario_button")
                                ) {
                                    Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (incidentState.isWorkflowRunning) "AI AUTONOMOUS INCIDENT RESPONSE IN PROGRESS..." else "LAUNCH THREAT SIMULATION (${currentScenario.id})",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }

                    // Real-Time Log Feed
                    item {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = AegisSurfaceVariantDark),
                            border = androidx.compose.foundation.BorderStroke(1.dp, AegisBorderDark),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        PulsingDot(color = if (incidentState.isWorkflowRunning) AegisAlertRed else AegisSecurityGreen)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "AUTONOMOUS SENTINEL TELEMETRY FEED",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = FontFamily.Monospace
                                            ),
                                            color = AegisGoldPrimary
                                        )
                                    }

                                    TextButton(
                                        onClick = onClearLogs,
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text("Clear", color = AegisTextSecondary, fontSize = 10.sp)
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                LazyColumn(
                                    state = logListState,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black.copy(alpha = 0.6f))
                                        .padding(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    items(incidentState.timelineLogs) { event ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Text(
                                                text = event.formattedTime,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = FontFamily.Monospace,
                                                    fontSize = 8.sp
                                                ),
                                                color = AegisTextSecondary,
                                                modifier = Modifier.width(65.dp)
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(2.dp),
                                                color = if (event.isCritical) AegisAlertRed.copy(alpha = 0.2f) else AegisCyanAccent.copy(alpha = 0.15f),
                                                modifier = Modifier.padding(end = 6.dp)
                                            ) {
                                                Text(
                                                    text = event.phase.name,
                                                    fontSize = 7.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (event.isCritical) AegisAlertRed else AegisCyanAccent,
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                )
                                            }
                                            Text(
                                                text = "[${event.source}] ${event.message}",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = FontFamily.Monospace,
                                                    fontSize = 9.sp
                                                ),
                                                color = if (event.isCritical) AegisAlertRed else AegisTextPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Forensic Post-Mortem Card (if generated)
                    incidentState.postMortemReport?.let { report ->
                        item {
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = AegisSurfaceVariantDark),
                                border = androidx.compose.foundation.BorderStroke(1.5.dp, AegisSecurityGreen),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("post_mortem_card")
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = AegisSecurityGreen)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Column {
                                                Text(
                                                    text = "INCIDENT POST-MORTEM DOSSIER",
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = AegisSecurityGreen
                                                )
                                                Text(
                                                    text = "ID: ${report.incidentId} • ${report.formattedTimestamp}",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                                                    color = AegisTextSecondary
                                                )
                                            }
                                        }

                                        Button(
                                            onClick = {
                                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                val text = "AEGIS INCIDENT REPORT ${report.incidentId}\nScenario: ${report.scenarioTitle}\nStatus: ${report.status}\nMitigation Latency: ${report.containmentLatencyMs}ms\nDigest: ${report.cryptographicVerificationDigest}"
                                                clipboard.setPrimaryClip(ClipData.newPlainText("Incident Report", text))
                                                Toast.makeText(context, "Post-mortem copied!", Toast.LENGTH_SHORT).show()
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = AegisSecurityGreen, contentColor = Color.Black),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(12.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Copy Dossier", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Detection Latency: ${report.detectionLatencyMs}ms",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = AegisCyanAccent
                                        )
                                        Text(
                                            text = "Containment Latency: ${report.containmentLatencyMs}ms",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = AegisSecurityGreen
                                        )
                                        Text(
                                            text = "MITRE: ${report.mitreAttackTaxonomy.take(12)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = AegisGoldPrimary
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Automated Actions Executed:",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = AegisTextPrimary
                                    )
                                    report.automatedActionsTaken.forEach { action ->
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text("•", color = AegisSecurityGreen, modifier = Modifier.padding(end = 4.dp))
                                            Text(action, style = MaterialTheme.typography.labelSmall, color = AegisTextSecondary)
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Cryptographic Digest: ${report.cryptographicVerificationDigest}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, fontSize = 8.sp),
                                        color = AegisTextSecondary
                                    )
                                }
                            }
                        }
                    }

                    // Executive Countermeasure Controls
                    item {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = AegisSurfaceVariantDark),
                            border = androidx.compose.foundation.BorderStroke(1.dp, AegisBorderDark),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "MANUAL EXECUTIVE COUNTERMEASURE CONTROLS",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    ),
                                    color = AegisGoldPrimary
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = onAuthorizeCountermeasure,
                                        shape = RoundedCornerShape(8.dp),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, AegisCyanAccent),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("authorize_countermeasure_btn")
                                    ) {
                                        Icon(Icons.Default.Bolt, contentDescription = null, tint = AegisCyanAccent, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Authorize Defense", color = AegisCyanAccent, fontSize = 10.sp)
                                    }

                                    OutlinedButton(
                                        onClick = onToggleBiometricLockdown,
                                        shape = RoundedCornerShape(8.dp),
                                        border = androidx.compose.foundation.BorderStroke(
                                            1.dp,
                                            if (incidentState.biometricLockdownArmed) AegisSecurityGreen else AegisAlertRed
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("toggle_lockdown_btn")
                                    ) {
                                        Icon(Icons.Default.Fingerprint, contentDescription = null, tint = if (incidentState.biometricLockdownArmed) AegisSecurityGreen else AegisAlertRed, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (incidentState.biometricLockdownArmed) "Lift Lockdown" else "Biometric Lockdown",
                                            color = if (incidentState.biometricLockdownArmed) AegisSecurityGreen else AegisAlertRed,
                                            fontSize = 10.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkflowPipelineStepper(
    currentPhase: WorkflowPhase,
    progress: Float,
    isRunning: Boolean
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = AegisSurfaceVariantDark,
        border = androidx.compose.foundation.BorderStroke(1.dp, AegisBorderDark),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                WorkflowPhase.values().forEachIndexed { index, phase ->
                    val isPast = currentPhase.step > phase.step
                    val isCurrent = currentPhase.step == phase.step
                    val stepColor = if (isCurrent) {
                        if (isRunning) AegisAlertRed else AegisCyanAccent
                    } else if (isPast) {
                        AegisSecurityGreen
                    } else {
                        AegisTextSecondary.copy(alpha = 0.5f)
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(stepColor.copy(alpha = 0.2f))
                                .border(1.dp, stepColor, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isPast) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = stepColor, modifier = Modifier.size(12.dp))
                            } else {
                                Text(
                                    text = "${phase.step}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = stepColor
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = phase.title,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 9.sp
                            ),
                            color = stepColor
                        )
                    }

                    if (index < WorkflowPhase.values().size - 1) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = AegisBorderDark,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = if (isRunning) AegisAlertRed else AegisSecurityGreen,
                trackColor = AegisBorderDark
            )
        }
    }
}

@Composable
private fun QuickStat(label: String, value: String, color: Color) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontFamily = FontFamily.Monospace),
            color = AegisTextSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace),
            color = color
        )
    }
}

@Composable
private fun PulsingDot(color: Color, sizeDp: Int = 8) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(color.copy(alpha = alpha))
    )
}
