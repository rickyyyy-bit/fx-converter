package com.example.fxconverter.di

import com.example.fxconverter.data.remote.FrankfurterApi
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.reactivex.rxjava3.schedulers.Schedulers
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.adapter.rxjava3.RxJava3CallAdapterFactory
import retrofit2.converter.moshi.MoshiConverterFactory
import javax.inject.Singleton

/**
 * HILT MODULE: how to build third-party objects we don't own.
 * ----------------------------------------------------------
 * Hilt can auto-construct OUR classes (the ones with @Inject constructors).
 * But it can't guess how to build a Retrofit or OkHttpClient — those come from
 * libraries and need configuration. A @Module with @Provides functions tells
 * Hilt the recipe.
 *
 * @InstallIn(SingletonComponent::class) -> these objects live as long as the
 * app and are shared everywhere.
 * @Singleton -> Hilt creates exactly ONE instance and reuses it (you don't
 * want a new OkHttp connection pool per screen).
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    private const val BASE_URL = "https://api.frankfurter.dev/"

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        // Logs every request/response to Logcat — invaluable while learning.
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        return OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()
    }

    @Provides
    @Singleton
    fun provideMoshi(): Moshi =
        Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient, moshi: Moshi): Retrofit =
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            // This call adapter is what lets endpoints return RxJava Single<T>.
            // We tell Rx to do network work on the IO scheduler by default.
            .addCallAdapterFactory(
                RxJava3CallAdapterFactory.createWithScheduler(Schedulers.io())
            )
            .build()

    @Provides
    @Singleton
    fun provideFrankfurterApi(retrofit: Retrofit): FrankfurterApi =
        retrofit.create(FrankfurterApi::class.java)
}
