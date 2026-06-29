package com.example.myapplication.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

data class TransactionCategory(
    val name: String,
    val icon: ImageVector
)

object Categories {
    val income = listOf(
        TransactionCategory("Salary", Icons.Default.Payments),
        TransactionCategory("Bonus", Icons.Default.Redeem),
        TransactionCategory("Business", Icons.Default.BusinessCenter),
        TransactionCategory("Investment", Icons.Default.TrendingUp),
        TransactionCategory("Gift", Icons.Default.CardGiftcard),
        TransactionCategory("Freelance", Icons.Default.Work),
        TransactionCategory("Refund", Icons.Default.Undo),
        TransactionCategory("Other", Icons.Default.Category)
    )

    val expense = listOf(
        TransactionCategory("Food", Icons.Default.Restaurant),
        TransactionCategory("Transport", Icons.Default.DirectionsCar),
        TransactionCategory("Shopping", Icons.Default.ShoppingCart),
        TransactionCategory("Bills", Icons.Default.ReceiptLong),
        TransactionCategory("Entertainment", Icons.Default.Movie),
        TransactionCategory("Health", Icons.Default.MedicalServices),
        TransactionCategory("Education", Icons.Default.School),
        TransactionCategory("Other", Icons.Default.Category)
    )

    fun getIconForCategory(name: String): ImageVector {
        val all = income + expense
        return all.find { it.name == name }?.icon ?: Icons.Default.Category
    }
}
