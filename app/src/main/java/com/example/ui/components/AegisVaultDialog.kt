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
import com.example.data.SecureVaultEntry
import com.example.data.VaultCategory
import com.example.ui.theme.*

@Composable
fun AegisVaultDialog(
    activeCustomApiKey: String,
    clearancePassphrase: String,
    vaultEntries: List<SecureVaultEntry>,
    onSaveApiKey: (String) -> Unit,
    onSaveClearance: (String) -> Unit,
    onSaveEntry: (String, String, VaultCategory, String) -> Unit,
    onDeleteEntry: (String) -> Unit,
    onClearAll: () -> Unit,
    onRunIntegrityTest: () -> Boolean,
    onDismiss: () -> Unit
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
                                "API Credentials",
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
                            onAddNew = { showAddDialog = true },
                            onDeleteEntry = onDeleteEntry,
                            onCopyValue = { value, alias ->
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText(alias, value)
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(context, "$alias copied to clipboard", Toast.LENGTH_SHORT).show()
                            }
                        )
                        1 -> ApiCredentialsTab(
                            activeCustomApiKey = activeCustomApiKey,
                            clearancePassphrase = clearancePassphrase,
                            onSaveApiKey = {
                                onSaveApiKey(it)
                                Toast.makeText(context, "API Key encrypted & saved", Toast.LENGTH_SHORT).show()
                            },
                            onSaveClearance = {
                                onSaveClearance(it)
                                Toast.makeText(context, "Clearance passphrase encrypted & saved", Toast.LENGTH_SHORT).show()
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
            onSave = { alias, secret, category, notes ->
                onSaveEntry(alias, secret, category, notes)
                showAddDialog = false
                Toast.makeText(context, "Secret '$alias' encrypted into local storage", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
private fun VaultSecretsListTab(
    entries: List<SecureVaultEntry>,
    onAddNew: () -> Unit,
    onDeleteEntry: (String) -> Unit,
    onCopyValue: (String, String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Encrypted Local Storage Registry",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = AegisTextPrimary
            )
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

        if (entries.isEmpty()) {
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
                        text = "Encrypted vault is empty",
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
                items(entries, key = { it.id }) { entry ->
                    VaultEntryCard(
                        entry = entry,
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
    onDelete: () -> Unit,
    onCopy: () -> Unit
) {
    var isRevealed by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = AegisSurfaceVariantDark),
        border = androidx.compose.foundation.BorderStroke(1.dp, AegisBorderDark),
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
                Row(verticalAlignment = Alignment.CenterVertically) {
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
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = entry.alias,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = AegisTextPrimary
                    )
                }

                Row {
                    IconButton(
                        onClick = { isRevealed = !isRevealed },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = if (isRevealed) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = "Toggle Reveal",
                            tint = AegisCyanAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onCopy,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy Secret",
                            tint = AegisGoldPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(32.dp)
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

            Surface(
                color = Color.Black.copy(alpha = 0.4f),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isRevealed) entry.secretValue else "••••••••••••••••••••••••••••••••",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    color = if (isRevealed) AegisTextPrimary else AegisTextSecondary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                )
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
private fun ApiCredentialsTab(
    activeCustomApiKey: String,
    clearancePassphrase: String,
    onSaveApiKey: (String) -> Unit,
    onSaveClearance: (String) -> Unit
) {
    var apiKeyInput by remember(activeCustomApiKey) { mutableStateOf(activeCustomApiKey) }
    var clearanceInput by remember(clearancePassphrase) { mutableStateOf(clearancePassphrase) }
    var showApiKey by remember { mutableStateOf(false) }
    var showClearance by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = AegisSurfaceVariantDark),
                border = androidx.compose.foundation.BorderStroke(1.dp, AegisBorderDark),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.VpnKey, contentDescription = null, tint = AegisGoldPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Gemini Cognitive API Key",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = AegisGoldPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Encrypted in local device KeyStore with AES-256-GCM. Overrides default environment build key when set.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AegisTextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = apiKeyInput,
                        onValueChange = { apiKeyInput = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_custom_gemini_api_key"),
                        label = { Text("Custom Gemini API Key") },
                        placeholder = { Text("AIzaSy...") },
                        singleLine = true,
                        visualTransformation = if (showApiKey) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                        trailingIcon = {
                            IconButton(onClick = { showApiKey = !showApiKey }) {
                                Icon(
                                    imageVector = if (showApiKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle Visibility"
                                )
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        if (apiKeyInput.isNotBlank()) {
                            TextButton(
                                onClick = {
                                    apiKeyInput = ""
                                    onSaveApiKey("")
                                }
                            ) {
                                Text("Reset to Default", color = AegisAlertRed)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Button(
                            onClick = { onSaveApiKey(apiKeyInput) },
                            colors = ButtonDefaults.buttonColors(containerColor = AegisGoldPrimary, contentColor = Color.Black),
                            modifier = Modifier.testTag("save_api_key_button")
                        ) {
                            Text("Save Encrypted Key")
                        }
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = AegisSurfaceVariantDark),
                border = androidx.compose.foundation.BorderStroke(1.dp, AegisBorderDark),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = AegisCyanAccent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Security Clearance Passphrase",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = AegisCyanAccent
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
                        horizontalArrangement = Arrangement.End
                    ) {
                        Button(
                            onClick = { onSaveClearance(clearanceInput) },
                            colors = ButtonDefaults.buttonColors(containerColor = AegisCyanAccent, contentColor = Color.Black),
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
    onSave: (String, String, VaultCategory, String) -> Unit
) {
    var alias by remember { mutableStateOf("") }
    var secretValue by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(VaultCategory.API_KEY) }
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
                                onSave(alias.trim(), secretValue.trim(), category, notes.trim())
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
