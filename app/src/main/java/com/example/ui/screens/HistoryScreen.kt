package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.entity.TransactionEntity
import com.example.ui.components.TransactionCardItem
import com.example.ui.models.TransactionItem
import com.example.ui.theme.OnSurfaceVariantLight
import com.example.ui.theme.PrimaryPurple
import com.example.ui.viewmodel.FinanceUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    uiState: FinanceUiState,
    onTransactionClick: (TransactionEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }
    var sortOrder by remember { mutableStateOf("Newest") } // "Newest", "Oldest", "Highest", "Lowest"

    val filterOptions = listOf("All", "Expense", "Income")
    val sortOptions = listOf("Newest", "Oldest", "Highest", "Lowest")

    val filteredList = uiState.transactions.filter { item ->
        val matchesSearch = item.title.contains(searchQuery, ignoreCase = true) ||
                item.category.contains(searchQuery, ignoreCase = true) ||
                item.note.contains(searchQuery, ignoreCase = true) ||
                item.paymentMethod.contains(searchQuery, ignoreCase = true)

        val matchesFilter = when (selectedFilter) {
            "Expense" -> item.type == "EXPENSE"
            "Income" -> item.type == "INCOME"
            else -> true
        }
        matchesSearch && matchesFilter
    }.sortedWith { a, b ->
        when (sortOrder) {
            "Oldest" -> a.timestamp.compareTo(b.timestamp)
            "Highest" -> b.amount.compareTo(a.amount)
            "Lowest" -> a.amount.compareTo(b.amount)
            else -> b.timestamp.compareTo(a.timestamp) // Newest
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Transaction History",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("history_search_input"),
            placeholder = { Text("Search title, category, note...", fontSize = 14.sp) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search"
                )
            },
            shape = RoundedCornerShape(16.dp),
            singleLine = true,
            colors = TextFieldDefaults.colors(
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedContainerColor = MaterialTheme.colorScheme.surface
            )
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Type Filter Chips Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            filterOptions.forEach { option ->
                val isSelected = option == selectedFilter
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedFilter = option },
                    label = { Text(option, fontSize = 12.sp) },
                    modifier = Modifier.testTag("filter_chip_$option"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PrimaryPurple,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        // Sort Order Filter Chips Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Sort:",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = OnSurfaceVariantLight
                )
            )
            sortOptions.forEach { sort ->
                val isSelected = sort == sortOrder
                AssistChip(
                    onClick = { sortOrder = sort },
                    label = { Text(sort, fontSize = 11.sp) },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = if (isSelected) PrimaryPurple.copy(alpha = 0.2f) else Color.Transparent
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (filteredList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No matching transactions found",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = OnSurfaceVariantLight
                    )
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(filteredList) { item ->
                    val displayItem = TransactionItem(
                        id = item.id.toString(),
                        title = item.title,
                        category = item.category,
                        date = "${item.date}, ${item.time}",
                        amount = "${if (item.type == "EXPENSE") "-" else "+"}${String.format("%.2f", item.amount)} ${uiState.currency}",
                        isExpense = item.type == "EXPENSE",
                        paymentMethod = item.paymentMethod,
                        iconEmoji = item.categoryIcon,
                        iconBgColorHex = 0xFFFFD8E4
                    )
                    TransactionCardItem(
                        item = displayItem,
                        onClick = { onTransactionClick(item) }
                    )
                }
            }
        }
    }
}
