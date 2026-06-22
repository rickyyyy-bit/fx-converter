package com.example.fxconverter.ui.converter

import com.example.fxconverter.domain.model.ConversionResult

/**
 * UI STATE
 * --------
 * A single immutable data class describing EVERYTHING the converter screen
 * needs to render itself. This is the heart of "unidirectional data flow":
 *
 *   - The ViewModel owns one StateFlow<ConverterUiState>.
 *   - The UI is a pure function of that state: same state -> same pixels.
 *   - The UI never holds its own mutable copies of this data.
 *
 * To change the screen, you emit a NEW state object (state = state.copy(...)),
 * never mutate fields in place. This makes behaviour predictable and easy to
 * test — a test just asserts on the emitted state.
 */
data class ConverterUiState(
    val amountInput: String = "1.0",
    val fromCurrency: String = "USD",
    val toCurrency: String = "EUR",
    val isLoading: Boolean = false,
    val result: ConversionResult? = null,
    val errorMessage: String? = null
)
