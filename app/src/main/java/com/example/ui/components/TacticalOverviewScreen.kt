package com.example.ui.components

import android.text.format.DateUtils
import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.theme.*
import com.example.viewmodel.ExecutiveClearanceLevel
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.*

enum class TacticalNavTab(val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    ALL("INTEGRATED HUD", Icons.Default.Dashboard),
    HEALTH("SYSTEM HEALTH", Icons.Default.HealthAndSafety),
    SECURITY("SECURITY RADAR", Icons.Default.Radar),
    AI_LATTICE("AI COGNITIVE GRID", Icons.Default.Hub),
    DEX_OPTIMIZER("DEX OPTIMIZER", Icons.Default.Bolt)
}

/**
 * High-contrast, futuristic Tactical Overview Composable for AEGIS.
 * Visualizes System Health, Security Status, and AI Cognitive Availability
 * using animated custom Canvas gauges, real-time radar sweep, neural lattice topology,
 * and throughput sparkline waveforms.
 */
@Composable
fun TacticalOverviewScreen(
    telemetry: TacticalTelemetrySnapshot,
    clearanceLevel: ExecutiveClearanceLevel,
    isBiometricVerified: Boolean,
    onExecuteRadarSweep: () -> Unit,
    onCalibrateNeuralLattice: () -> Unit,
    onElevateBiometric: () -> Unit,
    onRunKeystoreTest: () -> Unit,
    onNeutralizeThreat: (String) -> Unit,
    onClose: () -> Unit,
    onOpenIncidentWorkflow: () -> Unit = {},
    onGenerateDexOptimization: () -> Unit = {},
    isOptimizingDex: Boolean = false,
    auditLogs: List<AuditLogEntity> = emptyList(),
    incidentState: IncidentResponseState = IncidentResponseState(),
    modifier: Modifier = Modifier
) {
    BackHandler {
        onClose()
    }

    var selectedTab by remember { mutableStateOf(TacticalNavTab.ALL) }
    var selectedBlip by remember { mutableStateOf<RadarBlipTarget?>(null) }
    val scrollState = rememberScrollState()

    val infiniteTransition = rememberInfiniteTransition(label = "TacticalHUDAnimations")

    // Radar 360 degree sweep angle
    val radarSweepAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radarSweepAngle"
    )

    // Pulse glow for active elements
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowPulse"
    )

    // Neural photon traveling packet progress
    val packetProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "packetProgress"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AegisDarkCanvas)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .testTag("tactical_overview_screen")
    ) {
        AegisBackgroundCanvas()

        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
            // 1. Futuristic Tactical Header HUD Bar
            TacticalHeaderBar(
                threatLevel = telemetry.threatLevel,
                clearanceLevel = clearanceLevel,
                isBiometricVerified = isBiometricVerified,
                onClose = onClose,
                onExecuteSweep = onExecuteRadarSweep,
                onOpenIncidentWorkflow = onOpenIncidentWorkflow,
                isScanning = telemetry.isScanningActive
            )

            // 2. High-Contrast Tactical Tab Navigation
            TacticalTabSelector(
                selectedTab = selectedTab,
                onSelectTab = { selectedTab = it }
            )

            // 3. Main Tactical Intel Display Area
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (selectedTab) {
                    TacticalNavTab.ALL -> {
                        SecurityWorkflowDashboard(
                            auditLogs = auditLogs,
                            incidentState = incidentState,
                            onOpenIncidentWorkflow = onOpenIncidentWorkflow
                        )

                        // Section: DEFCON Status Banner
                        DefconAlertBanner(
                            threatLevel = telemetry.threatLevel,
                            lastSweepTimestamp = telemetry.lastSweepTimestamp
                        )

                        // Section 1: System Health Circular Gauge & Matrix
                        SystemHealthSection(
                            health = telemetry.systemHealth,
                            glowPulse = glowPulse,
                            onRunKeystoreTest = onRunKeystoreTest
                        )

                        // Section 2: Security Status & Animated Radar Scanner
                        SecurityRadarSection(
                            radarBlips = telemetry.radarBlips,
                            sweepAngle = radarSweepAngle,
                            glowPulse = glowPulse,
                            selectedBlip = selectedBlip,
                            onSelectBlip = { selectedBlip = it },
                            onNeutralizeThreat = onNeutralizeThreat,
                            onExecuteSweep = onExecuteRadarSweep,
                            isScanning = telemetry.isScanningActive,
                            clearanceLevel = clearanceLevel,
                            isBiometricVerified = isBiometricVerified,
                            onElevateBiometric = onElevateBiometric
                        )

                        // Section 3: AI Cognitive Grid & Neural Lattice
                        AiAvailabilitySection(
                            aiMetrics = telemetry.aiMetrics,
                            neuralNodes = telemetry.neuralNodes,
                            packetProgress = packetProgress,
                            glowPulse = glowPulse,
                            onCalibrate = onCalibrateNeuralLattice
                        )

                        // Section 4: DEX Bytecode Optimization HUD Card
                        TacticalDexOptimizationCard(
                            report = telemetry.dexOptimizationReport,
                            isOptimizing = isOptimizingDex,
                            onGenerate = onGenerateDexOptimization
                        )
                    }

                    TacticalNavTab.HEALTH -> {
                        SystemHealthSection(
                            health = telemetry.systemHealth,
                            glowPulse = glowPulse,
                            onRunKeystoreTest = onRunKeystoreTest,
                            expandedMode = true
                        )
                    }

                    TacticalNavTab.SECURITY -> {
                        SecurityRadarSection(
                            radarBlips = telemetry.radarBlips,
                            sweepAngle = radarSweepAngle,
                            glowPulse = glowPulse,
                            selectedBlip = selectedBlip,
                            onSelectBlip = { selectedBlip = it },
                            onNeutralizeThreat = onNeutralizeThreat,
                            onExecuteSweep = onExecuteRadarSweep,
                            isScanning = telemetry.isScanningActive,
                            clearanceLevel = clearanceLevel,
                            isBiometricVerified = isBiometricVerified,
                            onElevateBiometric = onElevateBiometric,
                            expandedMode = true
                        )
                    }

                    TacticalNavTab.AI_LATTICE -> {
                        AiAvailabilitySection(
                            aiMetrics = telemetry.aiMetrics,
                            neuralNodes = telemetry.neuralNodes,
                            packetProgress = packetProgress,
                            glowPulse = glowPulse,
                            onCalibrate = onCalibrateNeuralLattice,
                            expandedMode = true
                        )
                    }

                    TacticalNavTab.DEX_OPTIMIZER -> {
                        TacticalDexOptimizationCard(
                            report = telemetry.dexOptimizationReport,
                            isOptimizing = isOptimizingDex,
                            onGenerate = onGenerateDexOptimization,
                            expandedMode = true
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

// =========================================================================
// 1. TACTICAL HEADER & CONTROLS
// =========================================================================

@Composable
fun TacticalHeaderBar(
    threatLevel: TacticalThreatLevel,
    clearanceLevel: ExecutiveClearanceLevel,
    isBiometricVerified: Boolean,
    onClose: () -> Unit,
    onExecuteSweep: () -> Unit,
    onOpenIncidentWorkflow: () -> Unit = {},
    isScanning: Boolean
) {
    Surface(
        color = AegisSurfaceDark,
        tonalElevation = 8.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(AegisCyanContainer)
                            .border(1.dp, AegisCyanAccent, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Radar,
                            contentDescription = "Radar HUD",
                            tint = AegisCyanAccent,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "AEGIS TACTICAL HUD",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.8.sp,
                                    fontFamily = FontFamily.Monospace
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            PulsingStatusDot(color = threatLevel.color, sizeDp = 8)
                        }
                        Text(
                            text = "${threatLevel.code} // SSF LEVEL-V TELEMETRY MATRIX",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            ),
                            color = threatLevel.color
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // AEGIS AI Security Response Workflow button
                    IconButton(
                        onClick = onOpenIncidentWorkflow,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(AegisAlertRed.copy(alpha = 0.15f))
                            .border(1.dp, AegisAlertRed.copy(alpha = 0.7f), CircleShape)
                            .testTag("tactical_incident_workflow_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = "AI Incident Response Workflow",
                            tint = AegisAlertRed,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Quick radar sweep trigger
                    IconButton(
                        onClick = onExecuteSweep,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (isScanning) AegisCyanContainer else AegisSurfaceVariantDark)
                            .border(1.dp, AegisCyanAccent.copy(alpha = 0.6f), CircleShape)
                            .testTag("radar_sweep_button")
                    ) {
                        if (isScanning) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = AegisCyanAccent,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Sensors,
                                contentDescription = "Execute Radar Sweep",
                                tint = AegisCyanAccent
                            )
                        }
                    }

                    // Close / Return to Directives
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(AegisSurfaceVariantDark)
                            .border(1.dp, AegisBorderDark, CircleShape)
                            .testTag("close_tactical_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Tactical Overview",
                            tint = AegisTextPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TacticalTabSelector(
    selectedTab: TacticalNavTab,
    onSelectTab: (TacticalNavTab) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AegisSurfaceDark)
            .border(width = 1.dp, color = AegisBorderDark)
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TacticalNavTab.entries.forEach { tab ->
            val isSelected = tab == selectedTab
            Surface(
                color = if (isSelected) AegisCyanAccent.copy(alpha = 0.15f) else AegisSurfaceVariantDark,
                shape = RoundedCornerShape(8.dp),
                border = androidx.compose.foundation.BorderStroke(
                    width = 1.dp,
                    color = if (isSelected) AegisCyanAccent else AegisBorderDark
                ),
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onSelectTab(tab) }
                    .testTag("tactical_tab_${tab.name.lowercase()}")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        tint = if (isSelected) AegisCyanAccent else AegisTextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isSelected) FontWeight.Black else FontWeight.Medium,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp
                        ),
                        color = if (isSelected) AegisCyanAccent else AegisTextSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun DefconAlertBanner(
    threatLevel: TacticalThreatLevel,
    lastSweepTimestamp: Long
) {
    Surface(
        color = threatLevel.color.copy(alpha = 0.08f),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, threatLevel.color.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(threatLevel.color.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${threatLevel.defconNumber}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        ),
                        color = threatLevel.color
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "${threatLevel.code} // ${threatLevel.title}",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        ),
                        color = threatLevel.color
                    )
                    Text(
                        text = threatLevel.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = AegisTextPrimary
                    )
                }
            }
        }
    }
}

