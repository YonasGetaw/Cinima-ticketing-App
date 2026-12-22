package com.example.cinetix.presentation.main

import android.widget.Toast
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.cinetix.core.components.CineTixIconButton
import com.example.cinetix.core.components.PrimaryButton
import com.example.cinetix.core.components.RateMovieDialog
import com.example.cinetix.core.components.SecondaryButton
import com.example.cinetix.core.components.YouTubeTrailerDialog
import com.example.cinetix.core.datastore.UserPreferences
import com.example.cinetix.core.di.CineTixContainer
import com.example.cinetix.core.theme.extendedColors
import com.example.cinetix.core.utils.ErrorContext
import com.example.cinetix.core.utils.toUserFriendlyMessage
import com.example.cinetix.domain.model.Movie
import com.example.cinetix.domain.model.MovieReview
import com.example.cinetix.domain.model.TicketStatus
import kotlinx.coroutines.launch

@Composable
fun MovieDetailScreen(
    movie: Movie,
    onBookTicketsClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val extendedColors = MaterialTheme.extendedColors
    val coroutineScope = rememberCoroutineScope()
    val userPreferences = remember { UserPreferences(context.applicationContext) }

    val favoriteMovieIds by userPreferences.favoriteMovieIds.collectAsState(initial = emptySet())
    val isBookmarked = movie.id in favoriteMovieIds
    var showTrailerDialog by remember { mutableStateOf(false) }
    var showRateDialog by remember { mutableStateOf(false) }
    var reviews by remember { mutableStateOf<List<MovieReview>>(emptyList()) }

    val movieRepository = CineTixContainer.movieRepository
    val liveMovies by movieRepository.movies.collectAsStateWithLifecycle()
    val currentMovie = remember(liveMovies, movie) {
        liveMovies.firstOrNull { it.id == movie.id } ?: movie
    }
    val userTickets by movieRepository.userTickets.collectAsStateWithLifecycle()

    LaunchedEffect(currentMovie.id) {
        movieRepository.fetchMovieReviews(currentMovie.id).onSuccess { loaded ->
            reviews = loaded
        }
    }

    // Verified ticket buyer check: Only customers with a non-cancelled ticket for this movie can rate
    val matchingTicket = userTickets.firstOrNull { ticket ->
        ticket.status != TicketStatus.CANCELLED &&
            ticket.movieTitle.trim().equals(currentMovie.title.trim(), ignoreCase = true)
    }
    val hasPurchasedTicket = matchingTicket != null

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Header: Backdrop + Overlapping Poster
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
            ) {
                AsyncImage(
                    model = movie.backdropUrl,
                    contentDescription = movie.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.5f),
                                    Color.Transparent,
                                    MaterialTheme.colorScheme.background
                                )
                            )
                        )
                )

                // Top Actions
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CineTixIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        onClick = onBackClick,
                        contentDescription = "Back"
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!currentMovie.trailerUrl.isNullOrBlank()) {
                            CineTixIconButton(
                                icon = Icons.Default.PlayArrow,
                                onClick = { showTrailerDialog = true },
                                contentDescription = "Watch Trailer"
                            )
                        }
                        CineTixIconButton(
                            icon = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            onClick = {
                                val nextFavorite = !isBookmarked
                                coroutineScope.launch {
                                    userPreferences.toggleFavoriteMovie(movie.id)
                                    movieRepository.syncFavoriteMovie(movie.id, nextFavorite)
                                }
                            },
                            contentDescription = "Bookmark"
                        )
                    }
                }

                // Overlapping Poster & Title Card
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    Box(
                        modifier = Modifier
                            .width(110.dp)
                            .aspectRatio(2f / 3f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(extendedColors.surfaceSecondary)
                            .border(2.dp, MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                    ) {
                        AsyncImage(
                            model = movie.posterUrl,
                            contentDescription = movie.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(bottom = 4.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(extendedColors.surfaceSecondary)
                                    .border(1.dp, extendedColors.border, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "${movie.durationMinutes} min",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = extendedColors.goldPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${currentMovie.rating}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = extendedColors.goldPrimary
                                )
                            }

                            Text(
                                text = movie.language,
                                style = MaterialTheme.typography.bodySmall,
                                color = extendedColors.onSurfaceMuted
                            )
                        }

                        Text(
                            text = movie.title + (movie.titleAmharic?.let { " · $it" } ?: ""),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground
                        )

                        Text(
                            text = "${movie.genre} · ${movie.releaseYear}",
                            style = MaterialTheme.typography.bodySmall,
                            color = extendedColors.onSurfaceMuted
                        )
                    }
                }
            }

            // Synopsis
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Synopsis",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = movie.synopsis,
                    style = MaterialTheme.typography.bodyMedium,
                    color = extendedColors.onSurfaceMuted
                )
            }

            // Verified Buyer Movie Rating Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Movie Rating & Reviews",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = extendedColors.goldPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${currentMovie.rating} / 5.0",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = extendedColors.goldPrimary
                        )
                    }
                }

                if (hasPurchasedTicket) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(extendedColors.goldPrimary)
                            .clickable { showRateDialog = true }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "★ Rate & Review Movie (Verified Buyer)",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, extendedColors.border, RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = extendedColors.onSurfaceMuted,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Book a ticket for this movie to submit a verified rating.",
                            style = MaterialTheme.typography.bodySmall,
                            color = extendedColors.onSurfaceMuted
                        )
                    }
                }

                if (reviews.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        reviews.take(5).forEach { review ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                                    .border(1.dp, extendedColors.border, RoundedCornerShape(10.dp))
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = review.userName,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "★ ${review.rating}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = extendedColors.goldPrimary
                                    )
                                }
                                if (review.reviewText.isNotBlank()) {
                                    Text(
                                        text = review.reviewText,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = extendedColors.onSurfaceMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Metadata Grid Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, extendedColors.border, RoundedCornerShape(12.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Language", style = MaterialTheme.typography.labelSmall, color = extendedColors.onSurfaceMuted)
                        Text(movie.language, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Subtitles", style = MaterialTheme.typography.labelSmall, color = extendedColors.onSurfaceMuted)
                        Text(movie.subtitle?.takeIf { it.isNotBlank() } ?: "None", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Director", style = MaterialTheme.typography.labelSmall, color = extendedColors.onSurfaceMuted)
                        Text(movie.director.ifBlank { "—" }, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Production", style = MaterialTheme.typography.labelSmall, color = extendedColors.onSurfaceMuted)
                        Text(movie.production?.takeIf { it.isNotBlank() } ?: "—", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }

            if (movie.castMembers.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Cast",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        items(movie.castMembers) { member ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.width(76.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .background(extendedColors.surfaceSecondary)
                                        .border(1.dp, extendedColors.border, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (!member.imageUrl.isNullOrBlank()) {
                                        AsyncImage(
                                            model = member.imageUrl,
                                            contentDescription = member.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.matchParentSize()
                                        )
                                    } else {
                                        Text(
                                            text = member.name.take(1).uppercase(),
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = extendedColors.goldPrimary
                                        )
                                    }
                                }
                                Text(
                                    text = member.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            }

        }

        // Fixed Bottom CTA Bar (Book Tickets + Watch Trailer side-by-side)
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .border(1.dp, extendedColors.border)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!currentMovie.trailerUrl.isNullOrBlank()) {
                SecondaryButton(
                    text = "Watch Trailer",
                    icon = Icons.Default.PlayArrow,
                    onClick = { showTrailerDialog = true },
                    modifier = Modifier.weight(1f)
                )
            }
            PrimaryButton(
                text = "Book Tickets",
                onClick = onBookTicketsClick,
                modifier = Modifier.weight(1f)
            )
        }
    }

    // Trailer Dialog
    if (showTrailerDialog) {
        YouTubeTrailerDialog(
            movie = currentMovie,
            onDismiss = { showTrailerDialog = false }
        )
    }

    // Rate Movie Dialog
    if (showRateDialog && matchingTicket != null) {
        RateMovieDialog(
            movie = currentMovie,
            verifiedBookingRef = matchingTicket.bookingReference,
            onDismiss = { showRateDialog = false },
            onSubmitRating = { rating, comment ->
                coroutineScope.launch {
                    val result = movieRepository.submitMovieReview(
                        movieId = currentMovie.id,
                        rating = rating,
                        reviewText = comment,
                        bookingRef = matchingTicket.bookingReference
                    )
                    result.fold(
                        onSuccess = {
                            movieRepository.fetchMovieReviews(currentMovie.id).onSuccess { reviews = it }
                            Toast.makeText(context, "Rating submitted! Updated movie rating on Supabase.", Toast.LENGTH_SHORT).show()
                            showRateDialog = false
                        },
                        onFailure = { err ->
                            Toast.makeText(
                                context,
                                err.toUserFriendlyMessage(
                                    ErrorContext.BOOKING,
                                    "Unable to submit rating right now."
                                ),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    )
                }
            }
        )
    }
}
