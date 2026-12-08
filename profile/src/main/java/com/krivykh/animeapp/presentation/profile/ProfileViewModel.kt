package com.krivykh.animeapp.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.krivykh.animeapp.data.local.ProfileDataStore
import com.krivykh.animeapp.domain.model.UserProfile
import com.krivykh.animeapp.profile.domain.ReminderScheduler
import com.krivykh.animeapp.profile.domain.ResumeDownloader
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val profile: UserProfile = UserProfile(),
    val isDownloading: Boolean = false,
    val areNotificationsEnabled: Boolean = true,
    val message: ProfileMessage? = null,
    val resumeUri: String? = null
) {
    val showNotificationsHint: Boolean
        get() = profile.favoriteClassTime.isNotBlank() && !areNotificationsEnabled
}

class ProfileViewModel(
    dataStore: ProfileDataStore,
    private val reminderScheduler: ReminderScheduler,
    private val resumeDownloader: ResumeDownloader
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        ProfileUiState(areNotificationsEnabled = reminderScheduler.areNotificationsEnabled())
    )
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private val downloadErrorHandler = CoroutineExceptionHandler { _, _ ->
        _uiState.update { it.copy(isDownloading = false, message = ProfileMessage.DownloadFailed) }
    }

    init {
        dataStore.userProfileFlow
            .onEach { profile ->
                _uiState.update {
                    it.copy(
                        profile = profile,
                        areNotificationsEnabled = reminderScheduler.areNotificationsEnabled()
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    fun onDownloadResumeClick() {
        val state = _uiState.value
        if (state.isDownloading) return
        if (state.profile.resumeUrl.isBlank()) {
            _uiState.update { it.copy(message = ProfileMessage.EmptyResumeLink) }
            return
        }

        viewModelScope.launch(downloadErrorHandler) {
            _uiState.update { it.copy(isDownloading = true, message = ProfileMessage.DownloadStarted) }
            val uri = resumeDownloader.download(state.profile.resumeUrl)
            _uiState.update { it.copy(isDownloading = false, resumeUri = uri) }
        }
    }

    fun refreshNotificationStatus() {
        _uiState.update { it.copy(areNotificationsEnabled = reminderScheduler.areNotificationsEnabled()) }
    }

    fun onResumeOpened() {
        _uiState.update { it.copy(resumeUri = null) }
    }

    fun onPdfViewerMissing() {
        _uiState.update { it.copy(message = ProfileMessage.PdfViewerNotFound) }
    }

    fun onMessageShown() {
        _uiState.update { it.copy(message = null) }
    }
}
