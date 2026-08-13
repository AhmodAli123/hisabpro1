package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.backup.BackupDataPackage
import com.example.data.backup.BackupRestoreManager
import com.example.data.db.entity.BudgetEntity
import com.example.data.db.entity.CategoryBudgetEntity
import com.example.data.db.entity.CategoryEntity
import com.example.data.db.entity.PaymentMethodEntity
import com.example.data.db.entity.RecurringTransactionEntity
import com.example.data.db.entity.TransactionEntity
import com.example.data.repository.FinanceRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

data class FinanceUiState(
    val transactions: List<TransactionEntity> = emptyList(),
    val categories: List<CategoryEntity> = emptyList(),
    val paymentMethods: List<PaymentMethodEntity> = emptyList(),
    val categoryBudgets: List<CategoryBudgetEntity> = emptyList(),
    val recurringTransactions: List<RecurringTransactionEntity> = emptyList(),
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val currentBalance: Double = 0.0,
    val todayIncome: Double = 0.0,
    val todayExpense: Double = 0.0,
    val monthlyIncome: Double = 0.0,
    val monthlyExpense: Double = 0.0,
    val monthlyBudget: Double = 4000.0,
    val savingsRatePercent: Int = 0,
    val currency: String = "SAR",
    val pinCode: String = "",
    val isAppLocked: Boolean = false
)

private data class DataBundle(
    val txns: List<TransactionEntity>,
    val cats: List<CategoryEntity>,
    val methods: List<PaymentMethodEntity>,
    val budgetObj: BudgetEntity?,
    val catBudgets: List<CategoryBudgetEntity>
)

private data class SettingsBundle(
    val recurringList: List<RecurringTransactionEntity>,
    val curr: String,
    val pin: String,
    val locked: Boolean
)

class FinanceViewModel(private val repository: FinanceRepository) : ViewModel() {

    private val _currencyState = MutableStateFlow("SAR")
    private val _pinState = MutableStateFlow("")
    private val _isLocked = MutableStateFlow(false)

    private val _dataFlow = combine(
        repository.allTransactions,
        repository.activeCategories,
        repository.allPaymentMethods,
        repository.globalBudget,
        repository.categoryBudgets
    ) { txns, cats, methods, budgetObj, catBudgets ->
        DataBundle(txns, cats, methods, budgetObj, catBudgets)
    }

    private val _settingsFlow = combine(
        repository.allRecurring,
        _currencyState,
        _pinState,
        _isLocked
    ) { recurringList, curr, pin, locked ->
        SettingsBundle(recurringList, curr, pin, locked)
    }

    val uiState: StateFlow<FinanceUiState> = combine(
        _dataFlow,
        _settingsFlow
    ) { data, settings ->
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val currentMonthStr = SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Date())

        var totInc = 0.0
        var totExp = 0.0
        var tdInc = 0.0
        var tdExp = 0.0
        var mInc = 0.0
        var mExp = 0.0

        data.txns.forEach { item ->
            if (item.type == "INCOME") {
                totInc += item.amount
                if (item.date == todayStr) tdInc += item.amount
                if (item.date.startsWith(currentMonthStr)) mInc += item.amount
            } else {
                totExp += item.amount
                if (item.date == todayStr) tdExp += item.amount
                if (item.date.startsWith(currentMonthStr)) mExp += item.amount
            }
        }

        val netSavings = mInc - mExp
        val savingsPct = if (mInc > 0) ((netSavings / mInc) * 100).toInt().coerceIn(0, 100) else 0

        FinanceUiState(
            transactions = data.txns,
            categories = data.cats,
            paymentMethods = data.methods,
            categoryBudgets = data.catBudgets,
            recurringTransactions = settings.recurringList,
            totalIncome = totInc,
            totalExpense = totExp,
            currentBalance = totInc - totExp,
            todayIncome = tdInc,
            todayExpense = tdExp,
            monthlyIncome = mInc,
            monthlyExpense = mExp,
            monthlyBudget = data.budgetObj?.budgetAmount ?: 4000.0,
            savingsRatePercent = savingsPct,
            currency = settings.curr,
            pinCode = settings.pin,
            isAppLocked = settings.locked
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FinanceUiState()
    )

