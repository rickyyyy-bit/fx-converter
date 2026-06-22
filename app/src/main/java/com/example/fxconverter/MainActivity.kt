package com.example.fxconverter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.fxconverter.ui.converter.ConverterScreen
import com.example.fxconverter.ui.rates.RatesTickerScreen
import com.example.fxconverter.ui.theme.FxConverterTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Single Activity that hosts all Compose UI.
 *
 * @AndroidEntryPoint marks this Activity as a Hilt injection target — it's what
 * lets the screens below resolve their @HiltViewModel ViewModels.
 *
 * We keep navigation deliberately tiny (a two-tab bottom bar with local state)
 * so the focus stays on the architecture rather than the Navigation library.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FxConverterTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppRoot()
                }
            }
        }
    }
}

@Composable
private fun AppRoot() {
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Text("⇄") },
                    label = { Text("Convert") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Text("≡") },
                    label = { Text("Live rates") }
                )
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when (selectedTab) {
                0 -> ConverterScreen()   // Coroutines path
                1 -> RatesTickerScreen() // RxJava path
            }
        }
    }
}
