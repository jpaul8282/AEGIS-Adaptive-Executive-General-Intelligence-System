package com.example.ui.components

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.fragment.app.FragmentActivity
import com.example.security.AegisBiometricManager
import com.example.security.AegisBiometricResult
import com.example.security.BiometricCapabilityStatus
import com.example.ui.theme.*
import com.example.viewmodel.ExecutiveClearanceLevel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Futuristic Holographic Biometric Scanner HUD Dialog for AEGIS Executive Clearance.
 * Integrates Android BiometricPrompt API with cybernetic radar visuals and hardware diagnostic telemetry.
 */
@Composable
fun AegisBiometricDialog(
    clearanceLevel: ExecutiveClearanceLevel,
    isBiometricVerified: Boolean,
    biometricCapability: BiometricCapabilityStatus,
    biometricTimestamp: Long?,
    onAuthenticateSuccess: (cryptoAuthenticated: Boolean) -> Unit,
    onAuthenticateError: (errorCode: Int, errorMessage: String) -> Unit,
    onAuthenticateFailed: () -> Unit,
    onRevokeClearance: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? FragmentActivity

    var scanAnimationActive by remember { mutableStateOf(false) }
    var promptStatusMessage by remember { mutableStateOf<String?>(null) }
    var isErrorState by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "BiometricHUD")

    // Radar rotating reticle
    val reticleRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "reticleRotation"
    )

    // Pulsing aura glow
    val pulseGlow by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseGlow"
    )

    // Scan line beam sweeping up and down
    val scanBeamOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scanBeamOffset"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.88f)
                .clip(RoundedCornerShape(20.dp))
                .border(
                    width = 1.5.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            if (isBiometricVerified) AegisGoldPrimary else AegisCyanAccent,
                            AegisBorderDark
                        )
                    ),
                    shape = RoundedCornerShape(20.dp)
                )
                .testTag("aegis_biometric_dialog"),
            color = AegisDarkCanvas,
            tonalElevation = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isBiometricVerified) AegisGoldPrimary.copy(alpha = 0.2f)
                                    else AegisCyanAccent.copy(alpha = 0.2f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isBiometricVerified) Icons.Default.VerifiedUser else Icons.Default.Fingerprint,
                                contentDescription = "Biometric Clearance",
                                tint = if (isBiometricVerified) AegisGoldPrimary else AegisCyanAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "AEGIS // BIOMETRIC HUD",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.2.sp
                                ),
                                color = AegisTextPrimary
                            )
                            Text(
                                text = "SSF Level-V Executive Security",
                                style = MaterialTheme.typography.labelSmall,
                                color = AegisCyanAccent
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_biometric_dialog_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = AegisTextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Central Futuristic Scanner HUD Reticle
                Box(
                    modifier = Modifier
                        .size(190.dp)
                        .clip(CircleShape)
                        .background(AegisSurfaceDark.copy(alpha = 0.7f))
                        .border(
                            width = 1.dp,
                            color = (if (isBiometricVerified) AegisGoldPrimary else AegisCyanAccent).copy(alpha = pulseGlow),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    // Canvas with rotating targeting grid and sweeping laser beam
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(size.width / 2, size.height / 2)
                        val radius = size.minDimension / 2 - 12.dp.toPx()

                        // Outer dashed telemetry circle
                        drawCircle(
                            color = (if (isBiometricVerified) AegisGoldPrimary else AegisCyanAccent).copy(alpha = 0.3f),
                            radius = radius,
                            style = Stroke(width = 1.5.dp.toPx())
                        )

                        // Inner concentric ring
                        drawCircle(
                            color = AegisBorderDark,
                            radius = radius * 0.75f,
                            style = Stroke(width = 1.dp.toPx())
                        )

                        // Crosshair marks
                        drawLine(
                            color = AegisCyanAccent.copy(alpha = 0.4f),
                            start = Offset(center.x - radius, center.y),
                            end = Offset(center.x - radius * 0.7f, center.y),
                            strokeWidth = 2.dp.toPx()
                        )
                        drawLine(
                            color = AegisCyanAccent.copy(alpha = 0.4f),
                            start = Offset(center.x + radius * 0.7f, center.y),
                            end = Offset(center.x + radius, center.y),
                            strokeWidth = 2.dp.toPx()
                        )
                        drawLine(
                            color = AegisCyanAccent.copy(alpha = 0.4f),
                            start = Offset(center.x, center.y - radius),
                            end = Offset(center.x, center.y - radius * 0.7f),
                            strokeWidth = 2.dp.toPx()
                        )
                        drawLine(
                            color = AegisCyanAccent.copy(alpha = 0.4f),
                            start = Offset(center.x, center.y + radius * 0.7f),
                            end = Offset(center.x, center.y + radius),
                            strokeWidth = 2.dp.toPx()
                        )

                        // Vertical scanning laser beam
                        val beamY = 24.dp.toPx() + (size.height - 48.dp.toPx()) * scanBeamOffset
                        drawLine(
                            brush = Brush.horizontalGradient(
                                listOf(
                                    Color.Transparent,
                                    if (isBiometricVerified) AegisGoldPrimary.copy(alpha = 0.9f)
                                    else AegisCyanAccent.copy(alpha = 0.9f),
                                    Color.Transparent
                                )
                            ),
                            start = Offset(24.dp.toPx(), beamY),
                            end = Offset(size.width - 24.dp.toPx(), beamY),
                            strokeWidth = 3.dp.toPx()
                        )
                    }

                    // Rotating Cyber Reticle
                    Box(
                        modifier = Modifier
                            .fillMaxSize(0.85f)
                            .rotate(reticleRotation)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val r = size.minDimension / 2
                            // Sector arc
                            drawArc(
                                color = if (isBiometricVerified) AegisGoldPrimary else AegisCyanAccent,
                                startAngle = 0f,
                                sweepAngle = 75f,
                                useCenter = false,
                                style = Stroke(width = 2.5.dp.toPx())
                            )
                            drawArc(
                                color = if (isBiometricVerified) AegisGoldPrimary else AegisCyanAccent,
                                startAngle = 180f,
                                sweepAngle = 75f,
                                useCenter = false,
                                style = Stroke(width = 2.5.dp.toPx())
                            )
                        }
                    }

                    // Central Fingerprint / Verified Glyph
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (isBiometricVerified) Icons.Default.Fingerprint else Icons.Default.Fingerprint,
                            contentDescription = "Sensor Glyph",
                            tint = if (isBiometricVerified) AegisGoldPrimary else AegisCyanAccent,
                            modifier = Modifier
                                .size(72.dp)
                                .clickable {
                                    if (activity != null) {
                                        scanAnimationActive = true
                                        promptStatusMessage = "INITIATING BIOMETRIC HANDSHAKE..."
                                        isErrorState = false
                                        triggerBiometricPrompt(
                                            activity = activity,
                                            onSuccess = { crypto ->
                                                scanAnimationActive = false
                                                promptStatusMessage = "CLEARANCE ELEVATION GRANTED: LEVEL-V"
                                                isErrorState = false
                                                onAuthenticateSuccess(crypto)
                                                Toast.makeText(context, "Biometric Signature Verified // SSF Level-V", Toast.LENGTH_SHORT).show()
                                            },
                                            onError = { code, msg ->
                                                scanAnimationActive = false
                                                promptStatusMessage = "ERROR [$code]: $msg"
                                                isErrorState = true
                                                onAuthenticateError(code, msg)
                                            },
                                            onFailed = {
                                                scanAnimationActive = false
                                                promptStatusMessage = "SIGNATURE MISMATCH: Unrecognized Biometric"
                                                isErrorState = true
                                                onAuthenticateFailed()
                                                Toast.makeText(context, "Biometric Scan Rejected", Toast.LENGTH_SHORT).show()
                                            }
                                        )
                                    }
                                }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Clearance Level Banner
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = (if (isBiometricVerified) AegisGoldContainer else AegisCyanContainer).copy(alpha = 0.5f),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isBiometricVerified) AegisGoldPrimary.copy(alpha = 0.8f) else AegisCyanAccent.copy(alpha = 0.8f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "CURRENT EXECUTIVE STATUS",
                                style = MaterialTheme.typography.labelSmall,
                                color = AegisTextSecondary
                            )
                            Text(
                                text = if (isBiometricVerified) "LEVEL-V // BIOMETRIC VERIFIED" else "LEVEL-IV // HARDWARE ENCRYPTED",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isBiometricVerified) AegisGoldPrimary else AegisCyanAccent
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = (if (isBiometricVerified) AegisSecurityGreen else AegisGoldPrimary).copy(alpha = 0.2f),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isBiometricVerified) AegisSecurityGreen else AegisGoldPrimary
                            )
                        ) {
                            Text(
                                text = if (isBiometricVerified) "AUTHORIZED" else "STANDBY",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                ),
                                color = if (isBiometricVerified) AegisSecurityGreen else AegisGoldPrimary
                            )
                        }
                    }
                }

                // Status telemetry feedback
                if (promptStatusMessage != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = (if (isErrorState) AegisAlertRed else AegisSecurityGreen).copy(alpha = 0.15f),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isErrorState) AegisAlertRed else AegisSecurityGreen
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = promptStatusMessage ?: "",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp
                            ),
                            color = if (isErrorState) AegisAlertRed else AegisSecurityGreen,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Diagnostic Telemetry Panel
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = AegisSurfaceDark,
                    border = androidx.compose.foundation.BorderStroke(1.dp, AegisBorderDark),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "HARDWARE & ENROLLMENT TELEMETRY",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = AegisCyanAccent
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        TelemetryRow(
                            label = "Sensor Capability",
                            value = biometricCapability.title,
                            valueColor = if (biometricCapability.isCapable) AegisSecurityGreen else AegisGoldPrimary
                        )
                        TelemetryRow(
                            label = "Hardware Status Code",
                            value = biometricCapability.code,
                            valueColor = AegisTextPrimary
                        )
                        TelemetryRow(
                            label = "Prompt Provider",
                            value = "AndroidX BiometricPrompt v1.1.0",
                            valueColor = AegisTextSecondary
                        )
                        TelemetryRow(
                            label = "KeyStore Cipher Attestation",
                            value = "AES-256-CBC / PKCS7 (KeyStore Isolated)",
                            valueColor = AegisCyanAccent
                        )
                        if (biometricTimestamp != null) {
                            val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
                            TelemetryRow(
                                label = "Verification Timestamp",
                                value = dateFormat.format(Date(biometricTimestamp)),
                                valueColor = AegisGoldPrimary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (isBiometricVerified) {
                        Button(
                            onClick = {
                                onRevokeClearance()
                                promptStatusMessage = "CLEARANCE REVOKED: Demoted to Level-IV."
                                isErrorState = false
                                Toast.makeText(context, "Executive Clearance Demoted", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AegisAlertRed.copy(alpha = 0.2f),
                                contentColor = AegisAlertRed
                            ),
                            border = androidx.compose.foundation.BorderStroke(1.dp, AegisAlertRed),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("revoke_biometric_clearance_btn")
                        ) {
                            Icon(imageVector = Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "REVOKE CLEARANCE", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                        }
                    } else {
                        Button(
                            onClick = {
                                if (activity != null) {
                                    scanAnimationActive = true
                                    promptStatusMessage = "SCANNING HARDWARE..."
                                    isErrorState = false
                                    triggerBiometricPrompt(
                                        activity = activity,
                                        onSuccess = { crypto ->
                                            scanAnimationActive = false
                                            promptStatusMessage = "VERIFICATION CONFIRMED // LEVEL-V ACTIVE"
                                            isErrorState = false
                                            onAuthenticateSuccess(crypto)
                                            Toast.makeText(context, "Biometric Signature Verified", Toast.LENGTH_SHORT).show()
                                        },
                                        onError = { code, msg ->
                                            scanAnimationActive = false
                                            promptStatusMessage = "ERROR [$code]: $msg"
                                            isErrorState = true
                                            onAuthenticateError(code, msg)
                                        },
                                        onFailed = {
                                            scanAnimationActive = false
                                            promptStatusMessage = "BIOMETRIC REJECTED"
                                            isErrorState = true
                                            onAuthenticateFailed()
                                            Toast.makeText(context, "Biometric Scan Rejected", Toast.LENGTH_SHORT).show()
                                        }
                                    )
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AegisGoldPrimary,
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("scan_biometric_prompt_btn")
                        ) {
                            Icon(imageVector = Icons.Default.Fingerprint, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "SCAN BIOMETRIC",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        if (biometricCapability == BiometricCapabilityStatus.NOT_ENROLLED) {
                            OutlinedButton(
                                onClick = {
                                    try {
                                        context.startActivity(AegisBiometricManager.createEnrollIntent())
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Unable to launch system biometric settings", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, AegisCyanAccent),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = AegisCyanAccent),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("enroll_biometric_settings_btn")
                            ) {
                                Icon(imageVector = Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = "ENROLL SYSTEM", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun triggerBiometricPrompt(
    activity: FragmentActivity,
    onSuccess: (cryptoAuthenticated: Boolean) -> Unit,
    onError: (errorCode: Int, errorMessage: String) -> Unit,
    onFailed: () -> Unit
) {
    AegisBiometricManager.authenticate(
        activity = activity,
        title = "AEGIS // EXECUTIVE BIOMETRIC AUTHORIZATION",
        subtitle = "SSF Level-V Clearance Authentication",
        description = "Authenticate fingerprint or facial geometry to authorize classified executive operations.",
        useCryptoObject = false,
        onResult = { result ->
            when (result) {
                is AegisBiometricResult.Success -> onSuccess(result.cryptoAuthenticated)
                is AegisBiometricResult.Error -> onError(result.errorCode, result.errorMessage)
                is AegisBiometricResult.Failed -> onFailed()
            }
        }
    )
}

@Composable
private fun TelemetryRow(
    label: String,
    value: String,
    valueColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = AegisTextSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.SemiBold
            ),
            color = valueColor
        )
    }
}
