package com.example.fxconverter

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application class annotated with @HiltAndroidApp.
 *
 * This single annotation is what kicks off Hilt's code generation. At build
 * time Hilt creates a dependency-injection container attached to the app's
 * lifecycle, plus the base classes that other Hilt entry points (Activities,
 * ViewModels, etc.) plug into. Without this, none of the @Inject / @HiltViewModel
 * wiring works.
 *
 * Don't forget to register it in AndroidManifest.xml via android:name=".FxApplication".
 */
@HiltAndroidApp
class FxApplication : Application()
