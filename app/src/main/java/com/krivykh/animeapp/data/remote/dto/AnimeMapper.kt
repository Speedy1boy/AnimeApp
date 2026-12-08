package com.krivykh.animeapp.data.remote.dto

import com.krivykh.animeapp.domain.model.Anime

fun AnimeDataDto.toDomain(): Anime = Anime(
    id = id,
    title = attributes.title.orEmpty(),
    synopsis = attributes.synopsis.orEmpty(),
    posterImageUrl = attributes.posterImage?.original ?: attributes.posterImage?.small.orEmpty(),
    averageRating = attributes.averageRating.orEmpty(),
    episodeCount = attributes.episodeCount ?: 0,
    status = attributes.status.orEmpty()
)