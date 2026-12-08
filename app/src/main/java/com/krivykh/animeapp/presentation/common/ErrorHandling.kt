package com.krivykh.animeapp.presentation.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

fun Throwable.toUserMessage(): String = when (this) {
    is UnknownHostException -> "Нет подключения к интернету"
    is SocketTimeoutException -> "Сервер не отвечает, попробуйте позже"
    is HttpException -> "Ошибка сервера: ${code()}"
    is IOException -> "Ошибка сети, проверьте подключение"
    else -> "Что-то пошло не так"
}

fun ViewModel.launchSafely(
    onError: (Throwable) -> Unit,
    block: suspend CoroutineScope.() -> Unit
): Job = viewModelScope.launch(
    context = CoroutineExceptionHandler { _, throwable -> onError(throwable) },
    block = block
)