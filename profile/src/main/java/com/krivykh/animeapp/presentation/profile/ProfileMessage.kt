package com.krivykh.animeapp.presentation.profile

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect

enum class ProfileMessage {
    EmptyResumeLink,
    DownloadStarted,
    DownloadFailed,
    PdfViewerNotFound,
    CameraPermissionDenied,
    OperationFailed
}

fun ProfileMessage.text(): String = when (this) {
    ProfileMessage.EmptyResumeLink -> "Ссылка на резюме пуста"
    ProfileMessage.DownloadStarted -> "Скачивание началось"
    ProfileMessage.DownloadFailed -> "Не удалось скачать резюме, проверьте ссылку и подключение"
    ProfileMessage.PdfViewerNotFound -> "Не найдено приложение для открытия PDF"
    ProfileMessage.CameraPermissionDenied -> "Нужен доступ к камере. Выберите фото из галереи или разрешите доступ в настройках"
    ProfileMessage.OperationFailed -> "Не удалось выполнить операцию, попробуйте ещё раз"
}

@Composable
fun ProfileMessageEffect(
    message: ProfileMessage?,
    snackbarHostState: SnackbarHostState,
    onShown: () -> Unit
) {
    LaunchedEffect(message) {
        if (message != null) {
            snackbarHostState.showSnackbar(message.text())
            onShown()
        }
    }
}
