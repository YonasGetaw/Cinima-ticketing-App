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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.cinetix.core.components.CineTixIconButton
import com.example.cinetix.core.components.PrimaryButton
import com.example.cinetix.core.di.CineTixContainer
import com.example.cinetix.core.theme.extendedColors
import com.example.cinetix.domain.model.Cinema
import com.example.cinetix.domain.model.Movie
import com.example.cinetix.domain.model.Showtime
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private data class DateOption(
    val isoDate: String,
    val label: String
)

private fun buildDateOptions(movieShowtimes: List<Showtime>): List<DateOption> {
    val isoFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val labelFormat = SimpleDateFormat("EEE, MMM dd", Locale.US)

    val cal = Calendar.getInstance()
    val todayIso = isoFormat.format(cal.time)
    cal.add(Calendar.DAY_OF_YEAR, 1)
    val tomorrowIso = isoFormat.format(cal.time)

    val scheduledDates = movieShowtimes
        .map { it.date.trim() }
        .filter { it.isNotBlank() }
        .distinct()
        .sorted()

    val sourceDates = if (scheduledDates.isNotEmpty()) {
        scheduledDates
    } else {
        (0..3).map { offset ->
            val c = Calendar.getInstance()
            c.add(Calendar.DAY_OF_YEAR, offset)
            isoFormat.format(c.time)
        }
    }

    return sourceDates.map { rawDate ->
        val label = when (rawDate) {
            todayIso -> "Today"
            tomorrowIso -> "Tomorrow"
            else -> runCatching {
                val parsed = isoFormat.parse(rawDate)
                if (parsed != null) labelFormat.format(parsed) else rawDate
            }.getOrDefault(rawDate)
        }
        DateOption(isoDate = rawDate, label = label)
    }
}

@Composable
fun CinemaSelectionScreen(
    movie: Movie,
    onShowtimeSelected: (Cinema, Showtime) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extendedColors = MaterialTheme.extendedColors
    val movieRepository = CineTixContainer.movieRepository
    val liveCinemas by movieRepository.cinemas.collectAsStateWithLifecycle()
    val liveShowtimes by movieRepository.showtimes.collectAsStateWithLifecycle()
    val isRepoLoading by movieRepository.isLoading.collectAsStateWithLifecycle()

    LaunchedEffect(movie.id) {
        movieRepository.fetchHomeData()
    }

    val movieShowtimes = remember(liveShowtimes, movie.id) {
        liveShowtimes.filter { it.movieId == movie.id }
    }
    val dateOptions = remember(movieShowtimes) { buildDateOptions(movieShowtimes) }

    var selectedDate by remember(dateOptions) {
        mutableStateOf(dateOptions.firstOrNull()?.isoDate ?: "")
    }
    var selectedCinema by remember { mutableStateOf<Cinema?>(null) }
    var selectedShowtime by remember { mutableStateOf<Showtime?>(null) }

    val cinemasForDate = remember(liveCinemas, movieShowtimes, selectedDate) {
        liveCinemas.filter { cinema ->
            movieShowtimes.any { it.cinemaId == cinema.id && it.date == selectedDate }
        }
    }

    val displayedCinemas = remember(cinemasForDate, liveCinemas, movieShowtimes) {
        if (cinemasForDate.isNotEmpty()) {
            cinemasForDate
        } else {
            liveCinemas.filter { cinema ->
                movieShowtimes.any { it.cinemaId == cinema.id }
            }
        }
    }

    LaunchedEffect(displayedCinemas, selectedDate, movieShowtimes) {
        val currentId = selectedCinema?.id
        val currentHasSlots = currentId != null && movieShowtimes.any {
            it.cinemaId == currentId && it.date == selectedDate
        }
        if (!currentHasSlots) {
            selectedCinema = displayedCinemas.firstOrNull()
            selectedShowtime = null
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CineTixIconButton(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                onClick = onBackClick,
                contentDescription = "Back"
            )

            Text(
                text = "Select Cinema & Showtime",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.size(40.dp))
        }

        // Date Strip Picker
        if (movieShowtimes.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Date",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(dateOptions, key = { it.isoDate }) { option ->
                        val isSelected = selectedDate == option.isoDate
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) extendedColors.goldPrimary else MaterialTheme.colorScheme.surface)
                                .border(1.dp, if (isSelected) extendedColors.goldPrimary else extendedColors.border, RoundedCornerShape(12.dp))
                                .clickable {
                                    selectedDate = option.isoDate
                                    selectedShowtime = null
                                }
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = option.label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Cinemas List
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Available Cinemas",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )

            if (movieShowtimes.isEmpty() && !isRepoLoading) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, extendedColors.border, RoundedCornerShape(14.dp))
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "No showtimes scheduled yet",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${movie.title} has no active cinema showtimes configured yet. Schedule a showtime in CineTix Admin to enable seat booking.",
                        style = MaterialTheme.typography.bodySmall,
                        color = extendedColors.onSurfaceMuted
                    )
                }
            } else if (displayedCinemas.isEmpty() && !isRepoLoading) {
                Text(
                    text = "No cinemas available for this movie.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = extendedColors.onSurfaceMuted
                )
            }

            displayedCinemas.forEach { cinema ->
                val isSelected = selectedCinema?.id == cinema.id
                val cinemaShowtimes = remember(cinema.id, selectedDate, movieShowtimes) {
                    movieShowtimes
                        .filter { it.cinemaId == cinema.id && it.date == selectedDate }
                        .sortedBy { it.time }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(
                            1.dp,
                            if (isSelected) extendedColors.goldPrimary else extendedColors.border,
                            RoundedCornerShape(14.dp)
                        )
                        .clickable {
                            selectedCinema = cinema
                            selectedShowtime = null
                        }
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = extendedColors.goldPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = cinema.name,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${cinema.locationName} · ${cinema.address}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extendedColors.onSurfaceMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Showtimes for selected cinema
                    if (isSelected) {
                        Text(
                            text = "Select Time Slot",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = extendedColors.goldPrimary
                        )

                        if (cinemaShowtimes.isEmpty()) {
                            Text(
                                text = "No showtimes scheduled for ${movie.title} on this date.",
                                style = MaterialTheme.typography.bodySmall,
                                color = extendedColors.onSurfaceMuted
                            )
                        } else {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                contentPadding = PaddingValues(vertical = 4.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(cinemaShowtimes, key = { it.id }) { st ->
                                    val isStSelected = selectedShowtime?.id == st.id
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (isStSelected) extendedColors.goldPrimary else extendedColors.surfaceSecondary)
                                            .border(
                                                1.dp,
                                                if (isStSelected) extendedColors.goldPrimary else extendedColors.border,
                                                RoundedCornerShape(8.dp)
                                            )
                                            .clickable { selectedShowtime = st }
                                            .padding(horizontal = 14.dp, vertical = 10.dp)
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = st.time,
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = if (isStSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1
                                            )
                                            Text(
                                                text = "${st.hallName} • ${st.format} • ${st.ticketPriceEtb.toInt()} ETB",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isStSelected) MaterialTheme.colorScheme.onPrimary else extendedColors.onSurfaceMuted,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Action Button
        PrimaryButton(
            text = if (selectedShowtime != null) "Proceed to Seat Selection" else "Select a Showtime Slot",
            enabled = selectedShowtime != null,
            onClick = {
                if (selectedCinema != null && selectedShowtime != null) {
                    onShowtimeSelected(selectedCinema!!, selectedShowtime!!)
                }
            }
        )
    }
}
