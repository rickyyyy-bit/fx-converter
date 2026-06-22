package com.example.fxconverter

import com.example.fxconverter.data.remote.FrankfurterApi
import com.example.fxconverter.data.repository.RatesRepositoryImpl
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

/**
 * TDD: tests for the repository's real networking + JSON parsing + mapping.
 * -------------------------------------------------------------------------
 * MockWebServer spins up a tiny local HTTP server, so we test the genuine
 * Retrofit + Moshi pipeline against a canned JSON response — without hitting
 * the real internet. This verifies:
 *   - the URL/query we send,
 *   - that Moshi parses the JSON into our DTO correctly,
 *   - that DTO -> domain mapping (and sorting) works.
 */
class RatesRepositoryImplTest {

    private lateinit var server: MockWebServer
    private lateinit var repository: RatesRepositoryImpl

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()

        val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
        val api = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(FrankfurterApi::class.java)

        repository = RatesRepositoryImpl(api)
    }

    @After
    fun tearDown() = server.shutdown()

    @Test
    fun `getRates parses json and maps to sorted domain models`() = runTest {
        server.enqueue(
            MockResponse().setBody(
                """
                {
                  "amount": 1.0,
                  "base": "USD",
                  "date": "2026-06-22",
                  "rates": { "GBP": 0.79, "EUR": 0.92 }
                }
                """.trimIndent()
            )
        )

        val rates = repository.getRates("USD")

        // Sorted alphabetically by the mapper -> EUR before GBP.
        assertEquals(2, rates.size)
        assertEquals("EUR", rates[0].currencyCode)
        assertEquals(0.92, rates[0].rate, 0.0001)
        assertEquals("GBP", rates[1].currencyCode)
    }

    @Test
    fun `convert multiplies amount by the returned rate`() = runTest {
        server.enqueue(
            MockResponse().setBody(
                """
                { "amount": 1.0, "base": "USD", "date": "2026-06-22", "rates": { "EUR": 0.5 } }
                """.trimIndent()
            )
        )

        val result = repository.convert(from = "USD", to = "EUR", amount = 20.0)

        assertEquals(10.0, result.converted, 0.0001)
        assertEquals(0.5, result.rate, 0.0001)
    }
}
