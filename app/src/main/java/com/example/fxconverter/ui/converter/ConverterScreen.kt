package com.example.fxconverter.ui.converter

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * COMPOSE UI (the "View").
 * ------------------------
 * Declarative UI: instead of mutating widgets, you DESCRIBE what the screen
 * should look like for the current state. When state changes, Compose
 * "recomposes" — re-runs the relevant functions and updates only what changed.
 *
 * Key pattern — STATE HOISTING + unidirectional data flow:
 *   - `state` flows DOWN from the ViewModel into the composables.
 *   - user events flow UP via lambdas (viewModel::onConvertClicked, etc).
 * The composables themselves are stateless and therefore easy to preview/test.
 *
 * collectAsStateWithLifecycle() subscribes to the ViewModel's StateFlow and
 * automatically pauses collection when the screen isn't visible (saving work).
 */
@Composable
fun ConverterScreen(
    viewModel: ConverterViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ConverterContent(
        state = state,
        onAmountChange = viewModel::onAmountChanged,
        onFromChange = viewModel::onFromCurrencyChanged,
        onToChange = viewModel::onToCurrencyChanged,
        onSwap = viewModel::onSwapCurrencies,
        onConvert = viewModel::onConvertClicked
    )
}

/**
 * Stateless content. It knows nothing about ViewModels or Hilt — it just takes
 * state + callbacks. That makes it usable in @Preview and in UI tests with
 * hand-made state.
 */
@Composable
private fun ConverterContent(
    state: ConverterUiState,
    onAmountChange: (String) -> Unit,
    onFromChange: (String) -> Unit,
    onToChange: (String) -> Unit,
    onSwap: () -> Unit,
    onConvert: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Currency Converter", style = MaterialTheme.typography.headlineSmall)

        OutlinedTextField(
            value = state.amountInput,
            onValueChange = onAmountChange,
            label = { Text("Amount") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = state.fromCurrency,
                onValueChange = onFromChange,
                label = { Text("From") },
                modifier = Modifier.width(120.dp)
            )
            OutlinedButton(onClick = onSwap) { Text("⇄") }
            OutlinedTextField(
                value = state.toCurrency,
                onValueChange = onToChange,
                label = { Text("To") },
                modifier = Modifier.width(120.dp)
            )
        }

        Button(
            onClick = onConvert,
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Convert")
        }

        Spacer(Modifier.height(8.dp))

        when {
            state.isLoading -> CircularProgressIndicator()
            state.errorMessage != null -> Text(
                text = state.errorMessage,
                color = MaterialTheme.colorScheme.error
            )
            state.result != null -> ResultCard(state)
        }
    }
}

@Composable
private fun ResultCard(state: ConverterUiState) {
    val r = state.result ?: return
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "%.2f %s = %.2f %s".format(r.amount, r.from, r.converted, r.to),
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Rate: 1 %s = %.4f %s".format(r.from, r.rate, r.to),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