// =========================================================================
// 2. SYSTEM HEALTH VISUALIZER (Segmented Gauge & Telemetry Cards)
// =========================================================================

@Composable
fun SystemHealthSection(
    health: SystemCoreHealth,
    glowPulse: Float,
    onRunKeystoreTest: () -> Unit,
    expandedMode: Boolean = false
) {
    Surface(
        color = AegisSurfaceDark,
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, AegisBorderDark),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Section Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.HealthAndSafety,
                        contentDescription = "System Health",
                        tint = AegisSecurityGreen,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "SYSTEM HEALTH // CORE INTEGRITY",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.2.sp
                        ),
                        color = AegisTextPrimary
                    )
                }

                Surface(
                    color = AegisSecurityGreen.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(6.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, AegisSecurityGreen.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = "${(health.coreIntegrityPercent * 100).toInt()}% NOMINAL",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        ),
                        color = AegisSecurityGreen,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Multi-Ring Circular Segmented Health HUD Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                SystemHealthCircularGauge(
                    coreIntegrity = health.coreIntegrityPercent,
                    cpuLoadPercent = health.cpuLoadPercent,
                    memoryFraction = health.memoryUsedMb.toFloat() / health.memoryTotalMb.toFloat(),
                    glowPulse = glowPulse,
                    modifier = Modifier
                        .size(190.dp)
                        .testTag("system_health_gauge_canvas")
                )

                // Center Digital Readout
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = String.format(Locale.US, "%.1f%%", health.coreIntegrityPercent * 100f),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        ),
                        color = AegisSecurityGreen
                    )
                    Text(
                        text = "CORE ONLINE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            fontFamily = FontFamily.Monospace
                        ),
                        color = AegisCyanAccent
                    )
                    Text(
                        text = "BUS: ${health.keystoreBusLatencyMs}ms",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace
                        ),
                        color = AegisTextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Component Telemetry Matrix Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TelemetryMetricTile(
                    title = "CPU LOAD",
                    value = "${health.cpuLoadPercent}%",
                    subtext = "2.4 GHz Multi-Core",
                    accentColor = AegisCyanAccent,
                    modifier = Modifier.weight(1f)
                )
                TelemetryMetricTile(
                    title = "MEMORY ALLOC",
                    value = "${health.memoryUsedMb} MB",
                    subtext = "of ${health.memoryTotalMb} MB Allocated",
                    accentColor = AegisGoldPrimary,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TelemetryMetricTile(
                    title = "KEYSTORE BUS",
                    value = "${health.keystoreBusLatencyMs} ms",
                    subtext = "Hardware TEE AES-256",
                    accentColor = AegisSecurityGreen,
                    modifier = Modifier.weight(1f)
                )
                TelemetryMetricTile(
                    title = "NETWORK PING",
                    value = "${health.networkLatencyMs} ms",
                    subtext = "TLS 1.3 Strict Tunnel",
                    accentColor = AegisCyanAccent,
                    modifier = Modifier.weight(1f)
                )
            }

            if (expandedMode) {
                Spacer(modifier = Modifier.height(12.dp))

                // Extended Keystore & Database Details
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TelemetryMetricTile(
                        title = "ROOM DB CACHE",
                        value = "SYNCHRONIZED",
                        subtext = "WAL Mode • Zero Leak",
                        accentColor = AegisGoldPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    TelemetryMetricTile(
                        title = "R8 OBFUSCATION",
                        value = "ARMED",
                        subtext = "SSF Level-V ProGuard",
                        accentColor = AegisSecurityGreen,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onRunKeystoreTest,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AegisCyanContainer,
                        contentColor = AegisCyanAccent
                    ),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, AegisCyanAccent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("test_keystore_button")
                ) {
                    Icon(imageVector = Icons.Default.VpnKey, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "TEST KEYSTORE ENCRYPTION ROUNDTRIP",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun SystemHealthCircularGauge(
    coreIntegrity: Float,
    cpuLoadPercent: Int,
    memoryFraction: Float,
    glowPulse: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = min(size.width, size.height) / 2f

        // 1. Background Track Ring
        drawCircle(
            color = AegisBorderDark.copy(alpha = 0.35f),
            radius = radius - 8.dp.toPx(),
            center = center,
            style = Stroke(width = 8.dp.toPx())
        )

        // 2. Outer Ring: Core Integrity Arc (Emerald to Cyan Gradient)
        val integritySweep = 280f * coreIntegrity
        drawArc(
            brush = Brush.sweepGradient(
                listOf(AegisSecurityGreen, AegisCyanAccent, AegisSecurityGreen),
                center = center
            ),
            startAngle = 130f,
            sweepAngle = integritySweep,
            useCenter = false,
            topLeft = Offset(8.dp.toPx(), 8.dp.toPx()),
            size = Size(size.width - 16.dp.toPx(), size.height - 16.dp.toPx()),
            style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
        )

        // 3. Middle Ring: Memory Allocation Arc (Gold)
        val memorySweep = 240f * memoryFraction
        drawArc(
            color = AegisGoldPrimary.copy(alpha = 0.85f),
            startAngle = 150f,
            sweepAngle = memorySweep,
            useCenter = false,
            topLeft = Offset(24.dp.toPx(), 24.dp.toPx()),
            size = Size(size.width - 48.dp.toPx(), size.height - 48.dp.toPx()),
            style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
        )

        // 4. Inner Ring: CPU Load Arc (Cyan)
        val cpuSweep = 200f * (cpuLoadPercent / 100f)
        drawArc(
            color = AegisCyanAccent.copy(alpha = glowPulse),
            startAngle = 170f,
            sweepAngle = cpuSweep,
            useCenter = false,
            topLeft = Offset(36.dp.toPx(), 36.dp.toPx()),
            size = Size(size.width - 72.dp.toPx(), size.height - 72.dp.toPx()),
            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
        )

        // 5. Radar tick marks around perimeter
        val tickCount = 24
        val innerTickRadius = radius - 4.dp.toPx()
        val outerTickRadius = radius
        for (i in 0 until tickCount) {
            val angleRad = (i * (360f / tickCount) * (PI / 180f)).toFloat()
            val start = Offset(
                center.x + innerTickRadius * cos(angleRad),
                center.y + innerTickRadius * sin(angleRad)
            )
            val end = Offset(
                center.x + outerTickRadius * cos(angleRad),
                center.y + outerTickRadius * sin(angleRad)
            )
            drawLine(
                color = AegisCyanAccent.copy(alpha = if (i % 6 == 0) 0.8f else 0.25f),
                start = start,
                end = end,
                strokeWidth = if (i % 6 == 0) 2.dp.toPx() else 1.dp.toPx()
            )
        }
    }
}

@Composable
fun TelemetryMetricTile(
    title: String,
    value: String,
    subtext: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = AegisSurfaceVariantDark,
        shape = RoundedCornerShape(10.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, AegisBorderDark),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.sp
                ),
                color = AegisTextSecondary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace
                ),
                color = accentColor
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtext,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = AegisTextMuted
            )
        }
    }
}

