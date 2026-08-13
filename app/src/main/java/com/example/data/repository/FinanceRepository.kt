package com.example.data.repository

import com.example.data.db.AppDatabase
import com.example.data.db.entity.BudgetEntity
import com.example.data.db.entity.CategoryBudgetEntity
import com.example.data.db.entity.CategoryEntity
import com.example.data.db.entity.PaymentMethodEntity
import com.example.data.db.entity.RecurringTransactionEntity
import com.example.data.db.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

class FinanceRepository(private val database: AppDatabase) {

    val allTransactions: Flow<List<TransactionEntity>> =
        database.transactionDao().getAllTransactionsFlow()

    val allCategories: Flow<List<CategoryEntity>> =
        database.categoryDao().getAllCategoriesFlow()

    val activeCategories: Flow<List<CategoryEntity>> =
        database.categoryDao().getActiveCategoriesFlow()

    val allPaymentMethods: Flow<List<PaymentMethodEntity>> =
        database.paymentMethodDao().getAllPaymentMethodsFlow()

    val globalBudget: Flow<BudgetEntity?> =
        database.budgetDao().getMonthlyBudgetFlow("GLOBAL")

    val categoryBudgets: Flow<List<CategoryBudgetEntity>> =
        database.budgetDao().getAllCategoryBudgetsFlow()

    val allRecurring: Flow<List<RecurringTransactionEntity>> =
        database.recurringTransactionDao().getAllRecurringFlow()

    suspend fun insertTransaction(transaction: TransactionEntity): Long {
        return database.transactionDao().insertTransaction(transaction)
    }

    suspend fun updateTransaction(transaction: TransactionEntity) {
        database.transactionDao().updateTransaction(transaction)
    }

    suspend fun deleteTransaction(transaction: TransactionEntity) {
        database.transactionDao().deleteTransaction(transaction)
    }

    suspend fun insertCategory(category: CategoryEntity): Long {
        return database.categoryDao().insertCategory(category)
    }

    suspend fun deleteCategory(category: CategoryEntity) {
        database.categoryDao().deleteCategory(category)
    }

    suspend fun setMonthlyBudget(amount: Double) {
        database.budgetDao().setMonthlyBudget(BudgetEntity(monthKey = "GLOBAL", budgetAmount = amount))
    }

    suspend fun setCategoryBudget(categoryName: String, amount: Double) {
        database.budgetDao().setCategoryBudget(CategoryBudgetEntity(categoryName, amount))
    }

    suspend fun insertRecurring(item: RecurringTransactionEntity): Long {
        return database.recurringTransactionDao().insertRecurring(item)
    }

    suspend fun deleteRecurring(item: RecurringTransactionEntity) {
        database.recurringTransactionDao().deleteRecurring(item)
    }

    suspend fun restoreAllData(
        transactions: List<TransactionEntity>,
        categories: List<CategoryEntity>,
        paymentMethods: List<PaymentMethodEntity>,
        globalBudget: BudgetEntity?,
        categoryBudgets: List<CategoryBudgetEntity>
    ) {
        database.transactionDao().deleteAllTransactions()
        transactions.forEach { database.transactionDao().insertTransaction(it) }
        categories.forEach { database.categoryDao().insertCategory(it) }
        paymentMethods.forEach { database.paymentMethodDao().insertPaymentMethod(it) }
        globalBudget?.let { database.budgetDao().setMonthlyBudget(it) }
        categoryBudgets.forEach { database.budgetDao().setCategoryBudget(it) }
    }
}
