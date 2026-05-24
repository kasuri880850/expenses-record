package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "budget_configs")
data class BudgetConfig(
    @PrimaryKey val id: Int = 1, // Store a single configuration instance
    val monthlyLimit: Double = 1000.0,
    val emailRecipient: String = "subhannkhann888@gmail.com",
    val currency: String = "$"
)
