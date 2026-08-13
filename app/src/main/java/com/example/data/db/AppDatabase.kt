package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.db.dao.BudgetDao
import com.example.data.db.dao.CategoryDao
import com.example.data.db.dao.PaymentMethodDao
import com.example.data.db.dao.RecurringTransactionDao
import com.example.data.db.dao.TransactionDao
import com.example.data.db.entity.BudgetEntity
import com.example.data.db.entity.CategoryBudgetEntity
import com.example.data.db.entity.CategoryEntity
import com.example.data.db.entity.PaymentMethodEntity
import com.example.data.db.entity.RecurringTransactionEntity
import com.example.data.db.entity.TransactionEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        TransactionEntity::class,
        CategoryEntity::class,
        PaymentMethodEntity::class,
        BudgetEntity::class,
        CategoryBudgetEntity::class,
        RecurringTransactionEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun transactionDao(): TransactionDao
    abstract fun categoryDao(): CategoryDao
    abstract fun paymentMethodDao(): PaymentMethodDao
    abstract fun budgetDao(): BudgetDao
    abstract fun recurringTransactionDao(): RecurringTransactionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "hisabpro_database"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(DatabaseCallback(context.applicationContext))
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(private val context: Context) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                CoroutineScope(Dispatchers.IO).launch {
                    val appDb = getDatabase(context)
                    seedDefaults(
                        appDb.categoryDao(),
                        appDb.paymentMethodDao(),
                        appDb.transactionDao(),
                        appDb.budgetDao(),
                        appDb.recurringTransactionDao()
                    )
                }
            }
        }

        private suspend fun seedDefaults(
            categoryDao: CategoryDao,
            paymentMethodDao: PaymentMethodDao,
            transactionDao: TransactionDao,
            budgetDao: BudgetDao,
            recurringDao: RecurringTransactionDao
        ) {
            val defaultCategories = listOf(
                CategoryEntity(name = "Food", type = "EXPENSE", iconEmoji = "🍔", colorHex = 0xFFFFD8E4, isDefault = true),
                CategoryEntity(name = "Grocery", type = "EXPENSE", iconEmoji = "🛒", colorHex = 0xFFFFF9C4, isDefault = true),
                CategoryEntity(name = "Restaurant", type = "EXPENSE", iconEmoji = "🍽️", colorHex = 0xFFFFCCBC, isDefault = true),
                CategoryEntity(name = "Transport", type = "EXPENSE", iconEmoji = "🚗", colorHex = 0xFFE1F5FE, isDefault = true),
                CategoryEntity(name = "Fuel", type = "EXPENSE", iconEmoji = "⛽", colorHex = 0xFFFFE0B2, isDefault = true),
                CategoryEntity(name = "Shopping", type = "EXPENSE", iconEmoji = "🛍️", colorHex = 0xFFF8BBD0, isDefault = true),
                CategoryEntity(name = "Rent", type = "EXPENSE", iconEmoji = "🏠", colorHex = 0xFFD1C4E9, isDefault = true),
                CategoryEntity(name = "Electricity", type = "EXPENSE", iconEmoji = "⚡", colorHex = 0xFFFFECB3, isDefault = true),
                CategoryEntity(name = "Entertainment", type = "EXPENSE", iconEmoji = "🎬", colorHex = 0xFFD7CCC8, isDefault = true),
                CategoryEntity(name = "Other", type = "EXPENSE", iconEmoji = "📦", colorHex = 0xFFCFD8DC, isDefault = true),
                CategoryEntity(name = "Salary", type = "INCOME", iconEmoji = "💼", colorHex = 0xFFC8E6C9, isDefault = true),
                CategoryEntity(name = "Freelance", type = "INCOME", iconEmoji = "💻", colorHex = 0xFFD1C4E9, isDefault = true)
            )

            categoryDao.insertCategories(defaultCategories)

            val defaultPaymentMethods = listOf(
                PaymentMethodEntity(name = "Cash", iconEmoji = "💵", isDefault = true),
                PaymentMethodEntity(name = "Bank", iconEmoji = "🏦", isDefault = true),
                PaymentMethodEntity(name = "Card", iconEmoji = "💳", isDefault = true),
                PaymentMethodEntity(name = "Mobile Payment", iconEmoji = "📱", isDefault = true)
            )

            paymentMethodDao.insertPaymentMethods(defaultPaymentMethods)

            budgetDao.setMonthlyBudget(BudgetEntity(monthKey = "GLOBAL", budgetAmount = 4000.0))
            budgetDao.setCategoryBudget(CategoryBudgetEntity("Food", 1000.0))
            budgetDao.setCategoryBudget(CategoryBudgetEntity("Transport", 500.0))

            // Seed recurring bill sample
            recurringDao.insertRecurring(
                RecurringTransactionEntity(
                    title = "Apartment Rent",
                    amount = 1500.0,
                    type = "EXPENSE",
                    category = "Rent",
                    categoryIcon = "🏠",
                    frequency = "Monthly",
                    nextDueDate = "2026-09-01",
                    paymentMethod = "Bank",
                    note = "Monthly home rent"
                )
            )

            val currentMs = System.currentTimeMillis()
            val sampleTxns = listOf(
                TransactionEntity(
                    title = "Al Baik Restaurant",
                    amount = 45.0,
                    type = "EXPENSE",
                    category = "Restaurant",
                    categoryIcon = "🍽️",
                    date = "2026-08-12",
                    time = "14:30",
                    timestamp = currentMs,
                    paymentMethod = "Cash",
                    note = "Lunch with friends"
                ),
                TransactionEntity(
                    title = "Salary Deposit",
                    amount = 5000.0,
                    type = "INCOME",
                    category = "Salary",
                    categoryIcon = "💼",
                    date = "2026-08-11",
                    time = "09:00",
                    timestamp = currentMs - 86400000L,
                    paymentMethod = "Bank",
                    note = "Monthly salary deposit"
                )
            )

            sampleTxns.forEach { transactionDao.insertTransaction(it) }
        }
    }
}
