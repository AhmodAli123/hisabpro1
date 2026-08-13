package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.entity.CategoryEntity
import com.example.data.db.entity.PaymentMethodEntity
import com.example.data.db.entity.TransactionEntity
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.OnSurfaceVariantLight
import com.example.ui.theme.PrimaryPurple
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTransactionSheet(
    initialType: String = "EXPENSE",
    transactionToEdit: TransactionEntity? = null,
    availableCategories: List<CategoryEntity>,
    availablePaymentMethods: List<PaymentMethodEntity>,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        amount: Double,
        type: String,
        category: String,
        categoryIcon: String,
        date: String,
        time: String,
        paymentMethod: String,
        note: String
    ) -> Unit,
    onDelete: ((TransactionEntity) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val currentDateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    val currentTimeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

    var selectedType by remember { mutableStateOf(transactionToEdit?.type ?: initialType) }
    var amountText by remember { mutableStateOf(transactionToEdit?.amount?.toString() ?: "") }
    var titleText by remember { mutableStateOf(transactionToEdit?.title ?: "") }
    var noteText by remember { mutableStateOf(transactionToEdit?.note ?: "") }
    var dateText by remember { mutableStateOf(transactionToEdit?.date ?: currentDateStr) }
    var timeText by remember { mutableStateOf(transactionToEdit?.time ?: currentTimeStr) }

    val filteredCategories = availableCategories.filter {
        it.type == selectedType || it.type == "BOTH"
    }

    var selectedCategory by remember {
        mutableStateOf(
            filteredCategories.find { it.name == transactionToEdit?.category }
                ?: filteredCategories.firstOrNull()
        )
    }

    var selectedPaymentMethod by remember {
        mutableStateOf(
            availablePaymentMethods.find { it.name == transactionToEdit?.paymentMethod }?.name
                ?: availablePaymentMethods.firstOrNull()?.name ?: "Cash"
        )
    }

    // Update category when type tab changes
    LaunchedEffect(selectedType) {
        val newFiltered = availableCategories.filter { it.type == selectedType || it.type == "BOTH" }
        if (selectedCategory == null || selectedCategory?.type != selectedType) {
            selectedCategory = newFiltered.firstOrNull()
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (transactionToEdit == null) "Add Transaction" else "Edit Transaction",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_transaction_sheet")
                ) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                }
            }

            // Expense vs Income Type Switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xFFE8DEF8))
                    .padding(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (selectedType == "EXPENSE") ExpenseRed else Color.Transparent)
                        .clickable { selectedType = "EXPENSE" }
                        .testTag("type_expense_tab"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Expense",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (selectedType == "EXPENSE") Color.White else OnSurfaceVariantLight
                        )
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (selectedType == "INCOME") IncomeGreen else Color.Transparent)
                        .clickable { selectedType = "INCOME" }
                        .testTag("type_income_tab"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Income",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (selectedType == "INCOME") Color.White else OnSurfaceVariantLight
                        )
                    )
                }
            }

            // Amount Input Field
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text("Amount (SAR)") },
                placeholder = { Text("0.00") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("amount_input_field"),
                singleLine = true,
                shape = RoundedCornerShape(16.dp)
            )

            // Title / Description Field
            OutlinedTextField(
                value = titleText,
                onValueChange = { titleText = it },
                label = { Text("Title / Description") },
                placeholder = { Text("e.g. Al Baik Restaurant") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("title_input_field"),
                singleLine = true,
                shape = RoundedCornerShape(16.dp)
            )

            // Select Category Section
            Text(
                text = "Select Category",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = PrimaryPurple
                )
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(filteredCategories) { cat ->
                    val isSelected = cat.id == selectedCategory?.id
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { selectedCategory = cat }
                            .testTag("category_option_${cat.name.lowercase()}"),
                        color = if (isSelected) PrimaryPurple else Color(cat.colorHex),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(text = cat.iconEmoji, fontSize = 16.sp)
                            Text(
                                text = cat.name,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isSelected) Color.White else Color.Black
                                )
                            )
                        }
                    }
                }
            }

            // Payment Method Selector
            Text(
                text = "Payment Method",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = PrimaryPurple
                )
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(availablePaymentMethods) { method ->
                    val isSelected = method.name == selectedPaymentMethod
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedPaymentMethod = method.name },
                        label = { Text("${method.iconEmoji} ${method.name}") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryPurple,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("payment_method_${method.name.lowercase()}")
                    )
                }
            }

            // Date & Time Fields
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = dateText,
                    onValueChange = { dateText = it },
                    label = { Text("Date (YYYY-MM-DD)") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("date_input_field"),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = timeText,
                    onValueChange = { timeText = it },
                    label = { Text("Time (HH:mm)") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("time_input_field"),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
            }

            // Note Field
            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                label = { Text("Note (Optional)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("note_input_field"),
                shape = RoundedCornerShape(16.dp)
            )

            // Save and Delete Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (transactionToEdit != null && onDelete != null) {
                    IconButton(
                        onClick = { onDelete(transactionToEdit) },
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(ExpenseRed.copy(alpha = 0.15f))
                            .testTag("delete_transaction_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = ExpenseRed
                        )
                    }
                }

                Button(
                    onClick = {
                        val amountVal = amountText.toDoubleOrNull() ?: 0.0
                        val categoryName = selectedCategory?.name ?: "Other"
                        val categoryIcon = selectedCategory?.iconEmoji ?: "📦"
                        val finalTitle = titleText.ifBlank { categoryName }

                        if (amountVal > 0.0) {
                            onSave(
                                finalTitle,
                                amountVal,
                                selectedType,
                                categoryName,
                                categoryIcon,
                                dateText,
                                timeText,
                                selectedPaymentMethod,
                                noteText
                            )
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("save_transaction_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                ) {
                    Text(
                        text = if (transactionToEdit == null) "Save Transaction" else "Update Transaction",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}