// =========================================================================
// 3. SECURITY RADAR & DEFENSE GRID VISUALIZER
// =========================================================================

@Composable
fun SecurityRadarSection(
    radarBlips: List<RadarBlipTarget>,
    sweepAngle: Float,
    glowPulse: Float,
    selectedBlip: RadarBlipTarget?,
    onSelectBlip: (RadarBlipTarget) -> Unit,
    onNeutralizeThreat: (String) -> Unit,
    onExecuteSweep: () -> Unit,
    isScanning: Boolean,
    clearanceLevel: ExecutiveClearanceLevel,
    isBiometricVerified: Boolean,
    onElevateBiometric: () -> Unit,
    expandedMode: Boolean = false
) {
    Surface(
        color = AegisSurfaceDark,
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, AegisBorderDark),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Radar,
                        contentDescription = "Radar Defense",
                        tint = AegisCyanAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "PERIMETER RADAR // DEFENSE GRID",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.2.sp
                        ),
                        color = AegisTextPrimary
                    )
                }

                Surface(
                    color = AegisCyanAccent.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(6.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, AegisCyanAccent.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = "${radarBlips.size} CONTACTS TRACKED",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        ),
                        color = AegisCyanAccent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Animated Tactical Radar Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp),
                contentAlignment = Alignment.Center
            ) {
                TacticalRadarCanvas(
                    radarBlips = radarBlips,
                    sweepAngle = sweepAngle,
                    glowPulse = glowPulse,
                    selectedBlipId = selectedBlip?.id,
                    onBlipClicked = onSelectBlip,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("tactical_radar_canvas")
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Biometric Shield Clearance Bar
            Surface(
                color = AegisSurfaceVariantDark,
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (isBiometricVerified) AegisGoldPrimary.copy(alpha = 0.6f) else AegisCyanAccent.copy(alpha = 0.4f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isBiometricVerified) AegisGoldPrimary.copy(alpha = 0.2f)
                                    else AegisCyanAccent.copy(alpha = 0.2f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Fingerprint,
                                contentDescription = "Biometric Shield",
                                tint = if (isBiometricVerified) AegisGoldPrimary else AegisCyanAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = clearanceLevel.title,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                ),
                                color = Color(clearanceLevel.colorHex)
                            )
                            Text(
                                text = if (isBiometricVerified) "Level-V Biometric Shield Verified" else "Level-IV Encrypted Mode",
                                style = MaterialTheme.typography.labelSmall,
                                color = AegisTextSecondary
                            )
                        }
                    }

                    Button(
                        onClick = onElevateBiometric,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isBiometricVerified) AegisGoldContainer else AegisCyanContainer,
                            contentColor = if (isBiometricVerified) AegisGoldPrimary else AegisCyanAccent
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("elevate_biometric_button")
                    ) {
                        Text(
                            text = if (isBiometricVerified) "RE-AUTHENTICATE" else "ELEVATE TO LVL-V",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        )
                    }
                }
            }

            // Selected Target Detail Card
            selectedBlip?.let { blip ->
                Spacer(modifier = Modifier.height(12.dp))
                RadarTargetDetailCard(
                    blip = blip,
                    onNeutralize = { onNeutralizeThreat(blip.id) },
                    onDismiss = { onSelectBlip(blip) }
                )
            }

            if (expandedMode) {
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "ACTIVE PERIMETER TARGETS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp
                    ),
                    color = AegisCyanAccent
                )
                Spacer(modifier = Modifier.height(8.dp))

                radarBlips.forEach { blip ->
                    Surface(
                        color = AegisSurfaceVariantDark,
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, AegisBorderDark),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable { onSelectBlip(blip) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(blip.threatLevel.color)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = blip.label,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace
                                        ),
                                        color = AegisTextPrimary
                                    )
                                    Text(
                                        text = "${blip.classification} • Azimuth ${blip.angleDegrees.toInt()}°",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = AegisTextSecondary
                                    )
                                }
                            }

                            Text(
                                text = blip.threatLevel.code,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                ),
                                color = blip.threatLevel.color
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TacticalRadarCanvas(
    radarBlips: List<RadarBlipTarget>,
    sweepAngle: Float,
    glowPulse: Float,
    selectedBlipId: String?,
    onBlipClicked: (RadarBlipTarget) -> Unit,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val maxRadius = min(size.width, size.height) / 2f - 12.dp.toPx()

        // 1. Radar Background Glow Circle
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(AegisCyanContainer.copy(alpha = 0.4f), Color.Transparent),
                center = center,
                radius = maxRadius
            )
        )

        // 2. Concentric Range Rings (25, 50, 75, 100 NM)
        val rangeFractions = listOf(0.25f, 0.50f, 0.75f, 1.0f)
        rangeFractions.forEach { fraction ->
            drawCircle(
                color = AegisCyanAccent.copy(alpha = if (fraction == 1.0f) 0.6f else 0.25f),
                radius = maxRadius * fraction,
                center = center,
                style = Stroke(
                    width = if (fraction == 1.0f) 2.dp.toPx() else 1.dp.toPx(),
                    pathEffect = if (fraction < 1.0f) PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f) else null
                )
            )
        }

        // 3. Crosshairs
        drawLine(
            color = AegisCyanAccent.copy(alpha = 0.3f),
            start = Offset(center.x - maxRadius, center.y),
            end = Offset(center.x + maxRadius, center.y),
            strokeWidth = 1.dp.toPx()
        )
        drawLine(
            color = AegisCyanAccent.copy(alpha = 0.3f),
            start = Offset(center.x, center.y - maxRadius),
            end = Offset(center.x, center.y + maxRadius),
            strokeWidth = 1.dp.toPx()
        )

        // 4. Rotating Radar Phosphor Sweep
        val sweepRad = (sweepAngle * (PI / 180f)).toFloat()
        val sweepEnd = Offset(
            center.x + maxRadius * cos(sweepRad),
            center.y + maxRadius * sin(sweepRad)
        )

        // Draw sweep line
        drawLine(
            color = AegisCyanAccent,
            start = center,
            end = sweepEnd,
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Draw faint sweep trailing arc
        drawArc(
            brush = Brush.sweepGradient(
                listOf(
                    Color.Transparent,
                    AegisCyanAccent.copy(alpha = 0.03f),
                    AegisCyanAccent.copy(alpha = 0.20f)
                ),
                center = center
            ),
            startAngle = sweepAngle - 55f,
            sweepAngle = 55f,
            useCenter = true,
            topLeft = Offset(center.x - maxRadius, center.y - maxRadius),
            size = Size(maxRadius * 2, maxRadius * 2)
        )

        // 5. Radar Targets (Blips)
        radarBlips.forEach { blip ->
            val angleRad = (blip.angleDegrees * (PI / 180f)).toFloat()
            val blipDistance = maxRadius * blip.distanceFraction
            val blipPos = Offset(
                center.x + blipDistance * cos(angleRad),
                center.y + blipDistance * sin(angleRad)
            )

            val isSelected = blip.id == selectedBlipId
            val blipColor = blip.threatLevel.color

            // Outer pulse ring
            drawCircle(
                color = blipColor.copy(alpha = glowPulse * 0.4f),
                radius = if (isSelected) 14.dp.toPx() else 8.dp.toPx(),
                center = blipPos
            )

            // Inner solid core
            drawCircle(
                color = blipColor,
                radius = if (isSelected) 6.dp.toPx() else 4.dp.toPx(),
                center = blipPos
            )

            // Connecting bearing line to center if selected
            if (isSelected) {
                drawLine(
                    color = blipColor.copy(alpha = 0.6f),
                    start = center,
                    end = blipPos,
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f), 0f)
                )
            }
        }
    }
}

