package com.example.fxconverter.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * DATA TRANSFER OBJECTS (DTOs)
 * ----------------------------
 * These mirror the EXACT JSON shape returned by the Frankfurter API
 * (https://api.frankfurter.dev). Moshi deserialises JSON into these.
 *
 * @JsonClass(generateAdapter = true) tells Moshi's codegen (run via KSP) to
 * generate a fast, reflection-free adapter at build time. The @Json annotation
 * maps a JSON field name to a Kotlin property name when they differ.
 *
 * Example response for GET /v1/latest?base=USD&symbols=EUR,GBP :
 * {
 *   "amount": 1.0,
 *   "base": "USD",
 *   "date": "2026-06-22",
 *   "rates": { "EUR": 0.92, "GBP": 0.79 }
 * }
 */
@JsonClass(generateAdapter = true)
data class LatestRatesDto(
    @Json(name = "amount") val amount: Double,
    @Json(name = "base") val base: String,
    @Json(name = "date") val date: String,
    @Json(name = "rates") val rates: Map<String, Double>
)