    fun addTransaction(
        title: String,
        amount: Double,
        type: String,
        category: String,
        categoryIcon: String,
        date: String,
        time: String,
        paymentMethod: String,
        note: String
    ) {
        viewModelScope.launch {
            val dateObj = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(date)
            val ts = dateObj?.time ?: System.currentTimeMillis()
            val txn = TransactionEntity(
                title = title,
                amount = amount,
                type = type,
                category = category,
                categoryIcon = categoryIcon,
                date = date,
                time = time,
                timestamp = ts,
                paymentMethod = paymentMethod,
                note = note
            )
            repository.insertTransaction(txn)
        }
    }

    fun updateTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.updateTransaction(transaction)
        }
    }

    fun deleteTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
        }
    }

    fun addCategory(name: String, type: String, iconEmoji: String) {
        viewModelScope.launch {
            val cat = CategoryEntity(
                name = name,
                type = type,
                iconEmoji = iconEmoji,
                isDefault = false
            )
            repository.insertCategory(cat)
        }
    }

    fun deleteCategory(category: CategoryEntity) {
        viewModelScope.launch {
            repository.deleteCategory(category)
        }
    }

    fun updateMonthlyBudget(newBudget: Double) {
        viewModelScope.launch {
            repository.setMonthlyBudget(newBudget)
        }
    }

    fun setCategoryBudget(categoryName: String, budgetAmount: Double) {
        viewModelScope.launch {
            repository.setCategoryBudget(categoryName, budgetAmount)
        }
    }

    fun addRecurring(
        title: String,
        amount: Double,
        type: String,
        category: String,
        categoryIcon: String,
        frequency: String,
        nextDueDate: String,
        paymentMethod: String,
        note: String
    ) {
        viewModelScope.launch {
            val item = RecurringTransactionEntity(
                title = title,
                amount = amount,
                type = type,
                category = category,
                categoryIcon = categoryIcon,
                frequency = frequency,
                nextDueDate = nextDueDate,
                paymentMethod = paymentMethod,
                note = note
            )
            repository.insertRecurring(item)
        }
    }

    fun deleteRecurring(item: RecurringTransactionEntity) {
        viewModelScope.launch {
            repository.deleteRecurring(item)
        }
    }

    fun postRecurringTransactionNow(item: RecurringTransactionEntity) {
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val nowTimeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        addTransaction(
            title = item.title,
            amount = item.amount,
            type = item.type,
            category = item.category,
            categoryIcon = item.categoryIcon,
            date = todayStr,
            time = nowTimeStr,
            paymentMethod = item.paymentMethod,
            note = "Posted from Recurring: ${item.note}"
        )
    }

    fun setCurrency(newCurrency: String) {
        _currencyState.value = newCurrency
    }

    fun setPinCode(pin: String) {
        _pinState.value = pin
        _isLocked.value = pin.isNotEmpty()
    }

    fun unlockApp() {
        _isLocked.value = false
    }

    fun generateBackupJson(): String {
        val state = uiState.value
        val pkg = BackupDataPackage(
            transactions = state.transactions,
            categories = state.categories,
            paymentMethods = state.paymentMethods,
            globalBudget = BudgetEntity("GLOBAL", state.monthlyBudget),
            categoryBudgets = state.categoryBudgets
        )
        return BackupRestoreManager.exportToJson(pkg)
    }

    fun restoreFromBackupJson(jsonString: String) {
        viewModelScope.launch {
            val pkg = BackupRestoreManager.importFromJson(jsonString)
            repository.restoreAllData(
                pkg.transactions,
                pkg.categories,
                pkg.paymentMethods,
                pkg.globalBudget,
                pkg.categoryBudgets
            )
        }
    }

    fun generateCsvReport(): String {
        return BackupRestoreManager.exportToCsv(uiState.value.transactions, uiState.value.currency)
    }
}

class FinanceViewModelFactory(private val repository: FinanceRepository) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FinanceViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FinanceViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
