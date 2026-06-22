package com.example.fxconverter.di

import com.example.fxconverter.data.repository.RatesRepository
import com.example.fxconverter.data.repository.RatesRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * HILT MODULE: binding an interface to its implementation.
 * --------------------------------------------------------
 * The ViewModels ask for a `RatesRepository` (the interface). Hilt needs to be
 * told which concrete class to hand over. @Binds does exactly that — far more
 * efficient than @Provides for this case because it generates no extra code,
 * it just maps the type.
 *
 * Note @Binds lives in an ABSTRACT class/function (no body). Because we have a
 * @Binds we can't also use `object`, so this is an `abstract class`.
 *
 * Want to swap in a fake/in-memory repo for a demo build? Change one line here.
 * The rest of the app doesn't notice — that's the payoff of the interface.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindRatesRepository(impl: RatesRepositoryImpl): RatesRepository
}
