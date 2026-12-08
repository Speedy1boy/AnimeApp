package com.krivykh.animeapp.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

data class FilterPreferences(
    val searchQuery: String?,
    val status: String?
)

class FilterDataStore(private val context: Context) {

    val preferencesFlow: Flow<FilterPreferences> = context.dataStore.data.map { preferences ->
        FilterPreferences(
            searchQuery = preferences[SEARCH_QUERY_KEY],
            status = preferences[STATUS_KEY]
        )
    }

    suspend fun save(searchQuery: String, status: String) {
        context.dataStore.edit { preferences ->
            preferences[SEARCH_QUERY_KEY] = searchQuery
            preferences[STATUS_KEY] = status
        }
    }

    private companion object {
        val SEARCH_QUERY_KEY = stringPreferencesKey("search_query")
        val STATUS_KEY = stringPreferencesKey("status")
    }
}