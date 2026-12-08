package com.krivykh.animeapp.presentation.anime_list

import androidx.lifecycle.ViewModel
import com.krivykh.animeapp.domain.model.Anime
import com.krivykh.animeapp.domain.repository.FilterRepository
import com.krivykh.animeapp.domain.usecase.GetAnimeListUseCase
import com.krivykh.animeapp.presentation.common.launchSafely
import com.krivykh.animeapp.presentation.common.toUserMessage
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update

data class AnimeListUiState(
    val isLoading: Boolean = true,
    val animeList: List<Anime> = emptyList(),
    val errorMessage: String? = null
)

class AnimeListViewModel(
    private val getAnimeList: GetAnimeListUseCase,
    private val filterRepository: FilterRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AnimeListUiState())
    val uiState: StateFlow<AnimeListUiState> = _uiState.asStateFlow()

    init {
        observeFilters()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeFilters() = launchSafely(onError = ::showError) {
        filterRepository.filterSettings
            .distinctUntilChanged()
            .flatMapLatest { settings ->
                getAnimeList(settings.searchQuery, settings.status)
                    .onStart { _uiState.update { it.copy(isLoading = true, errorMessage = null) } }
                    .catch { showError(it) }
            }
            .collect { list ->
                _uiState.update { it.copy(isLoading = false, animeList = list) }
            }
    }

    private fun showError(error: Throwable) {
        _uiState.update { it.copy(isLoading = false, errorMessage = error.toUserMessage()) }
    }
}