@Composable
fun RadarTargetDetailCard(
    blip: RadarBlipTarget,
    onNeutralize: () -> Unit,
    onDismiss: () -> Unit
) {
    Surface(
        color = AegisSurfaceVariantDark,
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, blip.threatLevel.color),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(blip.threatLevel.color)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "TARGET: ${blip.label}",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        ),
                        color = blip.threatLevel.color
                    )
                }

                Surface(
                    color = blip.threatLevel.color.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = blip.threatLevel.code,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        ),
                        color = blip.threatLevel.color,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Classification: ${blip.classification}",
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                color = AegisTextPrimary
            )
            Text(
                text = "Bearing: ${blip.angleDegrees.toInt()}° | Range: ${(blip.distanceFraction * 100).toInt()} NM | Status: ${if (blip.isNeutralized) "SECURED" else "TRACKING"}",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = AegisTextSecondary
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDismiss) {
                    Text("DISMISS", color = AegisTextSecondary)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = onNeutralize,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = blip.threatLevel.color.copy(alpha = 0.2f),
                        contentColor = blip.threatLevel.color
                    ),
                    shape = RoundedCornerShape(6.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, blip.threatLevel.color)
                ) {
                    Text(
                        text = "TAG AS NEUTRALIZED",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    )
                }
            }
        }
    }
}

