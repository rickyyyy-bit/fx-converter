package com.example.fxconverter.data.remote

import com.example.fxconverter.data.remote.dto.LatestRatesDto
import io.reactivex.rxjava3.core.Single
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * RETROFIT API INTERFACE
 * ----------------------
 * You describe the HTTP API as a Kotlin interface; Retrofit generates the
 * implementation. Each annotated function = one endpoint.
 *
 * Notice we expose the SAME endpoint in two async flavours on purpose, to show
 * how Retrofit supports both of the async styles in Revolut's stack:
 *
 *   1. `suspend fun` -> integrates with Kotlin Coroutines. This is the modern
 *      default and what we use on the main converter screen.
 *
 *   2. `fun ...: Single<T>` -> returns an RxJava type. Enabled by adding the
 *      `retrofit2:adapter-rxjava3` call adapter (see NetworkModule). We use
 *      this to demonstrate RxJava on the "live rates ticker" screen.
 *
 * In a real codebase you'd usually pick one per call; having both here is
 * purely for learning.
 */
interface FrankfurterApi {

    /** Coroutines version: suspends until the response arrives. */
    @GET("v1/latest")
    suspend fun getLatestRates(
        @Query("base") base: String,
        @Query("symbols") symbols: String? = null
    ): LatestRatesDto

    /** RxJava version: returns a Single that emits the response once. */
    @GET("v1/latest")
    fun getLatestRatesRx(
        @Query("base") base: String,
        @Query("symbols") symbols: String? = null
    ): Single<LatestRatesDto>
}
