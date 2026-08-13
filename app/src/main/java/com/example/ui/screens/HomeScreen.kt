package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.db.entity.TransactionEntity
import com.example.ui.components.*
import com.example.ui.models.TransactionItem
import com.example.ui.viewmodel.FinanceUiState

@Composable
fun HomeScreen(
    uiState: FinanceUiState,
    onNavigateToHistory: () -> Unit,
    onNavigateToBudget: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onAddExpenseClick: () -> Unit,
    onAddIncomeClick: () -> Unit,
    onManageCategoriesClick: () -> Unit,
    onTransactionClick: (TransactionEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp)
    ) {
        // Top Header Branding
        item {
            TopHeader(
                onSettingsClick = onNavigateToSettings
            )
        }

        // Current Balance Card
        item {
            CurrentBalanceCard(
                balanceAmount = String.format("%.2f", uiState.currentBalance),
                currency = uiState.currency,
                monthlySavings = String.format("+ %.2f", uiState.monthlyIncome - uiState.monthlyExpense)
            )
        }

        // Income and Expense Summary Cards
        item {
            SummaryCards(
                incomeAmount = String.format("%.2f", uiState.totalIncome),
                expenseAmount = String.format("%.2f", uiState.totalExpense),
                currency = uiState.currency,
                incomeDateRange = "All Time Summary",
                budgetText = "Budget: ${String.format("%.0f", uiState.monthlyBudget)} ${uiState.currency}"
            )
        }

        // Quick Actions Row
        item {
            QuickActionsRow(
                onAddExpense = onAddExpenseClick,
                onAddIncome = onAddIncomeClick,
                onViewReport = onNavigateToBudget,
                onManageCategories = onManageCategoriesClick
            )
        }

        // Recent Transactions Section Header
        item {
            RecentTransactionsHeader(
                onSeeAllClick = onNavigateToHistory
            )
        }

        // Recent Transactions Item List (Take up to 5)
        val recentList = uiState.transactions.take(5)
        if (recentList.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Text(
                        text = "No transactions recorded yet. Tap ➕ or 💸 above to add one!",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        } else {
            items(recentList) { transaction ->
                val displayItem = TransactionItem(
                    id = transaction.id.toString(),
                    title = transaction.title,
                    category = transaction.category,
                    date = "${transaction.date}, ${transaction.time}",
                    amount = "${if (transaction.type == "EXPENSE") "-" else "+"}${String.format("%.2f", transaction.amount)} ${uiState.currency}",
                    isExpense = transaction.type == "EXPENSE",
                    paymentMethod = transaction.paymentMethod,
                    iconEmoji = transaction.categoryIcon,
                    iconBgColorHex = 0xFFFFD8E4
                )
                TransactionCardItem(
                    item = displayItem,
                    onClick = { onTransactionClick(transaction) }
                )
            }
        }
    }
}