// =========================================================================
// 4. AI AVAILABILITY & NEURAL GRID VISUALIZER
// =========================================================================

@Composable
fun AiAvailabilitySection(
    aiMetrics: AiAvailabilityMetrics,
    neuralNodes: List<NeuralLatticeNode>,
    packetProgress: Float,
    glowPulse: Float,
    onCalibrate: () -> Unit,
    expandedMode: Boolean = false
) {
    Surface(
        color = AegisSurfaceDark,
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, AegisBorderDark),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Hub,
                        contentDescription = "Neural Lattice",
                        tint = AegisGoldPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "AI AVAILABILITY // NEURAL LATTICE",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.2.sp
                        ),
                        color = AegisTextPrimary
                    )
                }

                Surface(
                    color = AegisGoldPrimary.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(6.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, AegisGoldPrimary.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = "${aiMetrics.activeNodesOnline}/${aiMetrics.totalNodes} NODES ONLINE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        ),
                        color = AegisGoldPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Neural Topology Graph Canvas (Interconnected nodes + energy packets)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
                contentAlignment = Alignment.Center
            ) {
                NeuralLatticeCanvas(
                    nodes = neuralNodes,
                    packetProgress = packetProgress,
                    glowPulse = glowPulse,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("neural_lattice_canvas")
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // AI Performance Telemetry Metrics
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TelemetryMetricTile(
                    title = "COGNITIVE MODEL",
                    value = "Gemini 2.5",
                    subtext = "Flash • Parallel REST",
                    accentColor = AegisGoldPrimary,
                    modifier = Modifier.weight(1f)
                )
                TelemetryMetricTile(
                    title = "INFERENCE LATENCY",
                    value = "${aiMetrics.avgLatencyMs} ms",
                    subtext = "Optimal Response Band",
                    accentColor = AegisCyanAccent,
                    modifier = Modifier.weight(1f)
                )
                TelemetryMetricTile(
                    title = "THROUGHPUT",
                    value = "${aiMetrics.throughputTokensPerSec} tok/s",
                    subtext = "High Velocity Pipeline",
                    accentColor = AegisSecurityGreen,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Real-time Latency & Throughput Sparkline Waveform Canvas
            Text(
                text = "INFERENCE LATENCY & VELOCITY WAVEFORM",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.sp
                ),
                color = AegisCyanAccent
            )
            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(AegisSurfaceVariantDark)
                    .border(1.dp, AegisBorderDark, RoundedCornerShape(8.dp))
            ) {
                TelemetrySparklineWaveformCanvas(
                    latencyHistory = aiMetrics.latencyHistory,
                    throughputHistory = aiMetrics.throughputHistory,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("sparkline_waveform_canvas")
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = onCalibrate,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AegisGoldContainer,
                    contentColor = AegisGoldPrimary
                ),
                shape = RoundedCornerShape(8.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, AegisGoldPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("calibrate_neural_button")
            ) {
                Icon(imageVector = Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "CALIBRATE NEURAL CORES & PROBE CLUSTER",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                )
            }

            if (expandedMode) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "AEGIS DOMAIN AVAILABILITY MATRIX",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp
                    ),
                    color = AegisGoldPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))

                AegisDomain.entries.forEach { domain ->
                    Surface(
                        color = AegisSurfaceVariantDark,
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, AegisBorderDark),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                PulsingStatusDot(color = AegisSecurityGreen, sizeDp = 6)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = domain.displayName,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace
                                        ),
                                        color = AegisTextPrimary
                                    )
                                    Text(
                                        text = domain.description,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = AegisTextSecondary
                                    )
                                }
                            }

                            Text(
                                text = "100% READY",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                ),
                                color = AegisSecurityGreen
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NeuralLatticeCanvas(
    nodes: List<NeuralLatticeNode>,
    packetProgress: Float,
    glowPulse: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height

        val primaryNode = nodes.firstOrNull { it.isPrimary } ?: nodes.firstOrNull()

        // 1. Draw Synaptic Connection Lines between primary core and satellite sentinels
        if (primaryNode != null) {
            val primaryPos = Offset(primaryNode.xNorm * width, primaryNode.yNorm * height)

            nodes.forEach { node ->
                if (node.id != primaryNode.id) {
                    val nodePos = Offset(node.xNorm * width, node.yNorm * height)

                    // Synaptic line
                    drawLine(
                        color = AegisCyanAccent.copy(alpha = 0.35f),
                        start = primaryPos,
                        end = nodePos,
                        strokeWidth = 1.5.dp.toPx()
                    )

                    // Animated Traveling Energy Packet (Progress along line)
                    val packetPos = Offset(
                        primaryPos.x + (nodePos.x - primaryPos.x) * packetProgress,
                        primaryPos.y + (nodePos.y - primaryPos.y) * packetProgress
                    )
                    drawCircle(
                        color = AegisGoldPrimary,
                        radius = 3.5.dp.toPx(),
                        center = packetPos
                    )
                }
            }
        }

        // 2. Draw Secondary Cross-Connections between adjacent nodes
        for (i in nodes.indices) {
            val nextIdx = (i + 1) % nodes.size
            if (!nodes[i].isPrimary && !nodes[nextIdx].isPrimary) {
                val p1 = Offset(nodes[i].xNorm * width, nodes[i].yNorm * height)
                val p2 = Offset(nodes[nextIdx].xNorm * width, nodes[nextIdx].yNorm * height)
                drawLine(
                    color = AegisBorderDark.copy(alpha = 0.5f),
                    start = p1,
                    end = p2,
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f), 0f)
                )
            }
        }

        // 3. Draw Nodes (Circles + Halos)
        nodes.forEach { node ->
            val pos = Offset(node.xNorm * width, node.yNorm * height)
            val isPrimary = node.isPrimary
            val nodeColor = if (isPrimary) AegisGoldPrimary else AegisCyanAccent
            val radiusPx = if (isPrimary) 18.dp.toPx() else 11.dp.toPx()

            // Outer pulse halo
            drawCircle(
                color = nodeColor.copy(alpha = glowPulse * 0.3f),
                radius = radiusPx * 1.5f,
                center = pos
            )

            // Outer border
            drawCircle(
                color = nodeColor,
                radius = radiusPx,
                center = pos,
                style = Stroke(width = 2.dp.toPx())
            )

            // Inner solid fill
            drawCircle(
                color = AegisSurfaceDark,
                radius = radiusPx - 2.dp.toPx(),
                center = pos
            )

            // Core dot
            drawCircle(
                color = nodeColor,
                radius = if (isPrimary) 6.dp.toPx() else 3.5.dp.toPx(),
                center = pos
            )
        }
    }
}

