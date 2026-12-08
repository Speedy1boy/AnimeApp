package com.krivykh.animeapp.di

import androidx.room.Room
import com.chuckerteam.chucker.api.ChuckerInterceptor
import com.krivykh.animeapp.data.local.FilterDataStore
import com.krivykh.animeapp.data.local.room.AppDatabase
import com.krivykh.animeapp.data.remote.KitsuApi
import com.krivykh.animeapp.data.repository.AnimeRepositoryImpl
import com.krivykh.animeapp.data.repository.FilterRepositoryImpl
import com.krivykh.animeapp.domain.repository.AnimeRepository
import com.krivykh.animeapp.domain.repository.FilterRepository
import com.krivykh.animeapp.domain.usecase.GetAnimeDetailsUseCase
import com.krivykh.animeapp.domain.usecase.GetAnimeListUseCase
import okhttp3.OkHttpClient
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

private const val BASE_URL = "https://kitsu.app/api/edge/"
private const val DATABASE_NAME = "anime_database"

val networkModule = module {
    single {
        OkHttpClient.Builder()
            .addInterceptor(ChuckerInterceptor(androidContext()))
            .build()
    }
    single {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(get())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    single { get<Retrofit>().create(KitsuApi::class.java) }
}

val storageModule = module {
    single {
        Room.databaseBuilder(androidContext(), AppDatabase::class.java, DATABASE_NAME).build()
    }
    single { get<AppDatabase>().animeDao() }
    singleOf(::FilterDataStore)
}

val domainModule = module {
    singleOf(::AnimeRepositoryImpl) bind AnimeRepository::class
    singleOf(::FilterRepositoryImpl) bind FilterRepository::class
    factoryOf(::GetAnimeListUseCase)
    factoryOf(::GetAnimeDetailsUseCase)
}