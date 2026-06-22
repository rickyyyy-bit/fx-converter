# FX Converter — a Revolut-stack learning project

A small but complete Android app (a currency converter + live-rates ticker)
built deliberately with **every technology on the Revolut Android Intern stack**
so you can read one cohesive codebase and see how the pieces fit together.

| Revolut stack item | Where it lives in this project |
|---|---|
| **Kotlin** | Everything is Kotlin |
| **Android SDK** | `MainActivity`, `AndroidManifest.xml`, `res/` |
| **Jetpack Compose** | `ui/converter/ConverterScreen.kt`, `ui/rates/RatesTickerScreen.kt`, `ui/theme/` |
| **MVVM architecture** | `ConverterViewModel` + `ConverterUiState` + `ConverterScreen` |
| **Coroutines** | `ConverterViewModel` (`viewModelScope`), suspend functions in the repo |
| **RxJava** | `ui/rates/RatesTickerViewModel.kt` (interval polling, switchMap, schedulers) |
| **Dagger (Hilt)** | `di/NetworkModule.kt`, `di/RepositoryModule.kt`, `@HiltViewModel`, `@Inject` |
| **Retrofit** | `data/remote/FrankfurterApi.kt`, configured in `NetworkModule` |
| **TDD** | `app/src/test/...` — ViewModel + repository unit tests |

The app talks to the free, no-API-key **Frankfurter** exchange-rate API
(`https://api.frankfurter.dev`).

## Architecture at a glance

```
        UI (Compose)            ViewModel (state + logic)      Data
  ┌────────────────────┐    ┌──────────────────────────┐   ┌──────────────────────┐
  │ ConverterScreen     │◀──▶│ ConverterViewModel        │──▶│ RatesRepository       │
  │ RatesTickerScreen   │    │ (Coroutines + StateFlow)  │   │  (interface)          │
  │                     │    │ RatesTickerViewModel      │   │   └ RatesRepositoryImpl │
  │ state flows DOWN,   │    │ (RxJava)                  │   │       └ FrankfurterApi  │
  │ events flow UP      │    │                           │   │           (Retrofit)    │
  └────────────────────┘    └──────────────────────────┘   └──────────────────────┘
            ▲                                                          │
            └───────────────── Hilt builds & injects everything ──────┘
```

The three layers only depend **inward** (UI → ViewModel → repository interface),
and concrete details (Retrofit, the network DTOs) sit at the edge. That's what
makes each layer independently testable.

## How to run it

1. Open the `fx-converter` folder in **Android Studio** (latest stable).
2. Let it sync Gradle. It may prompt to update the Android Gradle Plugin or
   dependency versions — that's fine, accept the suggestions.
3. Run on an emulator or device. Two tabs: **Convert** (Coroutines) and
   **Live rates** (RxJava).

> Note: this download doesn't include the Gradle wrapper JAR or binary scripts
> (`gradlew`). The simplest path is **File ▸ New ▸ Import Project** in Android
> Studio, or run `gradle wrapper` once if you have Gradle installed. Everything
> else (source, build scripts, version catalog) is here.

## How to run the tests (the TDD part)

```
./gradlew test
```

or right-click `app/src/test` in Android Studio ▸ *Run tests*. They're pure JVM
tests — no emulator needed — and finish in seconds.

## A suggested learning path

1. **Start at the data layer.** Read `FrankfurterApi` (Retrofit) → `RatesRepository`
   (interface) → `RatesRepositoryImpl` (mapping DTO → domain). Run
   `RatesRepositoryImplTest` and watch how MockWebServer fakes the network.
2. **Then the Coroutines ViewModel.** Read `ConverterViewModel` and
   `ConverterViewModelTest`. Try the TDD loop: add a failing test (e.g. "negative
   amounts are rejected"), watch it fail, then make it pass.
3. **Then the Compose UI.** See how `ConverterScreen` is just a function of
   state. Try adding a `@Preview`.
4. **Then DI.** Read `NetworkModule` / `RepositoryModule`. Trace how a
   `ConverterViewModel` gets its repository without anyone calling `new`.
5. **Finally RxJava.** Read `RatesTickerViewModel`. Note the `CompositeDisposable`
   + `onCleared()` — the manual lifecycle management that coroutines give you
   for free. This contrast is a great interview talking point.

## Good "next feature" exercises

- Add an offline cache with Room and have the repository serve cached rates first.
- Add a `kotlinx.serialization` converter instead of Moshi and compare.
- Replace the manual tab state with the Navigation-Compose library.
- Add instrumented Compose UI tests with `createComposeRule()`.
- Convert the RxJava ticker to a Coroutines `Flow` with `flow { while(true){...} }`
  and `flowOn` — then you'll really understand both models.
