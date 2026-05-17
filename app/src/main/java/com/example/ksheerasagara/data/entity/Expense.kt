package com.example.ksheerasagara.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class ExpenseCategory {
    FODDER, MEDICAL, LABOR, ELECTRICITY, OTHER
}

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: Long,
    val category: ExpenseCategory,
    val amount: Double,
    val description: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
