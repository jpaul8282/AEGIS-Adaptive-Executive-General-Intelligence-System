package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.*

/**
 * Tactical DEFCON & Threat Assessment Levels
 */
enum class TacticalThreatLevel(
    val code: String,
    val title: String,
    val color: Color,
    val defconNumber: Int,
    val description: String
) {
    DEFCON_5_NOMINAL(
        code = "DEFCON-5",
        title = "ALL SYSTEMS NOMINAL",
        color = AegisSecurityGreen,
        defconNumber = 5,
        description = "Perimeter secure. All local and cloud neural pathways operating within normal parameters."
    ),
    DEFCON_4_GUARDED(
        code = "DEFCON-4",
        title = "GUARDED READINESS",
        color = AegisCyanAccent,
        defconNumber = 4,
        description = "Enhanced network surveillance active. Cryptographic integrity verified."
    ),
    DEFCON_3_ELEVATED(
        code = "DEFCON-3",
        title = "ELEVATED VIGILANCE",
        color = AegisGoldPrimary,
        defconNumber = 3,
        description = "Unusual telemetry variance detected. Biometric Level-V confirmation recommended."
    ),
    DEFCON_2_HIGH(
        code = "DEFCON-2",
        title = "HIGH ALERT",
        color = Color(0xFFFF9100),
        defconNumber = 2,
        description = "Multiple perimeter probes neutralized. Shield reinforcement engaged."
    ),
    DEFCON_1_CRITICAL(
        code = "DEFCON-1",
        title = "CRITICAL BREACH ATTEMPT",
        color = AegisAlertRed,
        defconNumber = 1,
        description = "Active hostile intrusion probe intercepted by SSF Level-V defense barrier."
    )
}

/**
 * Radar Target Blip detected on the tactical sensor perimeter
 */
data class RadarBlipTarget(
    val id: String,
    val label: String,
    val angleDegrees: Float,       // 0 - 360 azimuth bearing
    val distanceFraction: Float,   // 0.15f to 0.92f radius fraction
    val threatLevel: TacticalThreatLevel,
    val pingTimestamp: Long,
    val classification: String,    // e.g. "TLS_HANDSHAKE", "SQL_INJECTION_DEFLECTED", "PII_STRIPPED", "KEYSTORE_PROBE"
    val isNeutralized: Boolean = true
)

/**
 * System Core Health Telemetry
 */
data class SystemCoreHealth(
    val coreIntegrityPercent: Float = 0.988f,   // 98.8%
    val cpuLoadPercent: Int = 22,
    val memoryUsedMb: Int = 138,
    val memoryTotalMb: Int = 512,
    val keystoreBusLatencyMs: Int = 3,
    val networkLatencyMs: Int = 42,
    val databaseSyncStatus: String = "SYNCHRONIZED_WAL",
    val uptimeSeconds: Long = 18420L,
    val hardwareKeyStoreActive: Boolean = true,
    val r8ObfuscationArmed: Boolean = true,
    val dexOptimizationArmed: Boolean = true,
    val dexMethodCount: Int = 21430,
    val dexReductionRatio: Float = 60.9f
)

/**
 * Dalvik Executable (DEX) & R8 Bytecode Optimization Report
 */
data class DexCodeOptimizationReport(
    val originalMethodCount: Int = 54820,
    val optimizedMethodCount: Int = 21430,
    val dexFileSizeBeforeKb: Int = 8420,
    val dexFileSizeAfterKb: Int = 3610,
    val classesMerged: Int = 418,
    val deadCodeBranchesPruned: Int = 1894,
    val inliningPasses: Int = 5,
    val dexLayoutStrategy: String = "Single-DEX Compact // Startup Method Prioritized",
    val aotProfileScore: Float = 0.994f,
    val verificationTimestamp: Long = System.currentTimeMillis(),
    val status: String = "DEXCODE_OPTIMIZED // R8 FULL MODE ARMED",
    val r8FullModeEnabled: Boolean = true,
    val multiDexCompacted: Boolean = true,
    val compilationFlags: List<String> = listOf(
        "--release",
        "--min-api 24",
        "--optimization-passes 5",
        "--full-mode",
        "--repackageclasses com.example.shield",
        "--flattenpackagehierarchy",
        "-assumenosideeffects Log.*"
    )
) {
    val methodReductionPercent: Float
        get() = ((originalMethodCount - optimizedMethodCount).toFloat() / originalMethodCount) * 100f

    val sizeReductionPercent: Float
        get() = ((dexFileSizeBeforeKb - dexFileSizeAfterKb).toFloat() / dexFileSizeBeforeKb) * 100f
}

/**
 * Neural Lattice Cluster Node for AI Availability Visualization
 */
data class NeuralLatticeNode(
    val id: String,
    val name: String,
    val role: String,
    val status: String,            // "ONLINE", "ACTIVE_INFERENCE", "STANDBY"
    val loadPercent: Int,
    val latencyMs: Int,
    val xNorm: Float,              // 0f - 1f relative coordinate
    val yNorm: Float,              // 0f - 1f relative coordinate
    val isPrimary: Boolean = false
)

/**
 * AI Availability & Cognitive Cluster Metrics
 */
