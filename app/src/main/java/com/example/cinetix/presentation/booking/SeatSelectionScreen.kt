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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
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
import com.example.cinetix.core.components.SnackCard
import com.example.cinetix.core.theme.extendedColors
import com.example.cinetix.data.repository.MockDataRepository
import com.example.cinetix.domain.model.Cinema
import com.example.cinetix.domain.model.Movie
import com.example.cinetix.domain.model.Showtime

@Composable
fun SeatSelectionScreen(
    movie: Movie,
    cinema: Cinema,
    showtime: Showtime,
    onProceedToCheckout: (List<SeatItem>, Map<String, Int>, Double) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extendedColors = MaterialTheme.extendedColors
    val seats = remember { MockDataRepository.getSeatsForShowtime(showtime.id) }
    var selectedSeatIds by remember { mutableStateOf(setOf<String>()) }
    val selectedSnacks = remember { mutableStateMapOf<String, Int>() }

    val selectedSeatsList = seats.filter { it.id in selectedSeatIds }
    val ticketsSubtotal = selectedSeatsList.sumOf { it.priceEtb }
    val snacksSubtotal = selectedSnacks.entries.sumOf { (id, qty) ->
        val snack = MockDataRepository.sampleSnacks.firstOrNull { it.id == id }
        (snack?.priceEtb ?: 0.0) * qty
    }
    val grandTotalEtb = ticketsSubtotal + snacksSubtotal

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
                    text = "${cinema.name} • ${showtime.time}",
                    style = MaterialTheme.typography.bodySmall,
                    color = extendedColors.onSurfaceMuted
                )
            }

            Spacer(modifier = Modifier.size(40.dp))
        }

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

        // Add Cinema Snacks & Drinks Section
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Add Cinema Snacks & Drinks (Optional)",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )

            MockDataRepository.sampleSnacks.forEach { snack ->
                val qty = selectedSnacks[snack.id] ?: 0
                SnackCard(
                    title = snack.name,
                    category = snack.category,
                    priceEtb = snack.priceEtb,
                    imageUrl = snack.imageUrl,
                    quantity = qty,
                    onQuantityChange = { newQty ->
                        if (newQty <= 0) {
                            selectedSnacks.remove(snack.id)
                        } else {
                            selectedSnacks[snack.id] = newQty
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
                        text = "Subtotal",
                        style = MaterialTheme.typography.labelMedium,
                        color = extendedColors.onSurfaceMuted
                    )
                    Text(
                        text = "${grandTotalEtb.toInt()} ETB",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = extendedColors.goldPrimary
                    )
                }
            }

            PrimaryButton(
                text = if (selectedSeatsList.isNotEmpty()) "Proceed to Checkout (${grandTotalEtb.toInt()} ETB)" else "Select Seats to Continue",
                enabled = selectedSeatsList.isNotEmpty(),
                onClick = {
                    onProceedToCheckout(selectedSeatsList, selectedSnacks.toMap(), ticketsSubtotal)
                }
            )
        }
    }
}
