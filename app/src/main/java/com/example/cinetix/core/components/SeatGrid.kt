package com.example.cinetix.core.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cinetix.core.theme.extendedColors

enum class SeatStatus {
    AVAILABLE, SELECTED, RESERVED, VIP, DISABLED
}

data class SeatItem(
    val id: String,
    val row: String,
    val number: Int,
    val status: SeatStatus,
    val priceEtb: Double
)

@Composable
fun SeatGrid(
    seats: List<SeatItem>,
    selectedSeatIds: Set<String>,
    onSeatToggle: (SeatItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val extendedColors = MaterialTheme.extendedColors

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Curved Screen Indicator
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .height(8.dp)
                    .clip(RoundedCornerShape(topStart = 100.dp, topEnd = 100.dp))
                    .background(extendedColors.goldPrimary)
            )
            Text(
                text = "SCREEN",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = extendedColors.onSurfaceMuted
            )
        }

        // Legend
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendItem(label = "Available", color = extendedColors.surfaceSecondary, borderColor = extendedColors.border)
            LegendItem(label = "Selected", color = extendedColors.goldPrimary, borderColor = extendedColors.goldPrimary)
            LegendItem(label = "Reserved", color = extendedColors.onSurfaceMuted.copy(alpha = 0.3f), borderColor = Color.Transparent)
            LegendItem(label = "VIP", color = extendedColors.goldSecondary, borderColor = extendedColors.goldSecondary)
        }

        // Seats Matrix grouped by row
        val rows = seats.groupBy { it.row }.toSortedMap()

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            contentAlignment = Alignment.Center
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                rows.forEach { (rowName, rowSeats) ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = rowName,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = extendedColors.onSurfaceMuted,
                            modifier = Modifier.padding(end = 6.dp)
                        )

                        rowSeats.sortedBy { it.number }.forEach { seat ->
                            if (seat.status == SeatStatus.DISABLED) {
                                Box(modifier = Modifier.size(32.dp))
                            } else {
                                val isSelected = selectedSeatIds.contains(seat.id)

                                val seatColor = when {
                                    isSelected -> extendedColors.goldPrimary
                                    seat.status == SeatStatus.RESERVED -> extendedColors.onSurfaceMuted.copy(alpha = 0.25f)
                                    seat.status == SeatStatus.VIP -> extendedColors.goldSecondary
                                    else -> extendedColors.surfaceSecondary
                                }

                                val seatBorder = when {
                                    isSelected -> extendedColors.goldPrimary
                                    seat.status == SeatStatus.VIP -> extendedColors.goldSecondary
                                    else -> extendedColors.border
                                }

                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(seatColor)
                                        .border(1.dp, seatBorder, RoundedCornerShape(6.dp))
                                        .clickable(enabled = seat.status != SeatStatus.RESERVED) {
                                            onSeatToggle(seat)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = seat.number.toString(),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = if (isSelected || seat.status == SeatStatus.VIP) {
                                            MaterialTheme.colorScheme.onPrimary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        }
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

@Composable
private fun LegendItem(label: String, color: Color, borderColor: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(14.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(color)
                .border(1.dp, borderColor, RoundedCornerShape(4.dp))
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
