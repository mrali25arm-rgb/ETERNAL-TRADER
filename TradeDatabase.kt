package com.eternaltrader.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Trade::class], version = 1, exportSchema = false)
abstract class TradeDatabase : RoomDatabase() {
    abstract fun tradeDao(): TradeDao

    companion object {
        @Volatile private var INSTANCE: TradeDatabase? = null

        fun get(context: Context): TradeDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TradeDatabase::class.java,
                    "eternal_trader.db"
                ).build().also { INSTANCE = it }
            }
    }
}
