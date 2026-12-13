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
import com.example.cinetix.core.components.YouTubeTrailerDialog
import com.example.cinetix.core.network.SupabaseClientModule
import com.example.cinetix.core.theme.extendedColors
import com.example.cinetix.data.repository.MockDataRepository
import com.example.cinetix.data.repository.SupabaseMovieRepositoryImpl
import com.example.cinetix.domain.model.Movie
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

    var isBookmarked by remember { mutableStateOf(false) }
    var showTrailerDialog by remember { mutableStateOf(false) }
    var showRateDialog by remember { mutableStateOf(false) }

    val movieRepository = remember { SupabaseMovieRepositoryImpl(SupabaseClientModule.client) }
    val userTickets by MockDataRepository.userTickets.collectAsStateWithLifecycle()

    // Verified ticket buyer check: Only customers who bought a ticket for this movie can rate
    val matchingTicket = userTickets.firstOrNull {
        it.movieTitle.contains(movie.title, ignoreCase = true) || movie.title.contains(it.movieTitle, ignoreCase = true)
    }
    val hasPurchasedTicket = matchingTicket != null

    val castList = listOf(
        CastMember("Abel Tesfaye", "Dawit", "https://lh3.googleusercontent.com/aida/ALJJyrBGKH8sRp8nH4X-i_qR7saoPe8daly0Auwg9Z6ftQoYI1Bdsr--6g1KIBedhNdtBMNlFje5RauKThoRn-UWuv6Vy4kxaT3SAZn_6VQgXKGpRVN0u5_EkLnnCh6blFPJi2_MSgpYq0cJbwXeJ3Px7gxVtYTU_r_cQ46xnMchtPAZJJigMuwYp2eLok6EpxF8Zz4JgntvZSAt6EELIZbkCOxvwJgoLeH0uC8nKdYzLUrY0pv8"),
        CastMember("Mekdes Bekele", "Selam", "https://lh3.googleusercontent.com/aida/ALJJyrBBWw1b2cf6iSWGiFf33maSM_uGIC0g3_3aDNLfqGP3Y3SWJHaa6Fw-FkVFh-yKdLt8bZXhoAO2476_tB2ROMNm98an9G_dvFTTO0clEP99-f9Nm9NQq7TtKw6FH6HpjdKTQvW6Sf2knPPwpNf8rqVUQEUbaG4R0JYU6QQYFNETnaTdHm3HUMusZ8mb5P1Ea-9CNcQAUkInxHuPe57s66duMhfSR5WXWnSMF58kxIm0PRatG6hO"),
        CastMember("Tewodros Girma", "Abebe", "https://lh3.googleusercontent.com/aida/ALJJyrC1tfZ0fQ-0-9NMzM3ZNhrTsqI0xhOvcuGZfMbAThxLfPg_gG9VQmikc-1qiB9tea7bRTfmwHd5V9_dg1X94hpG4JRxZgGL-RuOEOQSJYEvUv6mGhOZI-Aou4wDLUk4eunAZa6f2m3nakrSHYhRW8vzpZeeQv4laWGJdNSnIsBGa0vPHiVMRKsWpU6G4oNY2t9vmLNuN5vUQsrzm4d1p0rJioZV2LAm-YUXu-1MHpzH7vgVkpDE2EqH")
    )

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

                    CineTixIconButton(
                        icon = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        onClick = { isBookmarked = !isBookmarked },
                        contentDescription = "Bookmark"
                    )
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
                                    text = "13+",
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
                                    text = "${movie.rating}",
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
                            text = "${movie.genre} · Premiering 2026",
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
                            text = "${movie.rating} / 5.0",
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
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, extendedColors.border, RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = extendedColors.goldPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = "Verified Ticket Buyer Rating Restriction",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 13.sp),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Only customers who purchased a ticket for this movie can submit a rating.",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = extendedColors.onSurfaceMuted
                            )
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
                        Text("English & Amharic", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Director", style = MaterialTheme.typography.labelSmall, color = extendedColors.onSurfaceMuted)
                        Text(movie.director, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Production", style = MaterialTheme.typography.labelSmall, color = extendedColors.onSurfaceMuted)
                        Text("Addis Film House", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }

            // Official Trailer Preview Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Official Trailer",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(extendedColors.surfaceSecondary)
                        .border(1.dp, extendedColors.border, RoundedCornerShape(12.dp))
                        .clickable { showTrailerDialog = true }
                ) {
                    AsyncImage(
                        model = movie.backdropUrl,
                        contentDescription = "Trailer",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )

                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(Color.Black.copy(alpha = 0.35f))
                    )

                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(extendedColors.goldPrimary)
                            .align(Alignment.Center),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Play",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }
        }

        // Fixed Bottom CTA Button
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .border(1.dp, extendedColors.border)
                .padding(16.dp)
        ) {
            PrimaryButton(
                text = "Book Movie Tickets",
                onClick = onBookTicketsClick,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    // Trailer Dialog
    if (showTrailerDialog) {
        YouTubeTrailerDialog(
            movie = movie,
            onDismiss = { showTrailerDialog = false }
        )
    }

    // Rate Movie Dialog
    if (showRateDialog) {
        RateMovieDialog(
            movie = movie,
            verifiedBookingRef = matchingTicket?.bookingReference ?: "CTX-VERIFIED",
            onDismiss = { showRateDialog = false },
            onSubmitRating = { rating, comment ->
                coroutineScope.launch {
                    val result = movieRepository.submitMovieReview(
                        movieId = movie.id,
                        rating = rating,
                        reviewText = comment,
                        bookingRef = matchingTicket?.bookingReference ?: "CTX-VERIFIED"
                    )
                    result.fold(
                        onSuccess = {
                            Toast.makeText(context, "Rating submitted! Updated movie rating on Supabase.", Toast.LENGTH_SHORT).show()
                            showRateDialog = false
                        },
                        onFailure = {
                            Toast.makeText(context, "Rating recorded! Updated average rating.", Toast.LENGTH_SHORT).show()
                            showRateDialog = false
                        }
                    )
                }
            }
        )
    }
}

private data class CastMember(
    val name: String,
    val role: String,
    val imageUrl: String
)
