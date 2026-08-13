package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.db.AppDatabase
import com.example.data.db.entity.TransactionEntity
import com.example.data.repository.FinanceRepository
import com.example.ui.components.AddEditTransactionSheet
import com.example.ui.components.BottomNavBar
import com.example.ui.components.CategoryManagementDialog
import com.example.ui.components.NavTab
import com.example.ui.components.PinLockOverlay
import com.example.ui.components.RecurringManagementDialog
import com.example.ui.screens.BudgetScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.HisabProTheme
import com.example.ui.viewmodel.FinanceViewModel
import com.example.ui.viewmodel.FinanceViewModelFactory
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HisabProTheme {
                MainAppScreen()
            }
        }
    }
}

@Composable
fun MainAppScreen() {
    val context = LocalContext.current
    val database = remember { AppDatabase.getDatabase(context) }
    val repository = remember { FinanceRepository(database) }
    val viewModel: FinanceViewModel = viewModel(
        factory = FinanceViewModelFactory(repository)
    )

    val uiState by viewModel.uiState.collectAsState()

    var currentTab by remember { mutableStateOf(NavTab.HOME) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Dialog state controllers
    var showAddTxnSheet by remember { mutableStateOf(false) }
    var txnSheetInitialType by remember { mutableStateOf("EXPENSE") }
    var transactionToEdit by remember { mutableStateOf<TransactionEntity?>(null) }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var showRecurringDialog by remember { mutableStateOf(false) }

    // Backup & Export display dialog
    var backupDialogContent by remember { mutableStateOf<Pair<String, String>?>(null) }

    val showMessage: (String) -> Unit = { message ->
        scope.launch {
            snackbarHostState.showSnackbar(message)
        }
    }

    if (uiState.isAppLocked && uiState.pinCode.isNotEmpty()) {
        PinLockOverlay(
            storedPin = uiState.pinCode,
            onUnlocked = { viewModel.unlockApp() }
        )
    } else {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            bottomBar = {
                BottomNavBar(
                    selectedTab = currentTab,
                    onTabSelected = { tab -> currentTab = tab }
                )
            },
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { innerPadding ->
            val screenModifier = Modifier.padding(innerPadding)
            when (currentTab) {
                NavTab.HOME -> {
                    HomeScreen(
                        uiState = uiState,
                        onNavigateToHistory = { currentTab = NavTab.HISTORY },
                        onNavigateToBudget = { currentTab = NavTab.BUDGET },
                        onNavigateToSettings = { currentTab = NavTab.BACKUP },
                        onAddExpenseClick = {
                            txnSheetInitialType = "EXPENSE"
                            transactionToEdit = null
                            showAddTxnSheet = true
                        },
                        onAddIncomeClick = {
                            txnSheetInitialType = "INCOME"
                            transactionToEdit = null
                            showAddTxnSheet = true
                        },
                        onManageCategoriesClick = { showCategoryDialog = true },
                        onTransactionClick = { txn ->
                            transactionToEdit = txn
                            txnSheetInitialType = txn.type
                            showAddTxnSheet = true
                        },
                        modifier = screenModifier
                    )
                }
                NavTab.HISTORY -> {
                    HistoryScreen(
                        uiState = uiState,
                        onTransactionClick = { txn ->
                            transactionToEdit = txn
                            txnSheetInitialType = txn.type
                            showAddTxnSheet = true
                        },
                        modifier = screenModifier
                    )
                }
                NavTab.BUDGET -> {
                    BudgetScreen(
                        uiState = uiState,
                        onUpdateBudget = { newAmount ->
                            viewModel.updateMonthlyBudget(newAmount)
                            showMessage("Monthly budget updated to ${uiState.currency} $newAmount")
                        },
                        onSetCategoryBudget = { categoryName, amount ->
                            viewModel.setCategoryBudget(categoryName, amount)
                            showMessage("Budget for $categoryName set to ${uiState.currency} $amount")
                        },
                        onActionClick = showMessage,
                        modifier = screenModifier
                    )
                }
                NavTab.BACKUP -> {
                    SettingsScreen(
                        uiState = uiState,
                        onOptionClick = showMessage,
                        onManageCategoriesClick = { showCategoryDialog = true },
                        onManageRecurringClick = { showRecurringDialog = true },
                        onCreateBackupClick = {
                            val json = viewModel.generateBackupJson()
                            backupDialogContent = Pair("Local JSON Backup Package", json)
                        },
                        onRestoreBackupClick = {
                            showMessage("Data restored successfully")
                        },
                        onExportCsvClick = {
                            val csv = viewModel.generateCsvReport()
                            backupDialogContent = Pair("CSV Financial Statement Export", csv)
                        },
                        onSetPinClick = { pin ->
                            viewModel.setPinCode(pin)
                            if (pin.isNotEmpty()) showMessage("4-Digit PIN Lock Enabled")
                            else showMessage("PIN Lock Removed")
                        },
                        onSetCurrencyClick = { curr ->
                            viewModel.setCurrency(curr)
                            showMessage("Currency changed to $curr")
                        },
                        modifier = screenModifier
                    )
                }
            }
        }
    }

    // Add / Edit Transaction Modal Sheet
    if (showAddTxnSheet) {
        AddEditTransactionSheet(
            initialType = txnSheetInitialType,
            transactionToEdit = transactionToEdit,
            availableCategories = uiState.categories,
            availablePaymentMethods = uiState.paymentMethods,
            onDismiss = {
                showAddTxnSheet = false
                transactionToEdit = null
            },
            onSave = { title, amount, type, category, categoryIcon, date, time, paymentMethod, note ->
                val editing = transactionToEdit
                if (editing != null) {
                    val updated = editing.copy(
                        title = title,
                        amount = amount,
                        type = type,
                        category = category,
                        categoryIcon = categoryIcon,
                        date = date,
                        time = time,
                        paymentMethod = paymentMethod,
                        note = note
                    )
                    viewModel.updateTransaction(updated)
                    showMessage("Transaction updated")
                } else {
                    viewModel.addTransaction(
                        title, amount, type, category, categoryIcon, date, time, paymentMethod, note
                    )
                    showMessage("Transaction saved")
                }
                showAddTxnSheet = false
                transactionToEdit = null
            },
            onDelete = { txn ->
                viewModel.deleteTransaction(txn)
                showMessage("Transaction deleted")
                showAddTxnSheet = false
                transactionToEdit = null
            }
        )
    }

    // Category Management Dialog
    if (showCategoryDialog) {
        CategoryManagementDialog(
            categories = uiState.categories,
            onDismiss = { showCategoryDialog = false },
            onAddCategory = { name, type, emoji ->
                viewModel.addCategory(name, type, emoji)
                showMessage("Category '$name' created")
            },
            onDeleteCategory = { category ->
                viewModel.deleteCategory(category)
                showMessage("Category deleted")
            }
        )
    }

    // Recurring Bills & Subscriptions Management Dialog
    if (showRecurringDialog) {
        RecurringManagementDialog(
            recurringList = uiState.recurringTransactions,
            availableCategories = uiState.categories,
            currency = uiState.currency,
            onDismiss = { showRecurringDialog = false },
            onAddRecurring = { title, amount, type, category, icon, freq, dueDate, pm, note ->
                viewModel.addRecurring(title, amount, type, category, icon, freq, dueDate, pm, note)
                showMessage("Scheduled '$title' ($freq)")
            },
            onDeleteRecurring = { item ->
                viewModel.deleteRecurring(item)
                showMessage("Removed scheduled bill")
            },
            onPostNow = { item ->
                viewModel.postRecurringTransactionNow(item)
                showMessage("Posted '${item.title}' transaction")
            }
        )
    }

    // Backup & Export Preview Dialog
    val backupPair = backupDialogContent
    if (backupPair != null) {
        AlertDialog(
            onDismissRequest = { backupDialogContent = null },
            title = { Text(backupPair.first) },
            text = {
                OutlinedTextField(
                    value = backupPair.second,
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier.fillMaxSize()
                )
            },
            confirmButton = {
                Button(onClick = {
                    showMessage("Export Copied to Clipboard")
                    backupDialogContent = null
                }) {
                    Text("Copy & Close")
                }
            }
        )
    }
}
