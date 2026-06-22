package com.example.fxconverter.ui.converter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fxconverter.data.repository.RatesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * VIEWMODEL (the "VM" in MVVM) — Coroutines edition.
 * --------------------------------------------------
 * Responsibilities:
 *   - Hold and expose UI state (as an observable StateFlow).
 *   - Receive user "intents" (onAmountChanged, onConvertClicked, ...).
 *   - Run async work via the repository and translate results into new state.
 *
 * What it must NOT do: touch Android Views, Contexts, or Compose. Keeping it
 * framework-free is exactly what lets us unit-test it on the JVM with no
 * emulator (see ConverterViewModelTest).
 *
 * @HiltViewModel + @Inject constructor lets Hilt build this ViewModel and
 * supply the RatesRepository automatically. In Compose you then just call
 * `hiltViewModel()`.
 *
 * viewModelScope: a coroutine scope tied to this ViewModel's lifecycle. Any
 * coroutine launched in it is auto-cancelled when the ViewModel is cleared, so
 * you can't leak work after the screen is gone.
 */
@HiltViewModel
class ConverterViewModel @Inject constructor(
    private val repository: RatesRepository
) : ViewModel() {

    // Private mutable state — only the ViewModel can change it...
    private val _uiState = MutableStateFlow(ConverterUiState())
    // ...exposed read-only to the UI. This "backing property" pattern is idiomatic.
    val uiState: StateFlow<ConverterUiState> = _uiState.asStateFlow()

    fun onAmountChanged(value: String) {
        _uiState.update { it.copy(amountInput = value) }
    }

    fun onFromCurrencyChanged(code: String) {
        _uiState.update { it.copy(fromCurrency = code.uppercase()) }
    }

    fun onToCurrencyChanged(code: String) {
        _uiState.update { it.copy(toCurrency = code.uppercase()) }
    }

    fun onSwapCurrencies() {
        _uiState.update { it.copy(fromCurrency = it.toCurrency, toCurrency = it.fromCurrency) }
    }

    fun onConvertClicked() {
        val state = _uiState.value
        val amount = state.amountInput.toDoubleOrNull()
        if (amount == null) {
            _uiState.update { it.copy(errorMessage = "Enter a valid number") }
            return
        }

        // Launch the async conversion. Coroutines make this read top-to-bottom
        // even though the network call suspends.
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val result = repository.convert(state.fromCurrency, state.toCurrency, amount)
                _uiState.update { it.copy(isLoading = false, result = result) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = e.message ?: "Something went wrong")
                }
            }
        }
    }
}
