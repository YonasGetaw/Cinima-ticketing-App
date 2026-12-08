package com.example.cinetix.presentation.tickets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.cinetix.core.components.TicketCard
import com.example.cinetix.core.theme.extendedColors
import com.example.cinetix.data.repository.MockDataRepository
import com.example.cinetix.domain.model.Ticket

@Composable
fun MyTicketsScreen(
    tickets: List<Ticket> = MockDataRepository.sampleTickets,
    modifier: Modifier = Modifier
) {
    val extendedColors = MaterialTheme.extendedColors

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "My Digital Tickets",
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )

            Text(
                text = "${tickets.size} Active",
                style = MaterialTheme.typography.labelMedium,
                color = extendedColors.goldPrimary
            )
        }

        if (tickets.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ConfirmationNumber,
                        contentDescription = null,
                        tint = extendedColors.onSurfaceMuted,
                        modifier = Modifier.padding(16.dp)
                    )
                    Text(
                        text = "No Active Tickets Found",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Book your favorite movie to get instant digital QR tickets.",
                        style = MaterialTheme.typography.bodySmall,
                        color = extendedColors.onSurfaceMuted
                    )
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                items(tickets) { ticket ->
                    TicketCard(
                        movieTitle = ticket.movieTitle,
                        cinemaName = ticket.cinemaName,
                        date = ticket.date,
                        showtime = ticket.time,
                        seats = ticket.seatsSummary,
                        bookingRef = ticket.bookingReference,
                        totalPriceEtb = ticket.totalPriceEtb,
                        snacksSummary = ticket.snacksSummary
                    )
                }
            }
        }
    }
}
