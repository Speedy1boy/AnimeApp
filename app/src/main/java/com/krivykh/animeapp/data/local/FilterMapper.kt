package com.krivykh.animeapp.data.local

import com.krivykh.animeapp.domain.model.FilterSettings

fun FilterPreferences.toDomain(): FilterSettings = FilterSettings(
    searchQuery = searchQuery.orEmpty(),
    status = status ?: FilterSettings.DEFAULT_STATUS
)