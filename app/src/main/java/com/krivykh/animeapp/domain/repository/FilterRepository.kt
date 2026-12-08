package com.krivykh.animeapp.domain.repository

import com.krivykh.animeapp.domain.model.FilterSettings
import kotlinx.coroutines.flow.Flow

interface FilterRepository {
    val filterSettings: Flow<FilterSettings>
    suspend fun saveFilterSettings(settings: FilterSettings)
}