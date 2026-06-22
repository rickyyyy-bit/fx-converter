package com.example.fxconverter.fake

import com.example.fxconverter.data.repository.RatesRepository
import com.example.fxconverter.domain.model.ConversionResult
import com.example.fxconverter.domain.model.ExchangeRate
import io.reactivex.rxjava3.core.Single

/**
 * A hand-written FAKE of RatesRepository for unit tests.
 *
 * Because the ViewModel depends on the RatesRepository *interface*, we can hand
 * it this fake instead of the real network-backed implementation. Tests then
 * run instantly, offline, and deterministically. We can also force an error to
 * test the unhappy path.
 *
 * This is the practical payoff of dependency injection + programming to an
 * interface: testability.
 */
class FakeRatesRepository : RatesRepository {

    var rateToReturn: Double = 0.9
    var shouldThrow: Boolean = false

    override suspend fun getRates(base: String): List<ExchangeRate> {
        if (shouldThrow) throw RuntimeException("network down")
        return listOf(ExchangeRate("EUR", rateToReturn))
    }

    override suspend fun convert(from: String, to: String, amount: Double): ConversionResult {
        if (shouldThrow) throw RuntimeException("network down")
        return ConversionResult(
            from = from,
            to = to,
            amount = amount,
            converted = amount * rateToReturn,
            rate = rateToReturn
        )
    }

    override fun getRatesRx(base: String): Single<List<ExchangeRate>> =
        if (shouldThrow) Single.error(RuntimeException("network down"))
        else Single.just(listOf(ExchangeRate("EUR", rateToReturn)))
}
