package com.example.cinetix.presentation.booking

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.unit.dp
import com.example.cinetix.core.components.CineTixIconButton
import com.example.cinetix.core.components.PrimaryButton
import com.example.cinetix.core.components.SeatGrid
import com.example.cinetix.core.components.SeatItem
import com.example.cinetix.core.components.SeatStatus
import com.example.cinetix.core.di.CineTixContainer
import com.example.cinetix.core.theme.extendedColors
import com.example.cinetix.core.utils.ErrorContext
import com.example.cinetix.core.utils.toUserFriendlyMessage
import com.example.cinetix.domain.model.Cinema
import com.example.cinetix.domain.model.Movie
import com.example.cinetix.domain.model.Showtime

@Composable
fun SeatSelectionScreen(
    movie: Movie,
    cinema: Cinema,
    showtime: Showtime,
    onProceedToCheckout: (List<SeatItem>, Double) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extendedColors = MaterialTheme.extendedColors
    val movieRepository = CineTixContainer.movieRepository

    var seats by remember { mutableStateOf<List<SeatItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorText by remember { mutableStateOf<String?>(null) }
    var selectedSeatIds by remember(showtime.id) { mutableStateOf(setOf<String>()) }

    LaunchedEffect(showtime.id, cinema.id, showtime.hallName) {
        isLoading = true
        errorText = null
        movieRepository.fetchSeatsForShowtime(
            cinemaId = cinema.id,
            hallName = showtime.hallName,
            showtimeId = showtime.id,
            basePriceEtb = showtime.ticketPriceEtb
        ).fold(
            onSuccess = { loadedSeats ->
                seats = loadedSeats
                isLoading = false
            },
            onFailure = { err ->
                errorText = err.toUserFriendlyMessage(
                    ErrorContext.BOOKING,
                    "Unable to load seats. Please try again."
                )
                isLoading = false
            }
        )
    }

    val selectedSeatsList = seats.filter { it.id in selectedSeatIds }
    val totalPriceEtb = selectedSeatsList.sumOf { it.priceEtb }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Header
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

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = movie.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${cinema.name} • ${showtime.hallName} (${showtime.format}) • ${showtime.time}",
                    style = MaterialTheme.typography.bodySmall,
                    color = extendedColors.onSurfaceMuted
                )
                if (!isLoading && seats.isNotEmpty()) {
                    val availableCount = seats.count { it.status == SeatStatus.AVAILABLE || it.status == SeatStatus.VIP }
                    Text(
                        text = "$availableCount seats available",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = extendedColors.goldPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.size(40.dp))
        }

        when {
            isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = extendedColors.goldPrimary)
                }
            }
            errorText != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = errorText ?: "Failed to load seats.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = extendedColors.error
                    )
                }
            }
            else -> {
                // Interactive Seat Grid
                SeatGrid(
                    seats = seats,
                    selectedSeatIds = selectedSeatIds,
                    onSeatToggle = { seat ->
                        selectedSeatIds = if (selectedSeatIds.contains(seat.id)) {
                            selectedSeatIds - seat.id
                        } else {
                            selectedSeatIds + seat.id
                        }
                    }
                )
            }
        }

        // Summary Bar Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, extendedColors.border, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Selected Seats (${selectedSeatsList.size})",
                        style = MaterialTheme.typography.labelMedium,
                        color = extendedColors.onSurfaceMuted
                    )
                    Text(
                        text = if (selectedSeatsList.isEmpty()) "None selected" else selectedSeatsList.joinToString(", ") { it.id },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Total Price",
                        style = MaterialTheme.typography.labelMedium,
                        color = extendedColors.onSurfaceMuted
                    )
                    Text(
                        text = "${totalPriceEtb.toInt()} ETB",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = extendedColors.goldPrimary
                    )
                }
            }

            PrimaryButton(
                text = if (selectedSeatsList.isNotEmpty()) "Checkout (${selectedSeatsList.size} Tickets)" else "Select Seats to Continue",
                enabled = selectedSeatsList.isNotEmpty(),
                onClick = {
                    onProceedToCheckout(selectedSeatsList, totalPriceEtb)
                }
            )
        }
    }
}
