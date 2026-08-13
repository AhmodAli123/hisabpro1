package com.example.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val amount: Double,
    val type: String, // "EXPENSE" or "INCOME"
    val category: String,
    val categoryIcon: String,
    val date: String, // e.g. "2026-08-12"
    val time: String, // e.g. "14:30"
    val timestamp: Long,
    val paymentMethod: String,
    val note: String = "",
    val receiptUri: String? = null
)
