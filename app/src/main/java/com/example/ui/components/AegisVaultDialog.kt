package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.ExecutiveClearanceRequirement
import com.example.data.SecureVaultEntry
import com.example.data.UserConfigurationTokens
import com.example.data.VaultCategory
import com.example.ui.theme.*

@Composable
fun AegisVaultDialog(
    activeCustomApiKey: String,
    clearancePassphrase: String,
    vaultEntries: List<SecureVaultEntry>,
    userConfigTokens: UserConfigurationTokens = UserConfigurationTokens(),
    onSaveApiKey: (String) -> Unit,
    onSaveClearance: (String) -> Unit,
    onSaveConfigTokens: (UserConfigurationTokens) -> Unit = {},
    onRotateTokens: () -> Unit = {},
    onSaveEntry: (String, String, VaultCategory, String, ExecutiveClearanceRequirement) -> Unit,
    onDeleteEntry: (String) -> Unit,
    onClearAll: () -> Unit,
    onRunIntegrityTest: () -> Boolean,
    onDismiss: () -> Unit,
    isBiometricVerified: Boolean = false,
    onTriggerBiometric: () -> Unit = {}
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Vault Entries, 1 = API & Keys, 2 = Keystore Diagnostics
    var showAddDialog by remember { mutableStateOf(false) }
    var integrityStatus by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = AegisSurfaceDark,
            border = androidx.compose.foundation.BorderStroke(1.dp, AegisBorderDark),
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .padding(4.dp)
                .testTag("aegis_vault_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Top Title & Close Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(AegisGoldPrimary, AegisSecurityGreen)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Encrypted Vault",
                                tint = Color.Black,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "AEGIS Secure Vault",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = AegisGoldPrimary
                            )
                            Text(
                                text = "EncryptedSharedPreferences • AES-256-GCM",
                                style = MaterialTheme.typography.labelSmall,
                                color = AegisSecurityGreen
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = (if (isBiometricVerified) AegisGoldPrimary else AegisCyanAccent).copy(alpha = 0.15f),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isBiometricVerified) AegisGoldPrimary else AegisCyanAccent
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { onTriggerBiometric() }
                                .padding(end = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Fingerprint,
                                    contentDescription = "Biometric Status",
                                    tint = if (isBiometricVerified) AegisGoldPrimary else AegisCyanAccent,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isBiometricVerified) "LVL-V AUTH" else "BIO SCAN",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = if (isBiometricVerified) AegisGoldPrimary else AegisCyanAccent
                                )
                            }
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("close_vault_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close Vault",
                                tint = AegisTextSecondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Navigation Tabs
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = AegisSurfaceVariantDark,
                    contentColor = AegisGoldPrimary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = {
                            Text(
                                "Secrets (${vaultEntries.size})",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                            )
                        },
                        icon = { Icon(Icons.Default.Key, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.testTag("tab_secrets")
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = {
                            Text(
                                "Tokens & API Keys",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                            )
                        },
                        icon = { Icon(Icons.Default.VpnKey, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.testTag("tab_credentials")
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = {
                            Text(
                                "Hardware Shield",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                            )
                        },
                        icon = { Icon(Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.testTag("tab_shield")
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Tab Content
                Box(modifier = Modifier.weight(1f)) {
                    when (selectedTab) {
                        0 -> VaultSecretsListTab(
                            entries = vaultEntries,
                            isBiometricVerified = isBiometricVerified,
                            onTriggerBiometric = onTriggerBiometric,
                            onAddNew = { showAddDialog = true },
                            onDeleteEntry = onDeleteEntry,
                            onCopyValue = { value, alias ->
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText(alias, value)
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(context, "$alias copied to clipboard", Toast.LENGTH_SHORT).show()
                            }
                        )
                        1 -> TokensAndApiCredentialsTab(
                            userConfigTokens = userConfigTokens,
                            clearancePassphrase = clearancePassphrase,
                            onSaveTokens = {
                                onSaveConfigTokens(it)
                                onSaveApiKey(it.primaryGeminiApiKey)
                                Toast.makeText(context, "Tokens & API Keys encrypted (AES-256)", Toast.LENGTH_SHORT).show()
                            },
                            onSaveClearance = {
                                onSaveClearance(it)
                                Toast.makeText(context, "Clearance passphrase encrypted & saved", Toast.LENGTH_SHORT).show()
                            },
                            onRotateTokens = {
                                onRotateTokens()
                                Toast.makeText(context, "Cryptographic nonces & tokens rotated", Toast.LENGTH_SHORT).show()
                            }
                        )
                        2 -> KeystoreDiagnosticsTab(
                            storedCount = vaultEntries.size,
                            integrityStatus = integrityStatus,
                            onRunTest = {
                                val success = onRunIntegrityTest()
                                integrityStatus = if (success) {
                                    "PASSED • Hardware KeyStore AES-256-GCM Roundtrip Verified"
                                } else {
                                    "FAILED • Cryptographic anomaly detected"
                                }
                            },
                            onClearAll = onClearAll
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddNewSecretDialog(
            onDismiss = { showAddDialog = false },
            onSave = { alias, secret, category, notes, requirement ->
                onSaveEntry(alias, secret, category, notes, requirement)
                showAddDialog = false
                val reqMsg = if (requirement.requiresBiometric) " (Level-V Biometric Gated)" else ""
                Toast.makeText(context, "Secret '$alias' encrypted into KeyStore$reqMsg", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
private fun VaultSecretsListTab(
    entries: List<SecureVaultEntry>,
    isBiometricVerified: Boolean,
    onTriggerBiometric: () -> Unit,
    onAddNew: () -> Unit,
    onDeleteEntry: (String) -> Unit,
    onCopyValue: (String, String) -> Unit
) {
    val context = LocalContext.current
    var selectedFilter by remember { mutableIntStateOf(0) } // 0 = All, 1 = Level-V Gated only

    val displayedEntries = remember(entries, selectedFilter) {
        if (selectedFilter == 1) {
            entries.filter { it.isBiometricGated }
        } else {
            entries
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Biometric Security HUD Banner
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = (if (isBiometricVerified) AegisGoldPrimary else AegisCyanAccent).copy(alpha = 0.12f),
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                if (isBiometricVerified) AegisGoldPrimary else AegisCyanAccent.copy(alpha = 0.6f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("vault_biometric_banner")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isBiometricVerified) Icons.Default.VerifiedUser else Icons.Default.Fingerprint,
                        contentDescription = null,
                        tint = if (isBiometricVerified) AegisGoldPrimary else AegisCyanAccent,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = if (isBiometricVerified) "LEVEL-V BIOMETRIC CLEARANCE ACTIVE" else "LEVEL-V BIOMETRIC PROTECTION ACTIVE",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (isBiometricVerified) AegisGoldPrimary else AegisCyanAccent
                        )
                        Text(
                            text = if (isBiometricVerified) "Classified directives & hardware tokens unsealed" else "Classified directives sealed • Tap scan to authenticate",
                            style = MaterialTheme.typography.labelSmall,
                            color = AegisTextSecondary
                        )
                    }
                }
                if (!isBiometricVerified) {
                    Button(
                        onClick = onTriggerBiometric,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AegisCyanAccent,
                            contentColor = Color.Black
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.testTag("banner_scan_biometric_button")
                    ) {
                        Icon(Icons.Default.Fingerprint, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("SCAN", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Title and Add Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Filter Pills
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (selectedFilter == 0) AegisGoldPrimary else AegisSurfaceVariantDark,
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (selectedFilter == 0) AegisGoldPrimary else AegisBorderDark),
                    modifier = Modifier.clickable { selectedFilter = 0 }
                ) {
                    Text(
                        text = "All (${entries.size})",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selectedFilter == 0) FontWeight.Bold else FontWeight.Normal
                        ),
                        color = if (selectedFilter == 0) Color.Black else AegisTextSecondary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                val gatedCount = entries.count { it.isBiometricGated }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (selectedFilter == 1) AegisGoldPrimary else AegisSurfaceVariantDark,
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (selectedFilter == 1) AegisGoldPrimary else AegisBorderDark),
                    modifier = Modifier.clickable { selectedFilter = 1 }
                ) {
                    Text(
                        text = "Level-V Gated ($gatedCount)",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selectedFilter == 1) FontWeight.Bold else FontWeight.Normal
                        ),
                        color = if (selectedFilter == 1) Color.Black else AegisGoldPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Button(
                onClick = onAddNew,
                colors = ButtonDefaults.buttonColors(containerColor = AegisGoldPrimary, contentColor = Color.Black),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.testTag("add_secret_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Secret", style = MaterialTheme.typography.labelMedium)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (displayedEntries.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.FolderOpen,
                        contentDescription = null,
                        tint = AegisTextSecondary,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (selectedFilter == 1) "No Level-V biometric gated secrets" else "Encrypted vault is empty",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AegisTextSecondary
                    )
                    Text(
                        text = "Store API tokens, secrets, or confidential directives securely",
                        style = MaterialTheme.typography.labelSmall,
                        color = AegisCyanAccent
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(displayedEntries, key = { it.id }) { entry ->
                    VaultEntryCard(
                        entry = entry,
                        isBiometricVerified = isBiometricVerified,
                        onTriggerBiometric = onTriggerBiometric,
                        onDelete = { onDeleteEntry(entry.id) },
                        onCopy = { onCopyValue(entry.secretValue, entry.alias) }
                    )
                }
            }
        }
    }
}

@Composable
private fun VaultEntryCard(
    entry: SecureVaultEntry,
    isBiometricVerified: Boolean,
    onTriggerBiometric: () -> Unit,
    onDelete: () -> Unit,
    onCopy: () -> Unit
) {
    val context = LocalContext.current
    var isRevealed by remember { mutableStateOf(false) }

    val isLockedByBiometrics = entry.isBiometricGated && !isBiometricVerified

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = AegisSurfaceVariantDark),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (entry.isBiometricGated && isBiometricVerified) AegisGoldPrimary.copy(alpha = 0.7f)
            else if (isLockedByBiometrics) AegisGoldPrimary.copy(alpha = 0.4f)
            else AegisBorderDark
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("vault_card_${entry.id}")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val badgeColor = when (entry.category) {
                        VaultCategory.API_KEY -> AegisGoldPrimary
                        VaultCategory.ACCESS_TOKEN -> AegisCyanAccent
                        VaultCategory.USER_PII -> AegisSecurityGreen
                        VaultCategory.CONFIDENTIAL_NOTE -> Color(0xFFCE93D8)
                    }
                    Surface(
                        color = badgeColor.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(4.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, badgeColor.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = entry.category.displayName,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = badgeColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    if (entry.isBiometricGated) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            color = AegisGoldPrimary.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(4.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, AegisGoldPrimary.copy(alpha = 0.6f))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Fingerprint,
                                    contentDescription = null,
                                    tint = AegisGoldPrimary,
                                    modifier = Modifier.size(10.dp)
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(
                                    text = "LVL-V GATED",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = AegisGoldPrimary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = entry.alias,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = AegisTextPrimary
                    )
                }

                Row {
                    IconButton(
                        onClick = {
                            if (isLockedByBiometrics) {
                                Toast.makeText(context, "Biometric authentication required to view Level-V secret", Toast.LENGTH_SHORT).show()
                                onTriggerBiometric()
                            } else {
                                isRevealed = !isRevealed
                            }
                        },
                        modifier = Modifier.size(32.dp).testTag("reveal_secret_${entry.id}")
                    ) {
                        Icon(
                            imageVector = if (isRevealed && !isLockedByBiometrics) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = "Toggle Reveal",
                            tint = if (isLockedByBiometrics) AegisGoldPrimary else AegisCyanAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            if (isLockedByBiometrics) {
                                Toast.makeText(context, "Biometric authentication required to copy Level-V secret", Toast.LENGTH_SHORT).show()
                                onTriggerBiometric()
                            } else {
                                onCopy()
                            }
                        },
                        modifier = Modifier.size(32.dp).testTag("copy_secret_${entry.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy Secret",
                            tint = if (isLockedByBiometrics) AegisTextSecondary else AegisGoldPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(32.dp).testTag("delete_secret_${entry.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete Secret",
                            tint = AegisAlertRed,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Secret Value Display Box
            Surface(
                color = Color.Black.copy(alpha = 0.5f),
                shape = RoundedCornerShape(6.dp),
                border = if (isLockedByBiometrics) androidx.compose.foundation.BorderStroke(1.dp, AegisGoldPrimary.copy(alpha = 0.3f)) else null,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isLockedByBiometrics) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = AegisGoldPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "[LOCKED • BIOMETRIC SCAN REQUIRED]",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = AegisGoldPrimary
                            )
                        }

                        Button(
                            onClick = onTriggerBiometric,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AegisGoldPrimary,
                                contentColor = Color.Black
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.testTag("unseal_button_${entry.id}")
                        ) {
                            Icon(Icons.Default.Fingerprint, contentDescription = null, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("UNSEAL", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isRevealed) entry.secretValue else "••••••••••••••••••••••••••••••••",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                            color = if (isRevealed) AegisTextPrimary else AegisTextSecondary
                        )
                        if (entry.isBiometricGated && isBiometricVerified) {
                            Text(
                                text = "⚡ UNSEALED",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = AegisSecurityGreen
                            )
                        }
                    }
                }
            }

            if (entry.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = entry.notes,
                    style = MaterialTheme.typography.labelSmall,
                    color = AegisTextSecondary
                )
            }
        }
    }
}

@Composable
private fun TokensAndApiCredentialsTab(
    userConfigTokens: UserConfigurationTokens,
    clearancePassphrase: String,
    onSaveTokens: (UserConfigurationTokens) -> Unit,
    onSaveClearance: (String) -> Unit,
    onRotateTokens: () -> Unit
) {
    var primaryKeyInput by remember(userConfigTokens.primaryGeminiApiKey) { mutableStateOf(userConfigTokens.primaryGeminiApiKey) }
    var secondaryKeyInput by remember(userConfigTokens.secondaryProviderApiKey) { mutableStateOf(userConfigTokens.secondaryProviderApiKey) }
    var authTokenInput by remember(userConfigTokens.userAuthBearerToken) { mutableStateOf(userConfigTokens.userAuthBearerToken) }
    var webhookSecretInput by remember(userConfigTokens.webhookSigningSecret) { mutableStateOf(userConfigTokens.webhookSigningSecret) }
    var enrollmentTokenInput by remember(userConfigTokens.deviceEnrollmentToken) { mutableStateOf(userConfigTokens.deviceEnrollmentToken) }
    var gatewayUrlInput by remember(userConfigTokens.enterpriseGatewayUrl) { mutableStateOf(userConfigTokens.enterpriseGatewayUrl) }
    var clearanceInput by remember(clearancePassphrase) { mutableStateOf(clearancePassphrase) }

    var showPrimaryKey by remember { mutableStateOf(false) }
    var showSecondaryKey by remember { mutableStateOf(false) }
    var showAuthToken by remember { mutableStateOf(false) }
    var showWebhookSecret by remember { mutableStateOf(false) }
    var showEnrollmentToken by remember { mutableStateOf(false) }
    var showClearance by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("tokens_api_credentials_tab"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hardware Cipher Banner
        item {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = AegisSurfaceVariantDark,
                border = androidx.compose.foundation.BorderStroke(1.dp, AegisSecurityGreen.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = AegisSecurityGreen,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "AES-256-GCM • ENCRYPTED SHAREDPREFERENCES",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp
                            ),
                            color = AegisSecurityGreen
                        )
                        Text(
                            text = "All user tokens, bearer credentials, and API keys are stored locally using Android KeyStore master key with AES-256-SIV key hashing and AES-256-GCM payload encryption.",
                            style = MaterialTheme.typography.labelSmall,
                            color = AegisTextSecondary
                        )
                    }
                }
            }
        }

        // Section 1: Cognitive API Keys
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = AegisSurfaceVariantDark),
                border = androidx.compose.foundation.BorderStroke(1.dp, AegisBorderDark),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.VpnKey, contentDescription = null, tint = AegisGoldPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Cognitive API Keys",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = AegisGoldPrimary
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = AegisGoldPrimary.copy(alpha = 0.15f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, AegisGoldPrimary.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = "AES-256",
                                color = AegisGoldPrimary,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Encrypted in device KeyStore. Overrides default build credentials when present.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AegisTextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    // Primary Gemini Key
                    OutlinedTextField(
                        value = primaryKeyInput,
                        onValueChange = { primaryKeyInput = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_custom_gemini_api_key"),
                        label = { Text("Primary Gemini API Key") },
                        placeholder = { Text("AIzaSy...") },
                        singleLine = true,
                        visualTransformation = if (showPrimaryKey) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
                        trailingIcon = {
                            IconButton(onClick = { showPrimaryKey = !showPrimaryKey }) {
                                Icon(
                                    imageVector = if (showPrimaryKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle Visibility"
                                )
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Secondary Provider Key
                    OutlinedTextField(
                        value = secondaryKeyInput,
                        onValueChange = { secondaryKeyInput = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_secondary_provider_api_key"),
                        label = { Text("Secondary Multi-Provider Key (Claude / OpenAI)") },
                        placeholder = { Text("sk-ant-... or sk-...") },
                        singleLine = true,
                        visualTransformation = if (showSecondaryKey) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
                        trailingIcon = {
                            IconButton(onClick = { showSecondaryKey = !showSecondaryKey }) {
                                Icon(
                                    imageVector = if (showSecondaryKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle Visibility"
                                )
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Enterprise Gateway URL
                    OutlinedTextField(
                        value = gatewayUrlInput,
                        onValueChange = { gatewayUrlInput = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_enterprise_gateway_url"),
                        label = { Text("Enterprise Gateway Endpoint (Optional)") },
                        placeholder = { Text("https://gateway.internal.aegis.corp/v1") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Done)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        if (primaryKeyInput.isNotBlank() || secondaryKeyInput.isNotBlank()) {
                            TextButton(
                                onClick = {
                                    primaryKeyInput = ""
                                    secondaryKeyInput = ""
                                    gatewayUrlInput = ""
                                    onSaveTokens(
                                        userConfigTokens.copy(
                                            primaryGeminiApiKey = "",
                                            secondaryProviderApiKey = "",
                                            enterpriseGatewayUrl = ""
                                        )
                                    )
                                }
                            ) {
                                Text("Clear Keys", color = AegisAlertRed)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Button(
                            onClick = {
                                onSaveTokens(
                                    userConfigTokens.copy(
                                        primaryGeminiApiKey = primaryKeyInput.trim(),
                                        secondaryProviderApiKey = secondaryKeyInput.trim(),
                                        enterpriseGatewayUrl = gatewayUrlInput.trim()
                                    )
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AegisGoldPrimary, contentColor = Color.Black),
                            modifier = Modifier.testTag("save_api_key_button")
                        ) {
                            Text("Save Encrypted Keys")
                        }
                    }
                }
            }
        }

        // Section 2: User Configuration Tokens
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = AegisSurfaceVariantDark),
                border = androidx.compose.foundation.BorderStroke(1.dp, AegisBorderDark),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Key, contentDescription = null, tint = AegisCyanAccent)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Sensitive User Configuration Tokens",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = AegisCyanAccent
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = AegisCyanAccent.copy(alpha = 0.15f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, AegisCyanAccent.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = "AES-256-SIV",
                                color = AegisCyanAccent,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Encrypted local tokens utilized for executive identity federation, signed webhook validation, and device attestation.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AegisTextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    // User Auth Bearer Token
                    OutlinedTextField(
                        value = authTokenInput,
                        onValueChange = { authTokenInput = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_user_auth_token"),
                        label = { Text("Executive User Bearer / JWT Token") },
                        placeholder = { Text("Bearer eyJhbGciOi...") },
                        singleLine = true,
                        visualTransformation = if (showAuthToken) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
                        trailingIcon = {
                            IconButton(onClick = { showAuthToken = !showAuthToken }) {
                                Icon(
                                    imageVector = if (showAuthToken) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle Visibility"
                                )
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Webhook Signing Secret
                    OutlinedTextField(
                        value = webhookSecretInput,
                        onValueChange = { webhookSecretInput = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_webhook_signing_secret"),
                        label = { Text("Webhook HMAC SHA-256 Signing Secret") },
                        placeholder = { Text("whsec_...") },
                        singleLine = true,
                        visualTransformation = if (showWebhookSecret) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
                        trailingIcon = {
                            IconButton(onClick = { showWebhookSecret = !showWebhookSecret }) {
                                Icon(
                                    imageVector = if (showWebhookSecret) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle Visibility"
                                )
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Device Enrollment Token
                    OutlinedTextField(
                        value = enrollmentTokenInput,
                        onValueChange = { enrollmentTokenInput = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_device_enrollment_token"),
                        label = { Text("Device Hardware Enrollment Token") },
                        placeholder = { Text("dev_attest_...") },
                        singleLine = true,
                        visualTransformation = if (showEnrollmentToken) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                        trailingIcon = {
                            IconButton(onClick = { showEnrollmentToken = !showEnrollmentToken }) {
                                Icon(
                                    imageVector = if (showEnrollmentToken) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle Visibility"
                                )
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = onRotateTokens,
                            shape = RoundedCornerShape(6.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, AegisCyanAccent),
                            modifier = Modifier.testTag("rotate_tokens_button")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, tint = AegisCyanAccent, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Rotate Nonces", color = AegisCyanAccent, fontSize = 11.sp)
                        }

                        Button(
                            onClick = {
                                onSaveTokens(
                                    userConfigTokens.copy(
                                        userAuthBearerToken = authTokenInput.trim(),
                                        webhookSigningSecret = webhookSecretInput.trim(),
                                        deviceEnrollmentToken = enrollmentTokenInput.trim()
                                    )
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AegisCyanAccent, contentColor = Color.Black),
                            modifier = Modifier.testTag("save_tokens_button")
                        ) {
                            Text("Save Encrypted Tokens")
                        }
                    }
                }
            }
        }

        // Section 3: Clearance Secret & Epoch Info
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = AegisSurfaceVariantDark),
                border = androidx.compose.foundation.BorderStroke(1.dp, AegisBorderDark),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = AegisGoldPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Executive Clearance Passphrase",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = AegisGoldPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Encrypted local passphrase required for elevated security directives and audit exports.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AegisTextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = clearanceInput,
                        onValueChange = { clearanceInput = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_clearance_passphrase"),
                        label = { Text("Clearance Secret") },
                        singleLine = true,
                        visualTransformation = if (showClearance) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                        trailingIcon = {
                            IconButton(onClick = { showClearance = !showClearance }) {
                                Icon(
                                    imageVector = if (showClearance) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle Visibility"
                                )
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val formattedDate = java.text.SimpleDateFormat("MMM dd, yyyy HH:mm", java.util.Locale.US)
                            .format(java.util.Date(userConfigTokens.lastRotatedTimestamp))
                        Text(
                            text = "Last key rotation: $formattedDate",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = AegisTextSecondary
                        )

                        Button(
                            onClick = { onSaveClearance(clearanceInput) },
                            colors = ButtonDefaults.buttonColors(containerColor = AegisGoldPrimary, contentColor = Color.Black),
                            modifier = Modifier.testTag("save_clearance_button")
                        ) {
                            Text("Save Passphrase")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KeystoreDiagnosticsTab(
    storedCount: Int,
    integrityStatus: String?,
    onRunTest: () -> Unit,
    onClearAll: () -> Unit
) {
    var showConfirmClear by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = AegisSurfaceVariantDark),
            border = androidx.compose.foundation.BorderStroke(1.dp, AegisBorderDark),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Hardware KeyStore Specification",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = AegisSecurityGreen
                )
                Spacer(modifier = Modifier.height(8.dp))

                DiagnosticRow(label = "Storage Framework", value = "EncryptedSharedPreferences")
                DiagnosticRow(label = "Value Encryption", value = "AES-256-GCM")
                DiagnosticRow(label = "Key Encryption", value = "AES-256-SIV")
                DiagnosticRow(label = "MasterKey Provider", value = "AndroidKeyStore")
                DiagnosticRow(label = "Encrypted Entries", value = "$storedCount item(s)")
            }
        }

        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = AegisSurfaceVariantDark),
            border = androidx.compose.foundation.BorderStroke(1.dp, AegisBorderDark),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Cryptographic Self-Test",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = AegisGoldPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Executes an immediate AES-256-GCM encryption and decryption roundtrip probe on the device KeyStore.",
                    style = MaterialTheme.typography.bodySmall,
                    color = AegisTextSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = onRunTest,
                    colors = ButtonDefaults.buttonColors(containerColor = AegisSecurityGreen, contentColor = Color.Black),
                    modifier = Modifier.testTag("run_keystore_probe_button")
                ) {
                    Icon(Icons.Default.VerifiedUser, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Verify KeyStore Integrity")
                }

                if (integrityStatus != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        color = if (integrityStatus.contains("PASSED")) AegisSecurityGreen.copy(alpha = 0.2f) else AegisAlertRed.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = integrityStatus,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (integrityStatus.contains("PASSED")) AegisSecurityGreen else AegisAlertRed,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        OutlinedButton(
            onClick = { showConfirmClear = true },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = AegisAlertRed),
            border = androidx.compose.foundation.BorderStroke(1.dp, AegisAlertRed.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("clear_vault_button")
        ) {
            Icon(Icons.Default.DeleteForever, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Purge All Encrypted Data")
        }
    }

    if (showConfirmClear) {
        AlertDialog(
            onDismissRequest = { showConfirmClear = false },
            title = { Text("Purge Encrypted Vault?") },
            text = { Text("This will permanently delete all encrypted keys, tokens, and credentials from the device KeyStore.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearAll()
                        showConfirmClear = false
                    }
                ) {
                    Text("Purge", color = AegisAlertRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmClear = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun DiagnosticRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = AegisTextSecondary)
        Text(text = value, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = AegisTextPrimary)
    }
}

@Composable
private fun AddNewSecretDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, VaultCategory, String, ExecutiveClearanceRequirement) -> Unit
) {
    var alias by remember { mutableStateOf("") }
    var secretValue by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(VaultCategory.API_KEY) }
    var isBiometricGated by remember { mutableStateOf(false) }
    var notes by remember { mutableStateOf("") }
    var isSecretRevealed by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = AegisSurfaceDark,
            border = androidx.compose.foundation.BorderStroke(1.dp, AegisBorderDark),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Encrypt New Secret Entry",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = AegisGoldPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = alias,
                    onValueChange = { alias = it },
                    label = { Text("Secret Alias / Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_new_secret_alias")
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = secretValue,
                    onValueChange = { secretValue = it },
                    label = { Text("Confidential Secret Value") },
                    singleLine = true,
                    visualTransformation = if (isSecretRevealed) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { isSecretRevealed = !isSecretRevealed }) {
                            Icon(
                                imageVector = if (isSecretRevealed) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Toggle Visibility"
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("input_new_secret_value")
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text("Category:", style = MaterialTheme.typography.labelSmall, color = AegisTextSecondary)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    VaultCategory.entries.forEach { cat ->
                        val isSelected = category == cat
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) AegisGoldPrimary else AegisSurfaceVariantDark,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSelected) AegisGoldPrimary else AegisBorderDark
                            ),
                            modifier = Modifier.clickable { category = cat }
                        ) {
                            Text(
                                text = cat.displayName,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) Color.Black else AegisTextSecondary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Level-V Biometric Gating Selector
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isBiometricGated) AegisGoldPrimary.copy(alpha = 0.15f) else AegisSurfaceVariantDark,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isBiometricGated) AegisGoldPrimary else AegisBorderDark
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isBiometricGated = !isBiometricGated }
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isBiometricGated,
                            onCheckedChange = { isBiometricGated = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = AegisGoldPrimary,
                                checkmarkColor = Color.Black
                            ),
                            modifier = Modifier.testTag("checkbox_biometric_gated")
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Fingerprint,
                                    contentDescription = null,
                                    tint = if (isBiometricGated) AegisGoldPrimary else AegisCyanAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Require Level-V Biometric Clearance",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (isBiometricGated) AegisGoldPrimary else AegisTextPrimary
                                )
                            }
                            Text(
                                text = "Enforces Android BiometricPrompt authentication to reveal plaintext",
                                style = MaterialTheme.typography.labelSmall,
                                color = AegisTextSecondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (alias.isNotBlank() && secretValue.isNotBlank()) {
                                val clearance = if (isBiometricGated) {
                                    ExecutiveClearanceRequirement.LEVEL_V_BIOMETRIC_GATED
                                } else {
                                    ExecutiveClearanceRequirement.STANDARD_ENCRYPTED
                                }
                                onSave(alias.trim(), secretValue.trim(), category, notes.trim(), clearance)
                            }
                        },
                        enabled = alias.isNotBlank() && secretValue.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = AegisGoldPrimary, contentColor = Color.Black),
                        modifier = Modifier.testTag("confirm_add_secret_button")
                    ) {
                        Text("Encrypt & Store")
                    }
                }
            }
        }
    }
}
