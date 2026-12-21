package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AuditLogEntity
import com.example.data.IncidentResponseState
import com.example.data.WorkflowPhase
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class SecurityWorkflowStage(val heading: String, val caption: String, val accent: Color) {
    DETECT("01 · DETECT", "Flagged security audit events", Color(0xFF43A5F5)),
    ANALYZE("02 · ANALYZE", "Security records with confidence data", Color(0xFF9292F5)),
    INVESTIGATE("03 · INVESTIGATE", "Investigation timeline entries", Color(0xFFB18BE8)),
    RESPOND("04 · RESPOND", "Response timeline entries", Color(0xFFFFAD70)),
    PROTECT("05 · PROTECT", "Control state and protection evidence", Color(0xFF43C7A5))
}

/**
 * Five-stage security workflow. All displayed counts are derived from supplied
 * local records; missing telemetry is shown as unavailable rather than zero.
 */
@Composable
fun SecurityWorkflowDashboard(
    auditLogs: List<AuditLogEntity>,
    incidentState: IncidentResponseState,
    onOpenIncidentWorkflow: () -> Unit
) {
    var selectedStage by remember { mutableStateOf<SecurityWorkflowStage?>(null) }

    val flaggedEvents = auditLogs.filter { it.securityStatus != "PASSED" }
    val investigationEvents = incidentState.timelineLogs.filter { it.phase == WorkflowPhase.INVESTIGATE }
    val responseEvents = incidentState.timelineLogs.filter { it.phase == WorkflowPhase.RESPOND }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "AEGIS SECURITY WORKFLOW",
                    color = Color(0xFFE7F4FF),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.1.sp
                )
                Text(
                    "Select any stage to inspect its source records",
                    color = Color(0xFF91A9BE),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Text("5 STAGES", color = Color(0xFF43C7D9), style = MaterialTheme.typography.labelSmall)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WorkflowMetricCard(
                stage = SecurityWorkflowStage.DETECT,
                value = flaggedEvents.size.toString(),
                modifier = Modifier.weight(1f),
                onClick = { selectedStage = SecurityWorkflowStage.DETECT }
            )
            WorkflowMetricCard(
                stage = SecurityWorkflowStage.ANALYZE,
                value = auditLogs.size.toString(),
                modifier = Modifier.weight(1f),
                onClick = { selectedStage = SecurityWorkflowStage.ANALYZE }
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WorkflowMetricCard(
                stage = SecurityWorkflowStage.INVESTIGATE,
                value = investigationEvents.size.toString(),
                modifier = Modifier.weight(1f),
                onClick = { selectedStage = SecurityWorkflowStage.INVESTIGATE }
            )
            WorkflowMetricCard(
                stage = SecurityWorkflowStage.RESPOND,
                value = responseEvents.size.toString(),
                modifier = Modifier.weight(1f),
                onClick = { selectedStage = SecurityWorkflowStage.RESPOND }
            )
        }
        WorkflowMetricCard(
            stage = SecurityWorkflowStage.PROTECT,
            value = "—",
            modifier = Modifier.fillMaxWidth(),
            onClick = { selectedStage = SecurityWorkflowStage.PROTECT }
        )
    }

    selectedStage?.let { stage ->
        AlertDialog(
            onDismissRequest = { selectedStage = null },
            title = {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(stage.heading, color = stage.accent, style = MaterialTheme.typography.titleMedium)
                    Text(stage.caption, color = Color(0xFF9FB2C4), style = MaterialTheme.typography.bodySmall)
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 440.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    when (stage) {
                        SecurityWorkflowStage.DETECT -> {
                            if (flaggedEvents.isEmpty()) EmptyWorkflowDetail("No flagged audit events are present in the available local records.")
                            flaggedEvents.forEach { log ->
                                WorkflowDetailItem(
                                    title = "${log.securityStatus} · ${log.domain}",
                                    subtitle = formatWorkflowTime(log.timestamp),
                                    body = listOf(log.sanitizedQuery, log.responseSummary).filter { it.isNotBlank() }.joinToString("\n")
                                )
                            }
                        }
                        SecurityWorkflowStage.ANALYZE -> {
                            if (auditLogs.isEmpty()) EmptyWorkflowDetail("No analysis records are available.")
                            auditLogs.forEach { log ->
                                WorkflowDetailItem(
                                    title = "${log.domain} · ${log.securityStatus}",
                                    subtitle = "Confidence: ${(log.confidenceScore * 100).toInt()}% · ${formatWorkflowTime(log.timestamp)}",
                                    body = log.responseSummary.ifBlank { log.sanitizedQuery }
                                )
                            }
                        }
                        SecurityWorkflowStage.INVESTIGATE -> {
                            if (investigationEvents.isEmpty()) EmptyWorkflowDetail("No investigation timeline entries are available.")
                            investigationEvents.forEach { event ->
                                WorkflowDetailItem(event.source, event.formattedTime, event.message)
                            }
                        }
                        SecurityWorkflowStage.RESPOND -> {
                            if (responseEvents.isEmpty()) EmptyWorkflowDetail("No response timeline entries are available.")
                            responseEvents.forEach { event ->
                                WorkflowDetailItem(event.source, event.formattedTime, event.message)
                            }
                            TextButton(onClick = onOpenIncidentWorkflow) {
                                Text("OPEN INCIDENT RESPONSE WORKFLOW")
                            }
                        }
                        SecurityWorkflowStage.PROTECT -> {
                            Text(
                                "Protection coverage is not yet instrumented as a persisted asset/control inventory. AEGIS does not calculate or display a coverage percentage.",
                                color = Color(0xFFB9C9D8),
                                style = MaterialTheme.typography.bodySmall
                            )
                            WorkflowDetailItem(
                                "Blast-radius quarantine",
                                if (incidentState.blastRadiusQuarantined) "ACTIVE" else "NOT ACTIVE",
                                "Current incident-response state; this is not a fleet-wide protection measurement."
                            )
                            WorkflowDetailItem(
                                "Biometric lockdown",
                                if (incidentState.biometricLockdownArmed) "ARMED" else "NOT ACTIVE",
                                "Current incident-response state."
                            )
                            WorkflowDetailItem(
                                "Key rotation",
                                if (incidentState.keysRotated) "COMPLETED IN CURRENT WORKFLOW" else "NOT RECORDED",
                                "Current incident-response state."
                            )
                            incidentState.postMortemReport?.let { report ->
                                WorkflowDetailItem("Latest post-mortem", report.status, report.formattedTimestamp)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedStage = null }) { Text("CLOSE") }
            },
            containerColor = Color(0xFF101D2B),
            titleContentColor = Color(0xFFE7F4FF),
            textContentColor = Color(0xFFB9C9D8)
        )
    }
}

@Composable
private fun WorkflowMetricCard(
    stage: SecurityWorkflowStage,
    value: String,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF142638))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(stage.heading, color = stage.accent, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            Text(value, color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(stage.caption, color = Color(0xFF9FB2C4), style = MaterialTheme.typography.bodySmall)
            Text("VIEW RECORDS  →", color = stage.accent, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun WorkflowDetailItem(title: String, subtitle: String, body: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(title, color = Color(0xFFE7F4FF), fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
        Text(subtitle, color = Color(0xFF79C7E8), style = MaterialTheme.typography.labelSmall)
        if (body.isNotBlank()) Text(body, color = Color(0xFFB9C9D8), style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun EmptyWorkflowDetail(message: String) {
    Text(message, color = Color(0xFFB9C9D8), style = MaterialTheme.typography.bodySmall)
}

private fun formatWorkflowTime(timestamp: Long): String =
    SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date(timestamp))
