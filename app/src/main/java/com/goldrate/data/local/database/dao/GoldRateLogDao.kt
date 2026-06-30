package com.goldrate.data.local.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.goldrate.data.local.database.entity.GoldRateLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GoldRateLogDao {
    @Query("SELECT * FROM gold_rate_log ORDER BY savedAt DESC")
    fun observeAll(): Flow<List<GoldRateLogEntity>>

    @Insert
    suspend fun insert(entry: GoldRateLogEntity): Long

    @Delete
    suspend fun delete(entry: GoldRateLogEntity)
}
