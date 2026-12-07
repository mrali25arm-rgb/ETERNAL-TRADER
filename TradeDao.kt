package com.eternaltrader.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.OnConflictStrategy
import kotlinx.coroutines.flow.Flow

@Dao
interface TradeDao {
    @Query("SELECT * FROM trades ORDER BY id DESC")
    fun observeAll(): Flow<List<Trade>>

    @Query("SELECT * FROM trades ORDER BY id ASC")
    suspend fun getAllForBackup(): List<Trade>

    @Insert
    suspend fun insert(trade: Trade)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(trades: List<Trade>)

    @Query("DELETE FROM trades")
    suspend fun clearAll()

    @Delete
    suspend fun delete(trade: Trade)

    @Query("SELECT COUNT(*) FROM trades")
    fun observeCount(): Flow<Int>

    @Query("SELECT COALESCE(SUM(pipResult), 0) FROM trades")
    fun observeNetPips(): Flow<Double>
}
