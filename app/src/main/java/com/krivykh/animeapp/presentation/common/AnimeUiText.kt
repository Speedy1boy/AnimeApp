package com.krivykh.animeapp.presentation.common

import com.krivykh.animeapp.domain.model.Anime

fun Anime.displayTitle(): String = title.ifBlank { "Без названия" }

fun Anime.displaySynopsis(): String = synopsis.ifBlank { "Описание отсутствует" }

fun Anime.displayStatus(): String = status.ifBlank { "Неизвестно" }

fun Anime.displayRating(): String = averageRating
    .takeIf { it.isNotBlank() }
    ?.let { "$it / 100" }
    ?: "Нет оценки"

fun Anime.displayEpisodes(): String = episodeCount
    .takeIf { it > 0 }
    ?.toString()
    ?: "—"