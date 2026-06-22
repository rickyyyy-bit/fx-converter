package com.example.fxconverter.ui.rates

import androidx.lifecycle.ViewModel
import com.example.fxconverter.data.repository.RatesRepository
import com.example.fxconverter.domain.model.ExchangeRate
import dagger.hilt.android.lifecycle.HiltViewModel
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers
import io.reactivex.rxjava3.core.Observable
import io.reactivex.rxjava3.disposables.CompositeDisposable
import io.reactivex.rxjava3.kotlin.addTo
import io.reactivex.rxjava3.schedulers.Schedulers
import io.reactivex.rxjava3.subjects.BehaviorSubject
import java.util.concurrent.TimeUnit
import javax.inject.Inject

/**
 * VIEWMODEL — RxJava edition (the "live rates ticker").
 * -----------------------------------------------------
 * This screen refreshes a base currency's rates on a timer, which is a natural
 * fit for RxJava's stream operators. It shows the idioms an interviewer expects
 * you to recognise:
 *
 *   - Observable.interval(...)  -> emits 0,1,2,... every N seconds (a clock).
 *   - switchMapSingle { ... }   -> for each tick, start a network Single and
 *                                  CANCEL any still-running previous one. This
 *                                  prevents overlapping/stale requests.
 *   - subscribeOn(Schedulers.io())          -> do work on a background thread.
 *   - observeOn(AndroidSchedulers.mainThread()) -> deliver results on the UI thread.
 *   - CompositeDisposable + onCleared()     -> RxJava has NO automatic lifecycle
 *                                  awareness, so YOU must dispose subscriptions
 *                                  or you leak. This is the big practical
 *                                  difference vs coroutines' viewModelScope.
 *
 * We model UI state as a BehaviorSubject (an observable that replays its latest
 * value to new subscribers) — the Rx analogue of StateFlow.
 */
@HiltViewModel
class RatesTickerViewModel @Inject constructor(
    private val repository: RatesRepository
) : ViewModel() {

    data class TickerState(
        val base: String = "USD",
        val rates: List<ExchangeRate> = emptyList(),
        val isLoading: Boolean = true,
        val error: String? = null
    )

    private val disposables = CompositeDisposable()
    private val baseSubject = BehaviorSubject.createDefault("USD")

    // Public stream the UI observes (read-only view).
    val state: BehaviorSubject<TickerState> = BehaviorSubject.createDefault(TickerState())

    init {
        start()
    }

    private fun start() {
        // Whenever the base changes, (re)start a 10s polling stream for it.
        baseSubject
            .distinctUntilChanged()
            .switchMap { base ->
                Observable.interval(0, 10, TimeUnit.SECONDS)
                    .switchMapSingle {
                        repository.getRatesRx(base)
                            .map<TickerState> { rates ->
                                TickerState(base = base, rates = rates, isLoading = false)
                            }
                            // If a poll fails, emit an error state instead of
                            // killing the whole stream.
                            .onErrorReturn { e ->
                                TickerState(base = base, isLoading = false, error = e.message)
                            }
                    }
            }
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(state::onNext)
            .addTo(disposables) // RxKotlin helper; same as disposables.add(...)
    }

    fun setBase(code: String) = baseSubject.onNext(code.uppercase())

    override fun onCleared() {
        // CRITICAL with RxJava: clear subscriptions so polling stops and we
        // don't leak the ViewModel. Forgetting this is the classic Rx bug.
        disposables.clear()
        super.onCleared()
    }
}
