package com.example.fxconverter

import app.cash.turbine.test
import com.example.fxconverter.fake.FakeRatesRepository
import com.example.fxconverter.ui.converter.ConverterViewModel
import com.example.fxconverter.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * TDD: unit tests for ConverterViewModel.
 * ---------------------------------------
 * These run on the JVM (no emulator). The "Arrange / Act / Assert" rhythm here
 * is exactly the TDD loop: you'd write one of these tests FIRST (it fails),
 * then write the ViewModel code to make it pass, then refactor.
 *
 * We use:
 *  - FakeRatesRepository: a stub so there's no real network.
 *  - MainDispatcherRule: makes viewModelScope coroutines runnable in a test.
 *  - Turbine (`.test { ... }`): a clean way to assert on each value a Flow emits.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ConverterViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val fakeRepo = FakeRatesRepository()
    private val viewModel = ConverterViewModel(fakeRepo)

    @Test
    fun `initial state has sensible defaults`() {
        val state = viewModel.uiState.value
        assertEquals("1.0", state.amountInput)
        assertEquals("USD", state.fromCurrency)
        assertEquals("EUR", state.toCurrency)
        assertNull(state.result)
    }

    @Test
    fun `convert produces a result with the expected value`() = runTest {
        // Arrange
        fakeRepo.rateToReturn = 0.92
        viewModel.onAmountChanged("10")

        // Act + Assert: observe the StateFlow as the conversion runs.
        viewModel.uiState.test {
            skipItems(1) // drop the current state captured on subscription
            viewModel.onConvertClicked()

            // First we expect a loading state...
            val loading = awaitItem()
            assertTrue(loading.isLoading)

            // ...then the final result state.
            val done = awaitItem()
            assertEquals(false, done.isLoading)
            assertNotNull(done.result)
            assertEquals(9.2, done.result!!.converted, 0.0001)
            assertEquals("USD", done.result!!.from)
            assertEquals("EUR", done.result!!.to)
        }
    }

    @Test
    fun `invalid amount sets an error and does not call the network`() {
        viewModel.onAmountChanged("not a number")
        viewModel.onConvertClicked()

        val state = viewModel.uiState.value
        assertEquals("Enter a valid number", state.errorMessage)
        assertNull(state.result)
    }

    @Test
    fun `repository failure surfaces an error message`() = runTest {
        fakeRepo.shouldThrow = true
        viewModel.onAmountChanged("5")

        viewModel.uiState.test {
            skipItems(1)
            viewModel.onConvertClicked()
            skipItems(1) // the loading state
            val errorState = awaitItem()
            assertEquals(false, errorState.isLoading)
            assertEquals("network down", errorState.errorMessage)
        }
    }

    @Test
    fun `swapping currencies exchanges from and to`() {
        viewModel.onSwapCurrencies()
        val state = viewModel.uiState.value
        assertEquals("EUR", state.fromCurrency)
        assertEquals("USD", state.toCurrency)
    }
}
