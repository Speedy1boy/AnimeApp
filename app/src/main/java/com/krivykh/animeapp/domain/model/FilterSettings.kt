package com.krivykh.animeapp.domain.model

data class FilterSettings(
    val searchQuery: String = "",
    val status: String = DEFAULT_STATUS
) {
    val hasActiveFilters: Boolean
        get() = searchQuery.isNotBlank() || status != DEFAULT_STATUS

    companion object {
        const val DEFAULT_STATUS = "All"
    }
}