package com.example.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val type: String, // "EXPENSE", "INCOME", or "BOTH"
    val iconEmoji: String,
    val colorHex: Long = 0xFFEADDFF,
    val isDefault: Boolean = false,
    val isDisabled: Boolean = false
)
