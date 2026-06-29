package com.example.myapplication.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val merchant: String = "",
    val amount: Double,
    val category: String,
    val date: Long,
    val notes: String = "",
    val isExpense: Boolean = true
)
