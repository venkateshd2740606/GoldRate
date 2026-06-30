package com.goldrate.data.local

import android.content.Context
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.goldrate.domain.engine.GoldRateEngine
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.goldRateDataStore by preferencesDataStore("gold_rate_prefs")

@Singleton
class GoldRatePreferencesStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val GOLD_24K = doublePreferencesKey("gold_24k")
        val GOLD_22K = doublePreferencesKey("gold_22k")
        val GOLD_18K = doublePreferencesKey("gold_18k")
        val SILVER = doublePreferencesKey("silver")
    }

    val rates: Flow<GoldRateEngine.MetalRates> = context.goldRateDataStore.data.map { prefs ->
        val defaults = GoldRateEngine.defaultRates()
        GoldRateEngine.MetalRates(
            gold24kPerGram = prefs[Keys.GOLD_24K] ?: defaults.gold24kPerGram,
            gold22kPerGram = prefs[Keys.GOLD_22K] ?: defaults.gold22kPerGram,
            gold18kPerGram = prefs[Keys.GOLD_18K] ?: defaults.gold18kPerGram,
            silverPerGram = prefs[Keys.SILVER] ?: defaults.silverPerGram
        )
    }

    suspend fun updateRates(rates: GoldRateEngine.MetalRates) {
        context.goldRateDataStore.edit { prefs ->
            prefs[Keys.GOLD_24K] = rates.gold24kPerGram
            prefs[Keys.GOLD_22K] = rates.gold22kPerGram
            prefs[Keys.GOLD_18K] = rates.gold18kPerGram
            prefs[Keys.SILVER] = rates.silverPerGram
        }
    }
}
