package com.goldrate.domain.model

import com.goldrate.domain.engine.GoldRateEngine

data class GoldRateSnapshot(
    val id: Long = 0,
    val gold24kPerGram: Double,
    val gold22kPerGram: Double,
    val gold18kPerGram: Double,
    val silverPerGram: Double,
    val savedAt: Long,
    val note: String?
)

fun GoldRateEngine.MetalRates.toSnapshot(note: String? = null) = GoldRateSnapshot(
    gold24kPerGram = gold24kPerGram,
    gold22kPerGram = gold22kPerGram,
    gold18kPerGram = gold18kPerGram,
    silverPerGram = silverPerGram,
    savedAt = System.currentTimeMillis(),
    note = note
)
