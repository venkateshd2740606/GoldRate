package com.goldrate.data.repository

import com.goldrate.data.local.GoldRatePreferencesStore
import com.goldrate.data.local.database.dao.GoldRateLogDao
import com.goldrate.data.local.database.entity.GoldRateLogEntity
import com.goldrate.domain.engine.GoldRateEngine
import com.goldrate.domain.model.GoldRateSnapshot
import com.goldrate.domain.model.toSnapshot
import com.goldrate.domain.repository.GoldRateRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GoldRateRepositoryImpl @Inject constructor(
    private val prefs: GoldRatePreferencesStore,
    private val logDao: GoldRateLogDao
) : GoldRateRepository {

    override val rates: Flow<GoldRateEngine.MetalRates> = prefs.rates

    override val history: Flow<List<GoldRateSnapshot>> =
        logDao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun updateRates(rates: GoldRateEngine.MetalRates) {
        prefs.updateRates(rates)
    }

    override suspend fun saveSnapshot(note: String?) {
        val current = prefs.rates.first()
        logDao.insert(current.toSnapshot(note).toEntity())
    }

    override suspend fun deleteSnapshot(id: Long) {
        logDao.observeAll().first()
            .find { it.id == id }
            ?.let { logDao.delete(it) }
    }

    private fun GoldRateLogEntity.toDomain() = GoldRateSnapshot(
        id = id,
        gold24kPerGram = gold24kPerGram,
        gold22kPerGram = gold22kPerGram,
        gold18kPerGram = gold18kPerGram,
        silverPerGram = silverPerGram,
        savedAt = savedAt,
        note = note
    )

    private fun GoldRateSnapshot.toEntity() = GoldRateLogEntity(
        id = id,
        gold24kPerGram = gold24kPerGram,
        gold22kPerGram = gold22kPerGram,
        gold18kPerGram = gold18kPerGram,
        silverPerGram = silverPerGram,
        savedAt = savedAt,
        note = note
    )
}
