package com.example.fxconverter.data.repository

import com.example.fxconverter.domain.model.ConversionResult
import com.example.fxconverter.domain.model.ExchangeRate
import io.reactivex.rxjava3.core.Single

/**
 * REPOSITORY INTERFACE
 * --------------------
 * The repository is the single gateway to data for the rest of the app. The
 * ViewModels depend on THIS INTERFACE, never on Retrofit directly.
 *
 * Why an interface?
 *  - It decouples the UI from where data comes from (network now, maybe a cache
 *    or database later). You could swap the implementation without touching
 *    ViewModels.
 *  - It makes testing trivial: in unit tests we provide a FAKE implementation
 *    of this interface, so tests run fast and offline with no real network.
 *    (See app/src/test/.../fake/FakeRatesRepository.kt)
 *
 * This is "depend on abstractions, not concretions" — the D in SOLID, and the
 * thing that makes TDD comfortable.
 */
interface RatesRepository {

    /** Coroutines: fetch all rates for a base currency. */
    suspend fun getRates(base: String): List<ExchangeRate>

    /** Coroutines: convert an amount between two currencies. */
    suspend fun convert(from: String, to: String, amount: Double): ConversionResult

    /** RxJava: same as getRates, but reactive (used by the ticker screen). */
    fun getRatesRx(base: String): Single<List<ExchangeRate>>
}
