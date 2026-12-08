package com.krivykh.animeapp.di

import com.krivykh.animeapp.presentation.anime_details.AnimeDetailsViewModel
import com.krivykh.animeapp.presentation.anime_list.AnimeListViewModel
import com.krivykh.animeapp.presentation.favorites.FavoritesViewModel
import com.krivykh.animeapp.presentation.navigation.MainViewModel
import com.krivykh.animeapp.presentation.settings.SettingsViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val presentationModule = module {
    viewModelOf(::MainViewModel)
    viewModelOf(::AnimeListViewModel)
    viewModelOf(::AnimeDetailsViewModel)
    viewModelOf(::FavoritesViewModel)
    viewModelOf(::SettingsViewModel)
}