@Composable
fun TelemetrySparklineWaveformCanvas(
    latencyHistory: List<Float>,
    throughputHistory: List<Float>,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height

        if (latencyHistory.size < 2) return@Canvas

        val minVal = 90f
        val maxVal = 140f
        val stepX = width / (latencyHistory.size - 1)

        val path = Path()
        val fillPath = Path()

        latencyHistory.forEachIndexed { i, value ->
            val normY = 1f - ((value - minVal) / (maxVal - minVal)).coerceIn(0f, 1f)
            val x = i * stepX
            val y = height * 0.15f + normY * (height * 0.7f)

            if (i == 0) {
                path.moveTo(x, y)
                fillPath.moveTo(x, height)
                fillPath.lineTo(x, y)
            } else {
                path.lineTo(x, y)
                fillPath.lineTo(x, y)
            }

            // Draw data points
            drawCircle(
                color = AegisCyanAccent,
                radius = 2.5.dp.toPx(),
                center = Offset(x, y)
            )
        }

        fillPath.lineTo(width, height)
        fillPath.close()

        // Gradient under waveform
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                listOf(AegisCyanAccent.copy(alpha = 0.25f), Color.Transparent)
            )
        )

        // Waveform stroke line
        drawPath(
            path = path,
            color = AegisCyanAccent,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

/**
 * Futuristic Tactical HUD Card for DEX Bytecode & R8 Compiler Optimization
 */
@Composable
fun TacticalDexOptimizationCard(
    report: DexCodeOptimizationReport,
    isOptimizing: Boolean,
    onGenerate: () -> Unit,
    expandedMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        color = AegisSurfaceDark,
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, AegisGoldPrimary.copy(alpha = 0.4f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("tactical_dex_optimization_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(AegisGoldPrimary.copy(alpha = 0.2f))
                            .border(1.dp, AegisGoldPrimary, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = "DEX Optimization",
                            tint = AegisGoldPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "DEX BYTECODE OPTIMIZER",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 1.2.sp
                            ),
                            color = AegisGoldPrimary
                        )
                        Text(
                            text = "D8 & R8 FULL-MODE COMPILER PIPELINE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.sp
                            ),
                            color = AegisCyanAccent
                        )
                    }
                }

                Surface(
                    color = AegisSecurityGreen.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(6.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, AegisSecurityGreen.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = if (isOptimizing) "COMPACTING..." else "GRADE-V ARMED",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        ),
                        color = if (isOptimizing) AegisGoldPrimary else AegisSecurityGreen,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TelemetryMetricTile(
                    title = "METHOD POOL",
                    value = "${report.optimizedMethodCount}",
                    subtext = "-${report.methodReductionPercent.toInt()}% Compacted (<64K)",
                    accentColor = AegisSecurityGreen,
                    modifier = Modifier.weight(1f)
                )
                TelemetryMetricTile(
                    title = "DEX PAYLOAD",
                    value = String.format(Locale.US, "%.2f MB", report.dexFileSizeAfterKb / 1024f),
                    subtext = "-${report.sizeReductionPercent.toInt()}% Footprint (classes.dex)",
                    accentColor = AegisGoldPrimary,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TelemetryMetricTile(
                    title = "CLASSES MERGED",
                    value = "${report.classesMerged}",
                    subtext = "Interface Flattening",
                    accentColor = AegisCyanAccent,
                    modifier = Modifier.weight(1f)
                )
                TelemetryMetricTile(
                    title = "DEAD CODE PRUNED",
                    value = "${report.deadCodeBranchesPruned}",
                    subtext = "Synthetic & Lambda Trees",
                    accentColor = AegisSecurityGreen,
                    modifier = Modifier.weight(1f)
                )
            }

            if (expandedMode) {
                Spacer(modifier = Modifier.height(8.dp))
                TelemetryMetricTile(
                    title = "AOT BASELINE PROFILE",
                    value = "${(report.aotProfileScore * 100).toInt()}% ALIGNMENT",
                    subtext = "Single-DEX Startup Section Prioritized",
                    accentColor = AegisCyanAccent,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = onGenerate,
                enabled = !isOptimizing,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AegisGoldPrimary,
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("tactical_generate_dex_optimization_button")
            ) {
                if (isOptimizing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = Color.Black,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "EXECUTING R8 5-PASS COMPACT...",
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp
                    )
                } else {
                    Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "GENERATE DEX CODE OPTIMIZATION",
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}