data class AiAvailabilityMetrics(
    val modelName: String = "Gemini 2.5 Flash • Neural Hybrid",
    val status: String = "ONLINE • NOMINAL",
    val throughputTokensPerSec: Int = 88,
    val avgLatencyMs: Int = 114,
    val operationalScorePercent: Float = 0.994f,
    val activeContextTokens: Int = 2840,
    val maxContextTokens: Int = 1048576,
    val activeNodesOnline: Int = 6,
    val totalNodes: Int = 6,
    val latencyHistory: List<Float> = listOf(112f, 124f, 108f, 115f, 130f, 118f, 109f, 114f, 122f, 110f, 116f, 114f),
    val throughputHistory: List<Float> = listOf(78f, 82f, 85f, 80f, 92f, 88f, 84f, 91f, 86f, 89f, 87f, 88f)
)

/**
 * Complete Tactical Telemetry Snapshot
 */
data class TacticalTelemetrySnapshot(
    val timestamp: Long = System.currentTimeMillis(),
    val threatLevel: TacticalThreatLevel = TacticalThreatLevel.DEFCON_5_NOMINAL,
    val systemHealth: SystemCoreHealth = SystemCoreHealth(),
    val aiMetrics: AiAvailabilityMetrics = AiAvailabilityMetrics(),
    val radarBlips: List<RadarBlipTarget> = defaultRadarBlips(),
    val neuralNodes: List<NeuralLatticeNode> = defaultNeuralNodes(),
    val dexOptimizationReport: DexCodeOptimizationReport = DexCodeOptimizationReport(),
    val isScanningActive: Boolean = false,
    val lastSweepTimestamp: Long = System.currentTimeMillis()
)

fun defaultRadarBlips(): List<RadarBlipTarget> = listOf(
    RadarBlipTarget(
        id = "blip_01",
        label = "TLS-SEC-01",
        angleDegrees = 45f,
        distanceFraction = 0.35f,
        threatLevel = TacticalThreatLevel.DEFCON_5_NOMINAL,
        pingTimestamp = System.currentTimeMillis() - 12000,
        classification = "TLS 1.3 SECURE HANDSHAKE",
        isNeutralized = true
    ),
    RadarBlipTarget(
        id = "blip_02",
        label = "PII-FILTER-02",
        angleDegrees = 130f,
        distanceFraction = 0.62f,
        threatLevel = TacticalThreatLevel.DEFCON_3_ELEVATED,
        pingTimestamp = System.currentTimeMillis() - 45000,
        classification = "PII SANITIZATION INTERCEPT",
        isNeutralized = true
    ),
    RadarBlipTarget(
        id = "blip_03",
        label = "CRYPTO-BUS-03",
        angleDegrees = 220f,
        distanceFraction = 0.42f,
        threatLevel = TacticalThreatLevel.DEFCON_4_GUARDED,
        pingTimestamp = System.currentTimeMillis() - 28000,
        classification = "KEYSTORE AES-256 ROUNDTRIP VERIFIED",
        isNeutralized = true
    ),
    RadarBlipTarget(
        id = "blip_04",
        label = "SQL-GUARD-04",
        angleDegrees = 310f,
        distanceFraction = 0.78f,
        threatLevel = TacticalThreatLevel.DEFCON_2_HIGH,
        pingTimestamp = System.currentTimeMillis() - 72000,
        classification = "INJECTION PROBE DEFLECTED",
        isNeutralized = true
    ),
    RadarBlipTarget(
        id = "blip_05",
        label = "BIO-SENTINEL-05",
        angleDegrees = 285f,
        distanceFraction = 0.28f,
        threatLevel = TacticalThreatLevel.DEFCON_5_NOMINAL,
        pingTimestamp = System.currentTimeMillis() - 18000,
        classification = "BIOMETRIC SENSOR ARMED",
        isNeutralized = true
    )
)

fun defaultNeuralNodes(): List<NeuralLatticeNode> = listOf(
    NeuralLatticeNode(
        id = "node_core",
        name = "Gemini Core",
        role = "Primary Cognitive Engine",
        status = "ACTIVE_INFERENCE",
        loadPercent = 38,
        latencyMs = 114,
        xNorm = 0.50f,
        yNorm = 0.48f,
        isPrimary = true
    ),
    NeuralLatticeNode(
        id = "node_guardrail",
        name = "Security Sentinel",
        role = "PII & Injection Filter",
        status = "ONLINE",
        loadPercent = 14,
        latencyMs = 4,
        xNorm = 0.20f,
        yNorm = 0.25f
    ),
    NeuralLatticeNode(
        id = "node_math",
        name = "Logic Synthesizer",
        role = "Symbolic Reasoning",
        status = "ONLINE",
        loadPercent = 21,
        latencyMs = 18,
        xNorm = 0.80f,
        yNorm = 0.25f
    ),
    NeuralLatticeNode(
        id = "node_analytics",
        name = "Telemetry Grid",
        role = "Data & BigQuery Pipeline",
        status = "ONLINE",
        loadPercent = 29,
        latencyMs = 32,
        xNorm = 0.82f,
        yNorm = 0.72f
    ),
    NeuralLatticeNode(
        id = "node_tasks",
        name = "Executive Dispatcher",
        role = "Task & Directive Scheduler",
        status = "ONLINE",
        loadPercent = 18,
        latencyMs = 8,
        xNorm = 0.18f,
        yNorm = 0.72f
    ),
    NeuralLatticeNode(
        id = "node_crypto",
        name = "Hardware Sentinel",
        role = "KeyStore & Biometric Lock",
        status = "ONLINE",
        loadPercent = 12,
        latencyMs = 3,
        xNorm = 0.50f,
        yNorm = 0.86f
    )
)
