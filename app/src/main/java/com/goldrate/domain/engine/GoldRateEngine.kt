package com.goldrate.domain.engine

object GoldRateEngine {
    const val TOLA_GRAMS = 11.66

    data class MetalRates(
        val gold24kPerGram: Double,
        val gold22kPerGram: Double,
        val gold18kPerGram: Double,
        val silverPerGram: Double
    )

    fun defaultRates(): MetalRates = MetalRates(
        gold24kPerGram = 7200.0,
        gold22kPerGram = 6600.0,
        gold18kPerGram = 5400.0,
        silverPerGram = 85.0
    )

    enum class WeightUnit(val label: String) {
        GRAMS("Grams"),
        TOLA("Tola")
    }

    enum class GoldPurity(val label: String) {
        K24("24K"),
        K22("22K"),
        K18("18K")
    }

    data class PriceResult(
        val weightGrams: Double,
        val ratePerGram: Double,
        val totalPrice: Double
    )

    data class CompareResult(
        val weightGrams: Double,
        val price24k: Double,
        val price22k: Double,
        val difference: Double
    )

    fun weightInGrams(weight: Double, unit: WeightUnit): Double = when (unit) {
        WeightUnit.GRAMS -> weight
        WeightUnit.TOLA -> weight * TOLA_GRAMS
    }

    fun ratePerGram(purity: GoldPurity, rates: MetalRates): Double = when (purity) {
        GoldPurity.K24 -> rates.gold24kPerGram
        GoldPurity.K22 -> rates.gold22kPerGram
        GoldPurity.K18 -> rates.gold18kPerGram
    }

    fun calculatePrice(
        weight: Double,
        unit: WeightUnit,
        purity: GoldPurity,
        rates: MetalRates
    ): PriceResult {
        val grams = weightInGrams(weight, unit)
        val rate = ratePerGram(purity, rates)
        return PriceResult(grams, rate, grams * rate)
    }

    fun silverPrice(weight: Double, unit: WeightUnit, rates: MetalRates): PriceResult {
        val grams = weightInGrams(weight, unit)
        return PriceResult(grams, rates.silverPerGram, grams * rates.silverPerGram)
    }

    fun compare24Kvs22K(weight: Double, unit: WeightUnit, rates: MetalRates): CompareResult {
        val grams = weightInGrams(weight, unit)
        val p24 = grams * rates.gold24kPerGram
        val p22 = grams * rates.gold22kPerGram
        return CompareResult(grams, p24, p22, p24 - p22)
    }
}
