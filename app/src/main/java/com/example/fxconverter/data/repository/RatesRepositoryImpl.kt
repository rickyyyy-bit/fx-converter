package com.example.fxconverter.data.repository

import com.example.fxconverter.data.remote.FrankfurterApi
import com.example.fxconverter.data.remote.dto.LatestRatesDto
import com.example.fxconverter.domain.model.ConversionResult
import com.example.fxconverter.domain.model.ExchangeRate
import io.reactivex.rxjava3.core.Single
import javax.inject.Inject

/**
 * REPOSITORY IMPLEMENTATION
 * -------------------------
 * The concrete repository. Its job:
 *   1. Call the network (via the Retrofit API).
 *   2. Map network DTOs -> clean domain models.
 *   3. Apply any small business logic (here: sorting, computing a conversion).
 *
 * @Inject constructor(...) tells Hilt how to BUILD this class: "to make a
 * RatesRepositoryImpl, give it a FrankfurterApi". Hilt already knows how to
 * build a FrankfurterApi (see NetworkModule), so it can construct the whole
 * graph automatically.
 */
class RatesRepositoryImpl @Inject constructor(
    private val api: FrankfurterApi
) : RatesRepository {

    override suspend fun getRates(base: String): List<ExchangeRate> {
        val dto = api.getLatestRates(base = base)
        return dto.toExchangeRates()
    }

    override suspend fun convert(from: String, to: String, amount: Double): ConversionResult {
        // Ask the API for the `from -> to` rate only, then multiply.
        val dto = api.getLatestRates(base = from, symbols = to)
        val rate = dto.rates[to]
            ?: throw IllegalStateException("No rate returned for $to")
        return ConversionResult(
            from = from,
            to = to,
            amount = amount,
            converted = amount * rate,
            rate = rate
        )
    }

    override fun getRatesRx(base: String): Single<List<ExchangeRate>> =
        api.getLatestRatesRx(base = base)
            .map { dto -> dto.toExchangeRates() } // transform on the Rx stream

    /** Private mapper keeps DTO->domain conversion in one place. */
    private fun LatestRatesDto.toExchangeRates(): List<ExchangeRate> =
        rates.map { (code, rate) -> ExchangeRate(currencyCode = code, rate = rate) }
            .sortedBy { it.currencyCode }
}
