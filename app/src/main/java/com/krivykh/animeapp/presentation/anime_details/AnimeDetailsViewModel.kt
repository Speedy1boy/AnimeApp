package com.krivykh.animeapp.presentation.anime_details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.krivykh.animeapp.domain.model.Anime
import com.krivykh.animeapp.domain.repository.AnimeRepository
import com.krivykh.animeapp.domain.usecase.GetAnimeDetailsUseCase
import com.krivykh.animeapp.presentation.common.launchSafely
import com.krivykh.animeapp.presentation.common.toUserMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AnimeDetailsUiState(
    val isLoading: Boolean = true,
    val anime: Anime? = null,
    val errorMessage: String? = null
)

class AnimeDetailsViewModel(
    savedStateHandle: SavedStateHandle,
    private val getAnimeDetails: GetAnimeDetailsUseCase,
    private val repository: AnimeRepository
) : ViewModel() {

    private val animeId: String = checkNotNull(savedStateHandle["animeId"])

    private val _uiState = MutableStateFlow(AnimeDetailsUiState())
    val uiState: StateFlow<AnimeDetailsUiState> = _uiState.asStateFlow()

    val isFavorite: StateFlow<Boolean> = repository.isFavorite(animeId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = false
        )

    init {
        loadAnimeDetails()
    }

    private fun loadAnimeDetails() = launchSafely(onError = ::showError) {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        val anime = getAnimeDetails(animeId)
        _uiState.update { it.copy(isLoading = false, anime = anime) }
    }

    fun toggleFavorite() {
        val anime = _uiState.value.anime ?: return
        viewModelScope.launch {
            if (isFavorite.value) {
                repository.removeFavorite(anime)
            } else {
                repository.addFavorite(anime)
            }
        }
    }

    private fun showError(error: Throwable) {
        _uiState.update { it.copy(isLoading = false, errorMessage = error.toUserMessage()) }
    }
}