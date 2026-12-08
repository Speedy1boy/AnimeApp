package com.krivykh.animeapp.core.di

import com.krivykh.animeapp.data.local.ProfileDataStore
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val coreModule = module {
    singleOf(::ProfileDataStore)
}