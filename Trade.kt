package com.eternaltrader.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "trades")
data class Trade(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val time: String,
    val direction: String,
    val entry1: Double?,
    val entry2: Double?,
    val stopLoss: Double?,
    val takeProfit: Double?,
    val outcome: String,
    val pipResult: Double?,
    val confirmations: Int,
    val notes: String = ""
)
