package com.example.data.db.dao

import androidx.room.*
import com.example.data.db.entity.BudgetEntity
import com.example.data.db.entity.CategoryBudgetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {
    @Query("SELECT * FROM monthly_budget WHERE monthKey = :monthKey LIMIT 1")
    fun getMonthlyBudgetFlow(monthKey: String): Flow<BudgetEntity?>

    @Query("SELECT * FROM monthly_budget WHERE monthKey = :monthKey LIMIT 1")
    suspend fun getMonthlyBudget(monthKey: String): BudgetEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setMonthlyBudget(budget: BudgetEntity)

    @Query("SELECT * FROM category_budgets")
    fun getAllCategoryBudgetsFlow(): Flow<List<CategoryBudgetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setCategoryBudget(categoryBudget: CategoryBudgetEntity)

    @Query("DELETE FROM category_budgets WHERE categoryName = :categoryName")
    suspend fun deleteCategoryBudget(categoryName: String)
}
