package com.example.fxconverter.util

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

/**
 * A JUnit rule that replaces the real Dispatchers.Main with a test dispatcher.
 *
 * Why needed: `viewModelScope` runs on Dispatchers.Main, which doesn't exist in
 * a plain JVM unit test (there's no Android main looper). This rule installs a
 * controllable TestDispatcher before each test and tears it down after, so the
 * ViewModel's coroutines can run deterministically.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    private val dispatcher: StandardTestDispatcher = StandardTestDispatcher()
) : TestWatcher() {
    override fun starting(description: Description) = Dispatchers.setMain(dispatcher)
    override fun finished(description: Description) = Dispatchers.resetMain()
}
