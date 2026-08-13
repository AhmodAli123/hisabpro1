package com.example.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recurring_transactions")
data class RecurringTransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val amount: Double,
    val type: String, // "EXPENSE" or "INCOME"
    val category: String,
    val categoryIcon: String = "📦",
    val frequency: String = "Monthly", // "Monthly", "Weekly", "Yearly"
    val nextDueDate: String, // "YYYY-MM-DD"
    val paymentMethod: String = "Cash",
    val note: String = ""
)
