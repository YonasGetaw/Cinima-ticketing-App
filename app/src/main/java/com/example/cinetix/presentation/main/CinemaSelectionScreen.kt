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
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.cinetix.core.components.CineTixIconButton
import com.example.cinetix.core.components.PrimaryButton
import com.example.cinetix.core.theme.extendedColors
import com.example.cinetix.data.repository.MockDataRepository
import com.example.cinetix.domain.model.Cinema
import com.example.cinetix.domain.model.Movie
import com.example.cinetix.domain.model.Showtime

import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun CinemaSelectionScreen(
    movie: Movie,
    onShowtimeSelected: (Cinema, Showtime) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extendedColors = MaterialTheme.extendedColors
    val liveCinemas by MockDataRepository.cinemasFlow.collectAsStateWithLifecycle()
    val liveShowtimes by MockDataRepository.showtimesFlow.collectAsStateWithLifecycle()

    var selectedDate by remember { mutableStateOf("Today") }
    var selectedCinema by remember { mutableStateOf<Cinema?>(liveCinemas.firstOrNull() ?: MockDataRepository.sampleCinemas.first()) }
    var selectedShowtime by remember { mutableStateOf<Showtime?>(null) }

    val dates = listOf("Today", "Tomorrow", "Wed, Mar 31", "Thu, Apr 01")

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
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Date",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(dates) { date ->
                    val isSelected = selectedDate == date
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) extendedColors.goldPrimary else MaterialTheme.colorScheme.surface)
                            .border(1.dp, if (isSelected) extendedColors.goldPrimary else extendedColors.border, RoundedCornerShape(12.dp))
                            .clickable { selectedDate = date }
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = date,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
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

            val displayCinemas = if (liveCinemas.isNotEmpty()) liveCinemas else MockDataRepository.sampleCinemas
            displayCinemas.forEach { cinema ->
                val isSelected = selectedCinema?.id == cinema.id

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
                        .clickable { selectedCinema = cinema; selectedShowtime = null }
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
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = cinema.address,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extendedColors.onSurfaceMuted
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

                        val allShowtimesSource = if (liveShowtimes.isNotEmpty()) liveShowtimes else MockDataRepository.sampleShowtimes
                        val cinemaShowtimes = remember(cinema.id, movie.id, allShowtimesSource) {
                            val filtered = allShowtimesSource.filter { it.cinemaId == cinema.id && it.movieId == movie.id }
                            if (filtered.isNotEmpty()) filtered else allShowtimesSource.filter { it.cinemaId == cinema.id }
                        }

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
                                            text = "${st.format} • ${st.ticketPriceEtb.toInt()} ETB",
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
