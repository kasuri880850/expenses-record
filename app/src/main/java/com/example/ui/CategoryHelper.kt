package com.example.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class CategoryDef(
    val name: String,
    val icon: ImageVector,
    val color: Color,
    val isIncome: Boolean
)

object CategoryHelper {
    val expenseCategories = listOf(
        CategoryDef("Food & Dining", Icons.Rounded.Restaurant, Color(0xFFFFA000), false),      // Warm golden
        CategoryDef("Shopping", Icons.Rounded.ShoppingBag, Color(0xFFE91E63), false),          // Bright magenta
        CategoryDef("Transportation", Icons.Rounded.DirectionsCar, Color(0xFF0288D1), false),  // Ocean blue
        CategoryDef("Entertainment", Icons.Rounded.TheaterComedy, Color(0xFF9C27B0), false),   // Vivid violet
        CategoryDef("Utilities & Bills", Icons.Rounded.ReceiptLong, Color(0xFF607D8B), false),  // Cool slate
        CategoryDef("Health & Medical", Icons.Rounded.MedicalServices, Color(0xFFD32F2F), false),// Medical red
        CategoryDef("Travel", Icons.Rounded.Flight, Color(0xFF2E7D32), false),                 // Forest green
        CategoryDef("Education", Icons.Rounded.MenuBook, Color(0xFF3F51B5), false),             // Royal blue
        CategoryDef("Other Expense", Icons.Rounded.Category, Color(0xFF795548), false)          // Warm brown
    )

    val incomeCategories = listOf(
        CategoryDef("Salary", Icons.Rounded.Work, Color(0xFF43A047), true),                    // Bright green
        CategoryDef("Freelance / Business", Icons.Rounded.Storefront, Color(0xFF00897B), true), // Deep teal
        CategoryDef("Investment", Icons.Rounded.TrendingUp, Color(0xFF00ACC1), true),          // Ocean cyan
        CategoryDef("Gifts", Icons.Rounded.CardGiftcard, Color(0xFFFDD835), true),             // Sunny yellow
        CategoryDef("Other Income", Icons.Rounded.AttachMoney, Color(0xFF8E24AA), true)          // Deep purple
    )

    val allCategories = expenseCategories + incomeCategories

    fun getIconForCategory(name: String): ImageVector {
        return allCategories.firstOrNull { it.name.equals(name, ignoreCase = true) }?.icon
            ?: Icons.Rounded.Category
    }

    fun getColorForCategory(name: String): Color {
        return allCategories.firstOrNull { it.name.equals(name, ignoreCase = true) }?.color
            ?: Color(0xFF757575)
    }
}
