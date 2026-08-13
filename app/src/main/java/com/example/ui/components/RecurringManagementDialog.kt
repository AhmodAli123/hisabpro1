package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.entity.CategoryEntity
import com.example.data.db.entity.RecurringTransactionEntity
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.OnSurfaceVariantLight
import com.example.ui.theme.PrimaryPurple

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecurringManagementDialog(
    recurringList: List<RecurringTransactionEntity>,
    availableCategories: List<CategoryEntity>,
    currency: String,
    onDismiss: () -> Unit,
    onAddRecurring: (
        title: String,
        amount: Double,
        type: String,
        category: String,
        categoryIcon: String,
        frequency: String,
        nextDueDate: String,
        paymentMethod: String,
        note: String
    ) -> Unit,
    onDeleteRecurring: (RecurringTransactionEntity) -> Unit,
    onPostNow: (RecurringTransactionEntity) -> Unit
) {
    var showAddForm by remember { mutableStateOf(false) }

    var title by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("EXPENSE") }
    var frequency by remember { mutableStateOf("Monthly") }
    var selectedCategory by remember { mutableStateOf("Rent") }
    var nextDueDate by remember { mutableStateOf("2026-09-01") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Recurring Bills & Subscriptions")
                IconButton(
                    onClick = { showAddForm = !showAddForm },
                    modifier = Modifier.testTag("add_recurring_btn")
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add", tint = PrimaryPurple)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 450.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (showAddForm) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF6EDFF)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "New Scheduled Bill / Income",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = PrimaryPurple)
                            )
                            OutlinedTextField(
                                value = title,
                                onValueChange = { title = it },
                                label = { Text("Title") },
                                placeholder = { Text("e.g. Internet Bill") },
                                singleLine = true,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = amountText,
                                onValueChange = { amountText = it },
                                label = { Text("Amount ($currency)") },
                                singleLine = true,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = frequency == "Monthly",
                                    onClick = { frequency = "Monthly" },
                                    label = { Text("Monthly") }
                                )
                                FilterChip(
                                    selected = frequency == "Weekly",
                                    onClick = { frequency = "Weekly" },
                                    label = { Text("Weekly") }
                                )
                                FilterChip(
                                    selected = frequency == "Yearly",
                                    onClick = { frequency = "Yearly" },
                                    label = { Text("Yearly") }
                                )
                            }
                            Button(
                                onClick = {
                                    val amt = amountText.toDoubleOrNull() ?: 0.0
                                    if (title.isNotBlank() && amt > 0) {
                                        val catObj = availableCategories.find { it.name == selectedCategory }
                                        val icon = catObj?.iconEmoji ?: "📦"
                                        onAddRecurring(
                                            title, amt, type, selectedCategory, icon, frequency, nextDueDate, "Bank", "Scheduled auto-bill"
                                        )
                                        showAddForm = false
                                        title = ""
                                        amountText = ""
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                            ) {
                                Text("Save Scheduled Item")
                            }
                        }
                    }
                }

                if (recurringList.isEmpty() && !showAddForm) {
                    Text(
                        text = "No scheduled recurring bills yet. Tap + to set up monthly subscriptions, rent, or salary reminders.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = OnSurfaceVariantLight),
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(recurringList) { item ->
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(text = item.categoryIcon, fontSize = 16.sp)
                                            Text(
                                                text = item.title,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                            )
                                        }
                                        Text(
                                            text = "${item.frequency} • Due: ${item.nextDueDate}",
                                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, color = OnSurfaceVariantLight)
                                        )
                                        Text(
                                            text = "${if (item.type == "INCOME") "+" else "-"}${String.format("%.2f", item.amount)} $currency",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = if (item.type == "INCOME") IncomeGreen else ExpenseRed
                                            )
                                        )
                                    }

                                    Row {
                                        IconButton(onClick = { onPostNow(item) }) {
                                            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Post Now", tint = IncomeGreen)
                                        }
                                        IconButton(onClick = { onDeleteRecurring(item) }) {
                                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = ExpenseRed)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
