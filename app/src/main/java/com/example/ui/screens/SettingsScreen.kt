package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.OnSurfaceVariantLight
import com.example.ui.theme.PrimaryPurple
import com.example.ui.viewmodel.FinanceUiState

@Composable
fun SettingsScreen(
    uiState: FinanceUiState,
    onOptionClick: (String) -> Unit,
    onManageCategoriesClick: () -> Unit,
    onManageRecurringClick: () -> Unit,
    onCreateBackupClick: () -> Unit,
    onRestoreBackupClick: () -> Unit,
    onExportCsvClick: () -> Unit,
    onSetPinClick: (String) -> Unit,
    onSetCurrencyClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showSetPinDialog by remember { mutableStateOf(false) }
    var showCurrencyDialog by remember { mutableStateOf(false) }
    var newPinText by remember { mutableStateOf("") }

    val currencies = listOf(
        "SAR" to "Saudi Riyal",
        "BDT" to "Bangladeshi Taka",
        "USD" to "US Dollar",
        "EUR" to "Euro",
        "AED" to "UAE Dirham",
        "INR" to "Indian Rupee",
        "GBP" to "British Pound"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp)
    ) {
        item {
            Text(
                text = "Settings & Preferences",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                )
            )
        }

        // Section: Finance Configuration
        item {
            SettingsSectionHeader(title = "FINANCE CONFIGURATION")
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column {
                    SettingsRow(
                        icon = Icons.Default.Category,
                        title = "Manage Categories",
                        subtitle = "${uiState.categories.size} Active Categories (Add, Rename, Delete)",
                        onClick = onManageCategoriesClick
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    SettingsRow(
                        icon = Icons.Default.Repeat,
                        title = "Recurring Bills & Subscriptions",
                        subtitle = "${uiState.recurringTransactions.size} Scheduled items (Rent, Utilities, Salary)",
                        onClick = onManageRecurringClick
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    SettingsRow(
                        icon = Icons.Default.AttachMoney,
                        title = "Primary Currency",
                        subtitle = "${uiState.currency} — Tap to switch active currency",
                        onClick = { showCurrencyDialog = true }
                    )
                }
            }
        }

        // Section: Preferences
        item {
            SettingsSectionHeader(title = "PREFERENCES & INSIGHTS")
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column {
                    SettingsRow(
                        icon = Icons.Default.Savings,
                        title = "Monthly Savings Efficiency Rate",
                        subtitle = "Current Savings Rate: ${uiState.savingsRatePercent}% of Net Income",
                        onClick = { onOptionClick("Savings Efficiency: ${uiState.savingsRatePercent}%") }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    SettingsRow(
                        icon = Icons.Default.Language,
                        title = "Language",
                        subtitle = "English (Multilingual system ready)",
                        onClick = { onOptionClick("Language Settings") }
                    )
                }
            }
        }

        // Section: Security
        item {
            SettingsSectionHeader(title = "SECURITY & PRIVACY")
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column {
                    SettingsRow(
                        icon = Icons.Default.Lock,
                        title = "App Lock (4-Digit PIN)",
                        subtitle = if (uiState.pinCode.isNullOrEmpty()) "Disabled — Tap to set PIN" else "Enabled — Tap to change or remove",
                        onClick = { showSetPinDialog = true }
                    )
                }
            }
        }

        // Section: Local Data & Backup
        item {
            SettingsSectionHeader(title = "LOCAL DATA & BACKUP")
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column {
                    SettingsRow(
                        icon = Icons.Default.Backup,
                        title = "Create Local JSON Backup",
                        subtitle = "Export encrypted backup package of all transactions & budgets",
                        onClick = onCreateBackupClick
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    SettingsRow(
                        icon = Icons.Default.Restore,
                        title = "Restore Backup",
                        subtitle = "Import and restore financial data from JSON file",
                        onClick = onRestoreBackupClick
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    SettingsRow(
                        icon = Icons.Default.FileDownload,
                        title = "Export CSV Financial Statement",
                        subtitle = "Generate offline spreadsheet statement of all transactions",
                        onClick = onExportCsvClick
                    )
                }
            }
        }

        // Section: About
        item {
            SettingsSectionHeader(title = "ABOUT")
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "HisabPro Personal Finance",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Version 1.0 (Phase 5 Complete Edition)",
                        style = MaterialTheme.typography.bodySmall.copy(color = OnSurfaceVariantLight)
                    )
                    Text(
                        text = "100% Offline Native Android App with Room Database",
                        style = MaterialTheme.typography.bodySmall.copy(color = PrimaryPurple)
                    )
                }
            }
        }
    }

    // Currency Switcher Dialog
    if (showCurrencyDialog) {
        AlertDialog(
            onDismissRequest = { showCurrencyDialog = false },
            title = { Text("Select Primary Currency") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    currencies.forEach { (code, name) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSetCurrencyClick(code)
                                    showCurrencyDialog = false
                                }
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "$name ($code)", fontWeight = FontWeight.Medium)
                            if (uiState.currency == code) {
                                Icon(imageVector = Icons.Default.Check, contentDescription = "Selected", tint = PrimaryPurple)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCurrencyDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Set PIN Dialog
    if (showSetPinDialog) {
        AlertDialog(
            onDismissRequest = { showSetPinDialog = false },
            title = { Text(if (uiState.pinCode.isNullOrEmpty()) "Set 4-Digit Security PIN" else "Change / Remove PIN") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Enter a 4-digit numeric PIN code to protect your local finance app. Leave blank to remove PIN.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(
                        value = newPinText,
                        onValueChange = { if (it.length <= 4) newPinText = it },
                        label = { Text("4-Digit PIN") },
                        placeholder = { Text("e.g. 1234") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSetPinClick(newPinText)
                        showSetPinDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                ) {
                    Text("Save PIN")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSetPinDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            color = PrimaryPurple,
            letterSpacing = 1.sp,
            fontSize = 11.sp
        ),
        modifier = Modifier.padding(start = 4.dp)
    )
}

@Composable
fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(16.dp)
            .testTag("settings_row_${title.lowercase().replace(" ", "_")}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = PrimaryPurple,
            modifier = Modifier.size(24.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = OnSurfaceVariantLight,
                    fontSize = 11.sp
                )
            )
        }
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = OnSurfaceVariantLight
        )
    }
}
