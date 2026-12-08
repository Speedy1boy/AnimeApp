package com.krivykh.animeapp.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.krivykh.animeapp.data.local.ProfileDataStore
import com.krivykh.animeapp.domain.model.UserProfile
import com.krivykh.animeapp.profile.domain.ClassTime
import com.krivykh.animeapp.profile.domain.SaveProfileUseCase
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditProfileUiState(
    val isLoaded: Boolean = false,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val fullName: String = "",
    val jobTitle: String = "",
    val avatarUri: String = "",
    val resumeUrl: String = "",
    val classTime: String = "",
    val isTimeFocused: Boolean = false,
    val message: ProfileMessage? = null
) {
    val parsedTime: ClassTime?
        get() = ClassTime.parse(classTime)

    val canSave: Boolean
        get() = isLoaded && !isSaving && parsedTime != null

    val showTimeError: Boolean
        get() = isLoaded && parsedTime == null && (!isTimeFocused || !ClassTime.isPartiallyValid(classTime))
}

class EditProfileViewModel(
    private val dataStore: ProfileDataStore,
    private val saveProfile: SaveProfileUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditProfileUiState())
    val uiState: StateFlow<EditProfileUiState> = _uiState.asStateFlow()

    private val errorHandler = CoroutineExceptionHandler { _, _ ->
        _uiState.update { it.copy(isSaving = false, message = ProfileMessage.OperationFailed) }
    }

    init {
        loadProfile()
    }

    private fun loadProfile() = viewModelScope.launch(errorHandler) {
        val profile = dataStore.userProfileFlow.first()
        _uiState.update {
            it.copy(
                isLoaded = true,
                fullName = profile.fullName,
                jobTitle = profile.jobTitle,
                avatarUri = profile.avatarUri,
                resumeUrl = profile.resumeUrl,
                classTime = profile.favoriteClassTime
            )
        }
    }

    fun onFullNameChanged(value: String) = _uiState.update { it.copy(fullName = value) }

    fun onJobTitleChanged(value: String) = _uiState.update { it.copy(jobTitle = value) }

    fun onResumeUrlChanged(value: String) = _uiState.update { it.copy(resumeUrl = value) }

    fun onClassTimeChanged(value: String) = _uiState.update { it.copy(classTime = value) }

    fun onTimeFocusChanged(isFocused: Boolean) = _uiState.update { it.copy(isTimeFocused = isFocused) }

    fun onTimeSelected(hour: Int, minute: Int) =
        _uiState.update { it.copy(classTime = ClassTime(hour, minute).format()) }

    fun onAvatarSelected(uri: String) = _uiState.update { it.copy(avatarUri = uri) }

    fun onCameraPermissionDenied() =
        _uiState.update { it.copy(message = ProfileMessage.CameraPermissionDenied) }

    fun onMessageShown() = _uiState.update { it.copy(message = null) }

    fun onSaveClicked() {
        val state = _uiState.value
        val time = state.parsedTime ?: return
        if (!state.canSave) return

        viewModelScope.launch(errorHandler) {
            _uiState.update { it.copy(isSaving = true) }
            saveProfile(
                UserProfile(
                    fullName = state.fullName,
                    jobTitle = state.jobTitle,
                    avatarUri = state.avatarUri,
                    resumeUrl = state.resumeUrl,
                    favoriteClassTime = time.format()
                ),
                time
            )
            _uiState.update { it.copy(isSaving = false, isSaved = true) }
        }
    }
}
