package com.example.fxconverter.domain.model

/**
 * DOMAIN MODELS
 * -------------
 * These are plain Kotlin classes with zero Android / Retrofit / Compose
 * dependencies. They represent the concepts our app cares about, in a form
 * the UI and business logic want to use.
 *
 * Why separate them from the network DTOs (see data/remote/dto)? Because the
 * shape of the API response is the API's concern and can change at any time.
 * If the UI depended directly on DTOs, an API change would ripple through the
 * whole app. The repository maps DTO -> domain model, giving us one safe
 * place to absorb that change. This is the core idea behind a layered /
 * "clean" architecture.
 */

/** A single currency's rate relative to a base currency. */
data class ExchangeRate(
    val currencyCode: String, // e.g. "EUR"
    val rate: Double          // value of 1 base unit in this currency
)

/** The result of converting an amount from one currency to another. */
data class ConversionResult(
    val from: String,
    val to: String,
    val amount: Double,
    val converted: Double,
    val rate: Double
)
