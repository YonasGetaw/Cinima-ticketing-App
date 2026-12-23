package com.example.cinetix.presentation.main

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.cinetix.core.components.CineTixPullToRefreshBox
import com.example.cinetix.core.components.PrimaryButton
import com.example.cinetix.core.components.YouTubeTrailerDialog
import com.example.cinetix.core.theme.extendedColors
import com.example.cinetix.core.theme.l10n
import com.example.cinetix.domain.model.ComingSoonMovie
import com.example.cinetix.domain.model.Movie
import com.example.cinetix.domain.model.PopularCinema
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun HomeScreen(
    onMovieClick: (Movie) -> Unit,
    modifier: Modifier = Modifier,
    selectedLocation: String = "Addis Ababa, Ethiopia",
    viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory())
) {
    val extendedColors = MaterialTheme.extendedColors

    val liveMovies by viewModel.movies.collectAsStateWithLifecycle()
    val liveHeroSlides by viewModel.heroSlides.collectAsStateWithLifecycle()
    val liveComingSoon by viewModel.comingSoonMovies.collectAsStateWithLifecycle()
    val liveCinemas by viewModel.popularCinemas.collectAsStateWithLifecycle()
    val filteredCinemas = remember(liveCinemas, selectedLocation) {
        if (selectedLocation.isBlank() || selectedLocation.startsWith("Addis Ababa", ignoreCase = true)) {
            liveCinemas
        } else {
            liveCinemas.filter {
                it.location.contains(selectedLocation, ignoreCase = true) ||
                    it.name.contains(selectedLocation, ignoreCase = true)
            }.ifEmpty { liveCinemas }
        }
    }

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var showFilters by remember { mutableStateOf(false) }
    var selectedLanguage by remember { mutableStateOf("All") }
    var currentHeroIndex by remember { mutableIntStateOf(0) }
    var seeAllCategoryTitle by remember { mutableStateOf<String?>(null) }
    var showTrailerMovie by remember { mutableStateOf<Movie?>(null) }
    var isRefreshing by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    val categories = listOf("All", "Ethiopian Movies", "Hollywood", "Bollywood", "Action", "Drama", "Comedy")
    val languages = remember(liveMovies) {
        val dynamicLangs = liveMovies.map { it.language.trim() }.filter { it.isNotBlank() }.distinct()
        listOf("All") + if (dynamicLangs.isNotEmpty()) dynamicLangs else listOf("Amharic", "English")
    }

    val movies = remember(liveMovies, searchQuery, selectedCategory, selectedLanguage) {
        liveMovies.filter { movie ->
            val matchesCategory = when (selectedCategory) {
                "All" -> true
                "Ethiopian Movies" -> movie.category == "Ethiopian Movies" || movie.category == "Ethiopian"
                else -> movie.category.contains(selectedCategory, ignoreCase = true) || movie.genre.contains(selectedCategory, ignoreCase = true)
            }
            val matchesLanguage = selectedLanguage == "All" || movie.language.equals(selectedLanguage, ignoreCase = true)
            val matchesSearch = movie.title.contains(searchQuery, ignoreCase = true) ||
                    (movie.titleAmharic?.contains(searchQuery, ignoreCase = true) == true)
            matchesCategory && matchesLanguage && matchesSearch
        }
    }

    val heroSlides = if (liveHeroSlides.isNotEmpty()) liveHeroSlides else liveMovies.take(3)
    val currentHero = if (heroSlides.isNotEmpty()) heroSlides[currentHeroIndex % heroSlides.size] else null

    // Automatic 3-Second Auto-Scroll for Featured Hero Carousel
    LaunchedEffect(heroSlides) {
        while (isActive && heroSlides.isNotEmpty()) {
            delay(3000L)
            currentHeroIndex = (currentHeroIndex + 1) % heroSlides.size
        }
    }

    CineTixPullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = {
            if (!isRefreshing) {
                coroutineScope.launch {
                    isRefreshing = true
                    try {
                        viewModel.refreshSync()
                    } finally {
                        isRefreshing = false
                    }
                }
            }
        },
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
        // 1. Featured Hero Banner Carousel
        if (searchQuery.isEmpty() && currentHero != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(extendedColors.surfaceSecondary)
                    .border(1.dp, extendedColors.border, RoundedCornerShape(16.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 11f)
                ) {
                    AsyncImage(
                        model = currentHero.backdropUrl,
                        contentDescription = currentHero.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )

                    // Scrim gradient for contrast
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.5f),
                                        Color.Black.copy(alpha = 0.95f)
                                    )
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(extendedColors.goldPrimary)
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "Featured",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }

                            Text(
                                text = "${currentHero.genre} · ${currentHero.language} · ★ ${currentHero.rating}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }

                        Text(
                            text = currentHero.title + (currentHero.titleAmharic?.let { " · $it" } ?: ""),
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 24.sp
                            ),
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        // Action Buttons: Book Tickets & Watch Trailer
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(extendedColors.goldPrimary)
                                    .clickable { onMovieClick(currentHero) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = l10n("book_tickets"),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }

                            if (!currentHero.trailerUrl.isNullOrBlank()) {
                                Row(
                                    modifier = Modifier
                                        .height(44.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color.White.copy(alpha = 0.15f))
                                        .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                                        .clickable { showTrailerMovie = currentHero }
                                        .padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = null,
                                        tint = extendedColors.goldPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = l10n("watch_trailer"),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        // Carousel Dots
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            heroSlides.indices.forEach { index ->
                                val isSelected = index == currentHeroIndex
                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 3.dp)
                                        .size(
                                            width = if (isSelected) 20.dp else 6.dp,
                                            height = 6.dp
                                        )
                                        .clip(CircleShape)
                                        .background(if (isSelected) extendedColors.goldPrimary else Color.White.copy(alpha = 0.4f))
                                        .clickable { currentHeroIndex = index }
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Search Bar Section
        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, extendedColors.border, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = extendedColors.onSurfaceMuted,
                    modifier = Modifier.size(20.dp)
                )

                BasicTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.weight(1f),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(extendedColors.goldPrimary),
                    singleLine = true,
                    decorationBox = { innerTextField ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = l10n("search_placeholder"),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = extendedColors.onSurfaceMuted
                                )
                            }
                            innerTextField()
                        }
                    }
                )

                IconButton(
                    onClick = { showFilters = !showFilters },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = "Filter",
                        tint = if (showFilters || selectedLanguage != "All") extendedColors.goldPrimary else extendedColors.onSurfaceMuted
                    )
                }
            }
        }

        if (showFilters) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(languages) { lang ->
                    val isSelected = selectedLanguage == lang
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) extendedColors.goldPrimary else MaterialTheme.colorScheme.surface)
                            .border(
                                1.dp,
                                if (isSelected) extendedColors.goldPrimary else extendedColors.border,
                                RoundedCornerShape(16.dp)
                            )
                            .clickable { selectedLanguage = lang }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (lang == "All") "All Languages" else lang,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else extendedColors.onSurfaceMuted
                        )
                    }
                }
            }
        }

        // 3. Movie Categories Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { category ->
                val isSelected = selectedCategory == category
                val chipBg = if (isSelected) extendedColors.goldPrimary else MaterialTheme.colorScheme.surface
                val textColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else extendedColors.onSurfaceMuted

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(chipBg)
                        .border(1.dp, if (isSelected) extendedColors.goldPrimary else extendedColors.border, RoundedCornerShape(20.dp))
                        .clickable { selectedCategory = category }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = category,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = textColor
                    )
                }
            }
        }

        // 4. Now Showing Section
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = l10n("now_showing"),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )

                Text(
                    text = "See All",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = extendedColors.goldPrimary,
                    modifier = Modifier.clickable { seeAllCategoryTitle = "Now Showing" }
                )
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(movies) { movie ->
                    NowShowingMovieCard(
                        movie = movie,
                        onBookClick = { onMovieClick(movie) }
                    )
                }
            }
        }

        // 5. Coming Soon Section
        if (searchQuery.isEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = l10n("coming_soon"),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Text(
                        text = "See All",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = extendedColors.goldPrimary,
                        modifier = Modifier.clickable { seeAllCategoryTitle = "Coming Soon" }
                    )
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(liveComingSoon) { item ->
                        ComingSoonCard(item = item)
                    }
                }
            }
        }

        // 6. Popular Cinemas Section
        if (searchQuery.isEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = l10n("popular_cinemas"),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Text(
                        text = "See All",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = extendedColors.goldPrimary,
                        modifier = Modifier.clickable { seeAllCategoryTitle = "Popular Cinemas" }
                    )
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(filteredCinemas) { cinema ->
                        PopularCinemaCard(
                            cinema = cinema,
                            onClick = { seeAllCategoryTitle = "Popular Cinemas" }
                        )
                    }
                }
            }
        }
        }
    }

    // See All Dialog / Modal Overlay
    seeAllCategoryTitle?.let { title ->
        SeeAllMoviesDialog(
            title = title,
            liveMovies = liveMovies,
            liveComingSoon = liveComingSoon,
            liveCinemas = liveCinemas,
            onDismiss = { seeAllCategoryTitle = null },
            onMovieClick = { movie ->
                seeAllCategoryTitle = null
                onMovieClick(movie)
            }
        )
    }

    // Trailer Video Dialog
    showTrailerMovie?.let { movie ->
        YouTubeTrailerDialog(
            movie = movie,
            onDismiss = { showTrailerMovie = null }
        )
    }
}

