package com.krivykh.animeapp.data.repository

import com.krivykh.animeapp.data.local.FilterDataStore
import com.krivykh.animeapp.data.local.toDomain
import com.krivykh.animeapp.domain.model.FilterSettings
import com.krivykh.animeapp.domain.repository.FilterRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FilterRepositoryImpl(
    private val dataStore: FilterDataStore
) : FilterRepository {

    override val filterSettings: Flow<FilterSettings> =
        dataStore.preferencesFlow.map { it.toDomain() }

    override suspend fun saveFilterSettings(settings: FilterSettings) {
        dataStore.save(settings.searchQuery, settings.status)
    }
}