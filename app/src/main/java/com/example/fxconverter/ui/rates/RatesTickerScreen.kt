package com.example.fxconverter.ui.rates

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

/**
 * Bridging RxJava -> Compose.
 * ---------------------------
 * Compose understands its own `State`, not RxJava streams. So we SUBSCRIBE to
 * the ViewModel's Rx stream inside a DisposableEffect (which gives us a clean
 * place to dispose on the way out) and copy each emission into a Compose
 * mutableStateOf. Recomposition then happens automatically.
 *
 * (Coroutines have first-class Compose support via collectAsStateWithLifecycle,
 * which is one reason the rest of the app prefers them — but knowing how to
 * bridge Rx is useful in codebases that still use it heavily, like Revolut's.)
 */
@Composable
fun RatesTickerScreen(
    viewModel: RatesTickerViewModel = hiltViewModel()
) {
    var state by remember { mutableStateOf(viewModel.state.value!!) }

    DisposableEffect(viewModel) {
        val disposable = viewModel.state.subscribe { state = it }
        onDispose { disposable.dispose() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Live rates · base ${state.base}",
            style = MaterialTheme.typography.headlineSmall
        )
        Text(
            "Auto-refreshing every 10s",
            style = MaterialTheme.typography.bodySmall
        )

        if (state.isLoading) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.rates) { rate ->
                Column {
                    Text(
                        "${rate.currencyCode}   %.4f".format(rate.rate),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}
