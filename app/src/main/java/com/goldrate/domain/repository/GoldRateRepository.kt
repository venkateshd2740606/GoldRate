package com.goldrate.domain.repository

import com.goldrate.domain.engine.GoldRateEngine
import com.goldrate.domain.model.GoldRateSnapshot
import kotlinx.coroutines.flow.Flow

interface GoldRateRepository {
    val rates: Flow<GoldRateEngine.MetalRates>
    val history: Flow<List<GoldRateSnapshot>>

    suspend fun updateRates(rates: GoldRateEngine.MetalRates)
    suspend fun saveSnapshot(note: String? = null)
    suspend fun deleteSnapshot(id: Long)
}
