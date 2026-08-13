package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.OnSurfaceVariantLight
import com.example.ui.theme.PrimaryPurple
import com.example.ui.viewmodel.FinanceUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetScreen(
    uiState: FinanceUiState,
    onUpdateBudget: (Double) -> Unit,
    onSetCategoryBudget: (categoryName: String, amount: Double) -> Unit,
    onActionClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showEditBudgetDialog by remember { mutableStateOf(false) }
    var showCategoryBudgetDialog by remember { mutableStateOf<String?>(null) }
    var newBudgetValue by remember { mutableStateOf(uiState.monthlyBudget.toString()) }
    var catBudgetValue by remember { mutableStateOf("") }

    val remainingBudget = uiState.monthlyBudget - uiState.monthlyExpense
    val progressRatio = (uiState.monthlyExpense / (if (uiState.monthlyBudget > 0) uiState.monthlyBudget else 1.0))
        .coerceIn(0.0, 1.0).toFloat()

    val isNearLimit = progressRatio >= 0.80f
    val isOverLimit = remainingBudget < 0

    // Group expense by category
    val categoryTotals = uiState.transactions
        .filter { it.type == "EXPENSE" }
        .groupBy { it.category }
        .mapValues { entry -> entry.value.sumOf { it.amount } }

    val chartColors = listOf(
        Color(0xFF6750A4), Color(0xFFB3261E), Color(0xFF2E7D32),
        Color(0xFFED6C02), Color(0xFF0288D1), Color(0xFF9C27B0),
        Color(0xFF00796B), Color(0xFFD81B60), Color(0xFF7CB342)
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Budget & Analytics",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    )
                )
                IconButton(
                    onClick = {
                        newBudgetValue = uiState.monthlyBudget.toString()
                        showEditBudgetDialog = true
                    },
                    modifier = Modifier.testTag("edit_monthly_budget_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Budget",
                        tint = PrimaryPurple
                    )
                }
            }
        }

        // Budget Alert Banner
        if (isNearLimit || isOverLimit) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isOverLimit) ExpenseRed.copy(alpha = 0.15f) else Color(0xFFFFF3E0)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Warning",
                            tint = if (isOverLimit) ExpenseRed else Color(0xFFE65100)
                        )
                        Column {
                            Text(
                                text = if (isOverLimit) "Budget Exceeded!" else "Budget Alert (80%+ Used)",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (isOverLimit) ExpenseRed else Color(0xFFE65100)
                                )
                            )
                            Text(
                                text = if (isOverLimit)
                                    "You have spent ${String.format("%.2f", -remainingBudget)} ${uiState.currency} over your monthly limit."
                                else
                                    "You have spent ${(progressRatio * 100).toInt()}% of your monthly budget limit.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }

        // Monthly Budget Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("budget_overview_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFF6EDFF)
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "MONTHLY BUDGET OVERVIEW",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = PrimaryPurple,
                                letterSpacing = 1.sp
                            )
                        )
                        Text(
                            text = "Tap ✏️ to edit limit",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = OnSurfaceVariantLight,
                                fontSize = 10.sp
                            )
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text(
                                text = "Spent: ${String.format("%.2f", uiState.monthlyExpense)} ${uiState.currency}",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = ExpenseRed
                                )
                            )
                            Text(
                                text = "Limit: ${String.format("%.2f", uiState.monthlyBudget)} ${uiState.currency}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = OnSurfaceVariantLight
                                )
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (remainingBudget >= 0) IncomeGreen.copy(alpha = 0.15f) else ExpenseRed.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = if (remainingBudget >= 0)
                                    "${String.format("%.0f", remainingBudget)} ${uiState.currency} Left"
                                else
                                    "Exceeded ${String.format("%.0f", -remainingBudget)} ${uiState.currency}",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (remainingBudget >= 0) IncomeGreen else ExpenseRed
                                )
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { progressRatio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = if (progressRatio >= 0.9f) ExpenseRed else PrimaryPurple,
                        trackColor = Color(0xFFE7E0EB)
                    )
                }
            }
        }

        // Section: Visual Chart Report (Canvas Donut Chart)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PieChart,
                            contentDescription = "Chart",
                            tint = PrimaryPurple
                        )
                        Text(
                            text = "Spending Visual Analytics",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }

                    if (categoryTotals.isEmpty()) {
                        Text(
                            text = "No expenses recorded to build chart visualization.",
                            style = MaterialTheme.typography.bodyMedium.copy(color = OnSurfaceVariantLight),
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    } else {
                        val totalExp = categoryTotals.values.sum().toFloat()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            // Donut Canvas
                            Box(
                                modifier = Modifier.size(130.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    var startAngle = -90f
                                    val strokeWidth = 28f

                                    categoryTotals.entries.forEachIndexed { index, entry ->
                                        val sweepAngle = (entry.value.toFloat() / totalExp) * 360f
                                        val color = chartColors[index % chartColors.size]

                                        drawArc(
                                            color = color,
                                            startAngle = startAngle,
                                            sweepAngle = sweepAngle,
                                            useCenter = false,
                                            style = Stroke(width = strokeWidth)
                                        )
                                        startAngle += sweepAngle
                                    }
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "${String.format("%.0f", totalExp)}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = uiState.currency,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.sp,
                                            color = OnSurfaceVariantLight
                                        )
                                    )
                                }
                            }

                            // Chart Legend
                            Column(
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                categoryTotals.entries.take(5).forEachIndexed { index, entry ->
                                    val color = chartColors[index % chartColors.size]
                                    val pct = ((entry.value / totalExp) * 100).toInt()
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(color)
                                        )
                                        Text(
                                            text = "${entry.key} ($pct%)",
                                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Category Budgets Header
        item {
            Text(
                text = "Category Budget Allocation",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            )
        }

        val expenseCategories = uiState.categories.filter { it.type == "EXPENSE" }
        if (expenseCategories.isEmpty()) {
            item {
                Text(text = "No categories available", style = MaterialTheme.typography.bodySmall)
            }
        } else {
            items(expenseCategories) { cat ->
                val spent = categoryTotals[cat.name] ?: 0.0
                val catBudgetObj = uiState.categoryBudgets.firstOrNull { it.categoryName == cat.name }
                val catBudgetAmount = catBudgetObj?.budgetAmount ?: 0.0
                val catRatio = if (catBudgetAmount > 0) (spent / catBudgetAmount).coerceIn(0.0, 1.0).toFloat() else 0f

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            catBudgetValue = if (catBudgetAmount > 0) catBudgetAmount.toString() else ""
                            showCategoryBudgetDialog = cat.name
                        }
                        .testTag("category_budget_item_${cat.name.lowercase()}"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(text = cat.iconEmoji, fontSize = 18.sp)
                                Text(
                                    text = cat.name,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                                )
                            }
                            Text(
                                text = if (catBudgetAmount > 0)
                                    "${String.format("%.0f", spent)} / ${String.format("%.0f", catBudgetAmount)} ${uiState.currency}"
                                else
                                    "${String.format("%.0f", spent)} ${uiState.currency} (Set Budget)",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = if (catBudgetAmount > 0 && spent > catBudgetAmount) ExpenseRed else PrimaryPurple,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }

                        if (catBudgetAmount > 0) {
                            LinearProgressIndicator(
                                progress = { catRatio },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = if (spent > catBudgetAmount) ExpenseRed else PrimaryPurple,
                                trackColor = Color(0xFFE7E0EB)
                            )
                        }
                    }
                }
            }
        }
    }

    // Edit Overall Monthly Budget Dialog
    if (showEditBudgetDialog) {
        AlertDialog(
            onDismissRequest = { showEditBudgetDialog = false },
            title = { Text("Set Monthly Budget") },
            text = {
                OutlinedTextField(
                    value = newBudgetValue,
                    onValueChange = { newBudgetValue = it },
                    label = { Text("Budget Limit (${uiState.currency})") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amount = newBudgetValue.toDoubleOrNull() ?: 4000.0
                        onUpdateBudget(amount)
                        showEditBudgetDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditBudgetDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Edit Category Budget Dialog
    val targetCatName = showCategoryBudgetDialog
    if (targetCatName != null) {
        AlertDialog(
            onDismissRequest = { showCategoryBudgetDialog = null },
            title = { Text("Set Budget for $targetCatName") },
            text = {
                OutlinedTextField(
                    value = catBudgetValue,
                    onValueChange = { catBudgetValue = it },
                    label = { Text("Category Budget (${uiState.currency})") },
                    placeholder = { Text("e.g. 800") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amount = catBudgetValue.toDoubleOrNull() ?: 0.0
                        onSetCategoryBudget(targetCatName, amount)
                        showCategoryBudgetDialog = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCategoryBudgetDialog = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}
