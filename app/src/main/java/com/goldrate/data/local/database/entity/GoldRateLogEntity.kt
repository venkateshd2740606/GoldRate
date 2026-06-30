package com.goldrate.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "gold_rate_log")
data class GoldRateLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val gold24kPerGram: Double,
    val gold22kPerGram: Double,
    val gold18kPerGram: Double,
    val silverPerGram: Double,
    val savedAt: Long,
    val note: String?
)
