package com.goldrate.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.goldrate.domain.engine.GoldRateEngine
import com.goldrate.domain.model.GoldRateSnapshot
import com.goldrate.domain.repository.GoldRateRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CalculatorUiState(
    val weight: String = "10",
    val unit: GoldRateEngine.WeightUnit = GoldRateEngine.WeightUnit.GRAMS,
    val purity: GoldRateEngine.GoldPurity = GoldRateEngine.GoldPurity.K22,
    val isSilver: Boolean = false
)

data class SettingsUiState(
    val gold24k: String = "",
    val gold22k: String = "",
    val gold18k: String = "",
    val silver: String = "",
    val error: String? = null,
    val saved: Boolean = false
)

@HiltViewModel
class GoldRateViewModel @Inject constructor(
    private val repository: GoldRateRepository
) : ViewModel() {

    val rates = repository.rates
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GoldRateEngine.defaultRates())

    val history: StateFlow<List<GoldRateSnapshot>> = repository.history
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _calculator = MutableStateFlow(CalculatorUiState())
    val calculator: StateFlow<CalculatorUiState> = _calculator.asStateFlow()

    val priceResult = combine(calculator, rates) { calc, metalRates ->
        val weight = calc.weight.toDoubleOrNull() ?: return@combine null
        if (weight <= 0) return@combine null
        if (calc.isSilver) {
            GoldRateEngine.silverPrice(weight, calc.unit, metalRates)
        } else {
            GoldRateEngine.calculatePrice(weight, calc.unit, calc.purity, metalRates)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val compareResult = combine(calculator, rates) { calc, metalRates ->
        if (calc.isSilver) return@combine null
        val weight = calc.weight.toDoubleOrNull() ?: return@combine null
        if (weight <= 0) return@combine null
        GoldRateEngine.compare24Kvs22K(weight, calc.unit, metalRates)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _settings = MutableStateFlow(SettingsUiState())
    val settings: StateFlow<SettingsUiState> = _settings.asStateFlow()

    init {
        viewModelScope.launch {
            rates.collect { r ->
                _settings.value = SettingsUiState(
                    gold24k = formatRate(r.gold24kPerGram),
                    gold22k = formatRate(r.gold22kPerGram),
                    gold18k = formatRate(r.gold18kPerGram),
                    silver = formatRate(r.silverPerGram)
                )
            }
        }
    }

    fun updateCalculator(transform: (CalculatorUiState) -> CalculatorUiState) {
        _calculator.value = transform(_calculator.value)
    }

    fun updateSettings(transform: (SettingsUiState) -> SettingsUiState) {
        _settings.value = transform(_settings.value).copy(error = null, saved = false)
    }

    fun saveRates() {
        val s = _settings.value
        val r24 = s.gold24k.toDoubleOrNull()
        val r22 = s.gold22k.toDoubleOrNull()
        val r18 = s.gold18k.toDoubleOrNull()
        val silver = s.silver.toDoubleOrNull()
        if (r24 == null || r22 == null || r18 == null || silver == null ||
            r24 <= 0 || r22 <= 0 || r18 <= 0 || silver <= 0
        ) {
            _settings.value = s.copy(error = "Enter valid positive rates")
            return
        }
        viewModelScope.launch {
            repository.updateRates(
                GoldRateEngine.MetalRates(r24, r22, r18, silver)
            )
            _settings.value = s.copy(saved = true, error = null)
        }
    }

    fun saveSnapshot(note: String? = null) {
        viewModelScope.launch { repository.saveSnapshot(note) }
    }

    fun deleteSnapshot(id: Long) {
        viewModelScope.launch { repository.deleteSnapshot(id) }
    }

    private fun formatRate(value: Double): String =
        if (value % 1.0 == 0.0) value.toLong().toString() else "%.2f".format(value)
}