@Composable
private fun NowShowingMovieCard(
    movie: Movie,
    onBookClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extendedColors = MaterialTheme.extendedColors

    Column(
        modifier = modifier
            .width(170.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, extendedColors.border, RoundedCornerShape(14.dp))
            .clickable(onClick = onBookClick)
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .clip(RoundedCornerShape(10.dp))
                .background(extendedColors.surfaceSecondary)
        ) {
            AsyncImage(
                model = movie.posterUrl,
                contentDescription = movie.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )

            // Rating Badge
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Black.copy(alpha = 0.85f))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = extendedColors.goldPrimary,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = String.format(Locale.US, "%.1f", movie.rating),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = movie.title + (movie.titleAmharic?.let { " · $it" } ?: ""),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = "${movie.genre} · ${movie.language}",
                style = MaterialTheme.typography.bodySmall,
                color = extendedColors.onSurfaceMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(extendedColors.goldPrimary)
                .clickable(onClick = onBookClick),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Book Now",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}

@Composable
private fun ComingSoonCard(
    item: ComingSoonMovie,
    modifier: Modifier = Modifier
) {
    val extendedColors = MaterialTheme.extendedColors

    Column(
        modifier = modifier
            .width(140.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, extendedColors.border, RoundedCornerShape(12.dp))
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .clip(RoundedCornerShape(8.dp))
                .background(extendedColors.surfaceSecondary)
        ) {
            AsyncImage(
                model = item.posterUrl,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
        }

        Text(
            text = item.title + (item.titleAmharic?.let { " · $it" } ?: ""),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 13.sp),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Text(
            text = item.openingDate,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = extendedColors.goldPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun PopularCinemaCard(
    cinema: PopularCinema,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val extendedColors = MaterialTheme.extendedColors

    Column(
        modifier = modifier
            .width(280.dp)
            .height(244.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, extendedColors.border, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(126.dp)
                .background(extendedColors.surfaceSecondary)
        ) {
            AsyncImage(
                model = cinema.imageUrl,
                contentDescription = cinema.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )

            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f))
                        )
                    )
            )

            if (cinema.startingPriceEtb > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.8f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "From ${cinema.startingPriceEtb.toInt()} ETB",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = extendedColors.goldPrimary,
                        maxLines = 1
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = cinema.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = cinema.location,
                    style = MaterialTheme.typography.bodySmall,
                    color = extendedColors.onSurfaceMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (cinema.showtimes.isEmpty()) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(extendedColors.surfaceSecondary)
                        .border(1.dp, extendedColors.border, RoundedCornerShape(6.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "Daily Showtimes",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                        color = extendedColors.onSurfaceMuted,
                        maxLines = 1
                    )
                }
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(cinema.showtimes.take(4)) { time ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(extendedColors.surfaceSecondary)
                                .border(1.dp, extendedColors.border, RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = time,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SeeAllMoviesDialog(
    title: String,
    liveMovies: List<Movie>,
    liveComingSoon: List<ComingSoonMovie>,
    liveCinemas: List<PopularCinema>,
    onDismiss: () -> Unit,
    onMovieClick: (Movie) -> Unit
) {
    val extendedColors = MaterialTheme.extendedColors
    var filterQuery by remember { mutableStateOf("") }

    val filteredMovies = remember(liveMovies, filterQuery) {
        liveMovies.filter {
            filterQuery.isBlank() ||
                    it.title.contains(filterQuery, ignoreCase = true) ||
                    (it.titleAmharic?.contains(filterQuery, ignoreCase = true) == true) ||
                    it.genre.contains(filterQuery, ignoreCase = true)
        }
    }

    val filteredComingSoon = remember(liveComingSoon, filterQuery) {
        liveComingSoon.filter {
            filterQuery.isBlank() ||
                    it.title.contains(filterQuery, ignoreCase = true) ||
                    (it.titleAmharic?.contains(filterQuery, ignoreCase = true) == true)
        }
    }

    val filteredCinemas = remember(liveCinemas, filterQuery) {
        liveCinemas.filter {
            filterQuery.isBlank() ||
                    it.name.contains(filterQuery, ignoreCase = true) ||
                    it.location.contains(filterQuery, ignoreCase = true)
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .height(620.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, extendedColors.border, RoundedCornerShape(20.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$title (${if (title == "Popular Cinemas") filteredCinemas.size else if (title == "Coming Soon") filteredComingSoon.size else filteredMovies.size})",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Search Bar inside See All
            OutlinedTextField(
                value = filterQuery,
                onValueChange = { filterQuery = it },
                placeholder = {
                    Text(
                        text = "Filter $title...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = extendedColors.onSurfaceMuted
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = extendedColors.goldPrimary
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = extendedColors.goldPrimary,
                    unfocusedBorderColor = extendedColors.border
                )
            )

            // Content Grid
            when (title) {
                "Popular Cinemas" -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(1),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredCinemas) { cinema ->
                            PopularCinemaCard(
                                cinema = cinema,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = onDismiss
                            )
                        }
                    }
                }
                "Coming Soon" -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredComingSoon) { item ->
                            ComingSoonCard(
                                item = item,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
                else -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredMovies) { movie ->
                            NowShowingMovieCard(
                                movie = movie,
                                onBookClick = { onMovieClick(movie) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}
