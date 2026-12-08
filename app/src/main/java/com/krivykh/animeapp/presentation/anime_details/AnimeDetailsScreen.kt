package com.krivykh.animeapp.presentation.anime_details

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import coil.compose.AsyncImage
import com.krivykh.animeapp.domain.model.Anime
import com.krivykh.animeapp.presentation.common.displayEpisodes
import com.krivykh.animeapp.presentation.common.displayRating
import com.krivykh.animeapp.presentation.common.displayStatus
import com.krivykh.animeapp.presentation.common.displaySynopsis
import com.krivykh.animeapp.presentation.common.displayTitle
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimeDetailsScreen(
    onBackClick: () -> Unit,
    viewModel: AnimeDetailsViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val isFavorite by viewModel.isFavorite.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(uiState.anime?.displayTitle() ?: "Загрузка...") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    if (uiState.anime != null) {
                        IconButton(onClick = { viewModel.toggleFavorite() }) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "В избранное"
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                uiState.errorMessage != null -> {
                    Text(
                        text = uiState.errorMessage ?: "Ошибка",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                uiState.anime != null -> {
                    AnimeDetailsContent(anime = uiState.anime!!)
                }
            }
        }
    }
}

@Composable
fun AnimeDetailsContent(anime: Anime) {
    val scrollState = rememberScrollState()

    ConstraintLayout(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        val (poster, title, status, synopsisLabel, synopsis, info) = createRefs()

        AsyncImage(
            model = anime.posterImageUrl,
            contentDescription = anime.displayTitle(),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .width(140.dp)
                .height(200.dp)
                .constrainAs(poster) {
                    top.linkTo(parent.top)
                    start.linkTo(parent.start)
                }
        )

        Text(
            text = anime.displayTitle(),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.constrainAs(title) {
                top.linkTo(poster.top)
                start.linkTo(poster.end, margin = 16.dp)
                end.linkTo(parent.end)
                width = Dimension.fillToConstraints
            }
        )

        Text(
            text = "Статус: ${anime.displayStatus()}",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.constrainAs(status) {
                top.linkTo(title.bottom, margin = 8.dp)
                start.linkTo(title.start)
            }
        )

        Text(
            text = "Описание",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.constrainAs(synopsisLabel) {
                top.linkTo(poster.bottom, margin = 24.dp)
                start.linkTo(parent.start)
            }
        )

        Text(
            text = anime.displaySynopsis(),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.constrainAs(synopsis) {
                top.linkTo(synopsisLabel.bottom, margin = 8.dp)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                width = Dimension.fillToConstraints
            }
        )

        Text(
            text = "Эпизоды: ${anime.displayEpisodes()} | Рейтинг: ${anime.displayRating()}",
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.constrainAs(info) {
                top.linkTo(synopsis.bottom, margin = 24.dp)
                start.linkTo(parent.start)
            }
        )
    }
}