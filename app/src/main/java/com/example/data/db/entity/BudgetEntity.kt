package com.example.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "monthly_budget")
data class BudgetEntity(
    @PrimaryKey
    val monthKey: String,
    val budgetAmount: Double = 4000.0,
    val warningThresholdPercent: Int = 80
)

@Entity(tableName = "category_budgets")
data class CategoryBudgetEntity(
    @PrimaryKey
    val categoryName: String,
    val budgetAmount: Double = 0.0
)
