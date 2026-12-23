package com.example.cinetix.presentation.tickets

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.cinetix.core.components.CineTixPullToRefreshBox
import com.example.cinetix.core.components.TicketDetailDialog
import com.example.cinetix.core.di.CineTixContainer
import com.example.cinetix.core.theme.extendedColors
import com.example.cinetix.core.theme.l10n
import com.example.cinetix.core.utils.QrCodeGenerator
import com.example.cinetix.domain.model.Ticket
import com.example.cinetix.domain.model.TicketStatus
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun BookingHistoryScreen(
    modifier: Modifier = Modifier
) {
    val extendedColors = MaterialTheme.extendedColors
    val userTickets by CineTixContainer.movieRepository.userTickets.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableStateOf(0) } // 0 = Active Bookings, 1 = Past History
    var searchQuery by remember { mutableStateOf("") }
    var selectedTicketForDetail by remember { mutableStateOf<Ticket?>(null) }
    var isRefreshing by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        CineTixContainer.movieRepository.fetchHomeData()
    }

    val activeTickets = remember(userTickets, searchQuery) {
        userTickets.filter { ticket ->
            (ticket.status == TicketStatus.UPCOMING) &&
                    (searchQuery.isBlank() || ticket.movieTitle.contains(searchQuery, ignoreCase = true) || ticket.bookingReference.contains(searchQuery, ignoreCase = true))
        }
    }

    val pastTickets = remember(userTickets, searchQuery) {
        userTickets.filter { ticket ->
            (ticket.status == TicketStatus.USED || ticket.status == TicketStatus.CANCELLED) &&
                    (searchQuery.isBlank() || ticket.movieTitle.contains(searchQuery, ignoreCase = true) || ticket.bookingReference.contains(searchQuery, ignoreCase = true))
        }
    }

    val currentList = if (selectedTab == 0) activeTickets else pastTickets

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = l10n("my_bookings"),
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, extendedColors.border, CircleShape)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "${activeTickets.size} ${l10n("active")}",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = extendedColors.goldPrimary
                )
            }
        }

        // Search Field
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = {
                Text(
                    text = "Search by movie or ref (e.g. CTX-84921)...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = extendedColors.onSurfaceMuted
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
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

        // Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, extendedColors.border, RoundedCornerShape(12.dp))
                .padding(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selectedTab == 0) extendedColors.goldPrimary else MaterialTheme.colorScheme.surface)
                    .clickable { selectedTab = 0 }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Active Bookings (${activeTickets.size})",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (selectedTab == 0) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selectedTab == 1) extendedColors.goldPrimary else MaterialTheme.colorScheme.surface)
                    .clickable { selectedTab = 1 }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Past History (${pastTickets.size})",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (selectedTab == 1) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // List Content
        CineTixPullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = {
                if (!isRefreshing) {
                    coroutineScope.launch {
                        isRefreshing = true
                        try {
                            CineTixContainer.movieRepository.fetchHomeData()
                        } finally {
                            isRefreshing = false
                        }
                    }
                }
            },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (currentList.isEmpty()) {
                EmptyBookingState(
                    isHistory = selectedTab == 1
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(currentList, key = { it.id }) { ticket ->
                        BookingCardItem(
                            ticket = ticket,
                            onClick = { selectedTicketForDetail = ticket }
                        )
                    }
                }
            }
        }
    }

    // Detail Ticket Modal
    selectedTicketForDetail?.let { ticket ->
        TicketDetailDialog(
            ticket = ticket,
            onDismiss = { selectedTicketForDetail = null }
        )
    }
}

@Composable
private fun BookingCardItem(
    ticket: Ticket,
    onClick: () -> Unit
) {
    val extendedColors = MaterialTheme.extendedColors
    val statusColor = when (ticket.status) {
        TicketStatus.UPCOMING -> extendedColors.success
        TicketStatus.USED -> extendedColors.onSurfaceMuted
        TicketStatus.CANCELLED -> extendedColors.error
    }
    val statusLabel = when (ticket.status) {
        TicketStatus.UPCOMING -> "CONFIRMED"
        TicketStatus.USED -> "USED"
        TicketStatus.CANCELLED -> "CANCELLED"
    }
    val qrPayload = remember(ticket) { ticket.fullQrScanPayload }
    val qrBitmap = remember(qrPayload, ticket.status) {
        if (ticket.status == TicketStatus.CANCELLED) null
        else QrCodeGenerator.generateCleanQrCode(qrPayload, 512)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, extendedColors.border, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.QrCode,
                    contentDescription = null,
                    tint = extendedColors.goldPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = ticket.bookingReference,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = extendedColors.goldPrimary
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(statusColor.copy(alpha = 0.15f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = statusColor
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (!ticket.movieTitleAmharic.isNullOrEmpty()) "${ticket.movieTitle} · ${ticket.movieTitleAmharic}" else ticket.movieTitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                val scheduleText = if (ticket.time.isNotBlank()) "${ticket.date} @ ${ticket.time}" else ticket.date
                Text(
                    text = "${ticket.cinemaName} • $scheduleText",
                    style = MaterialTheme.typography.bodySmall,
                    color = extendedColors.onSurfaceMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "Seats: ${ticket.seatsSummary.ifBlank { ticket.ticketCountText }}",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (ticket.purchasedSnacks.isNotEmpty()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Fastfood,
                            contentDescription = null,
                            tint = extendedColors.goldPrimary,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = ticket.purchasedSnacks.joinToString(", ") { "${it.quantity}x ${it.snack.name}" },
                            style = MaterialTheme.typography.labelSmall,
                            color = extendedColors.goldPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Text(
                    text = "${ticket.totalPriceEtb.roundToInt()} ETB",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = extendedColors.goldPrimary
                )
            }

            if (qrBitmap != null) {
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White)
                        .border(1.dp, extendedColors.border, RoundedCornerShape(10.dp))
                        .padding(4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        bitmap = qrBitmap.asImageBitmap(),
                        contentDescription = "Booking QR Code",
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Tap to View Full QR Code, Save or Share",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = extendedColors.goldPrimary
            )
        }
    }
}

@Composable
private fun EmptyBookingState(
    isHistory: Boolean
) {
    val extendedColors = MaterialTheme.extendedColors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .width(200.dp)
                .aspectRatio(4f / 3f)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, extendedColors.border, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.ConfirmationNumber,
                contentDescription = null,
                tint = extendedColors.goldPrimary.copy(alpha = 0.5f),
                modifier = Modifier.size(64.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = if (isHistory) "No Past Booking History" else "No Active Bookings",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = if (isHistory) "Past movie tickets will appear here once used." else "Select a movie and book seats to view your active bookings.",
            style = MaterialTheme.typography.bodyMedium,
            color = extendedColors.onSurfaceMuted,
            textAlign = TextAlign.Center
        )
    }
}
