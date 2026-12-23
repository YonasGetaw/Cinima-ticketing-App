package com.example.cinetix.presentation.tickets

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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.cinetix.core.components.CineTixPullToRefreshBox
import com.example.cinetix.core.components.TicketCard
import com.example.cinetix.core.components.TicketDetailDialog
import com.example.cinetix.core.di.CineTixContainer
import com.example.cinetix.core.theme.extendedColors
import com.example.cinetix.core.theme.l10n
import com.example.cinetix.domain.model.Ticket
import com.example.cinetix.domain.model.TicketStatus
import kotlinx.coroutines.launch

@Composable
fun MyTicketsScreen(
    tickets: List<Ticket>,
    modifier: Modifier = Modifier,
    newlyConfirmedTicket: Ticket? = null,
    onDismissConfirmedTicket: () -> Unit = {},
    onNavigateSnacks: (() -> Unit)? = null,
    onNavigateHome: (() -> Unit)? = null
) {
    val extendedColors = MaterialTheme.extendedColors
    var selectedTab by remember { mutableStateOf(TicketStatus.UPCOMING) }
    var isRefreshing by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        CineTixContainer.movieRepository.fetchHomeData()
    }

    LaunchedEffect(newlyConfirmedTicket?.id) {
        if (newlyConfirmedTicket != null) {
            selectedTab = TicketStatus.UPCOMING
        }
    }

    val upcomingTickets = tickets.filter { it.status == TicketStatus.UPCOMING }
    val usedTickets = tickets.filter { it.status == TicketStatus.USED }
    val cancelledTickets = tickets.filter { it.status == TicketStatus.CANCELLED }

    val activeCount = upcomingTickets.size

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = l10n("my_tickets"),
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, extendedColors.border, CircleShape)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "$activeCount ${l10n("active")}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = extendedColors.goldPrimary
                )
            }
        }

        // Tabs: Upcoming, Used, Cancelled
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, extendedColors.border, RoundedCornerShape(14.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            TicketTabButton(
                title = l10n("upcoming"),
                isSelected = selectedTab == TicketStatus.UPCOMING,
                onClick = { selectedTab = TicketStatus.UPCOMING },
                modifier = Modifier.weight(1f)
            )
            TicketTabButton(
                title = l10n("used"),
                isSelected = selectedTab == TicketStatus.USED,
                onClick = { selectedTab = TicketStatus.USED },
                modifier = Modifier.weight(1f)
            )
            TicketTabButton(
                title = l10n("cancelled"),
                isSelected = selectedTab == TicketStatus.CANCELLED,
                onClick = { selectedTab = TicketStatus.CANCELLED },
                modifier = Modifier.weight(1f)
            )
        }

        // Tab Content Panels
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
            when (selectedTab) {
                TicketStatus.UPCOMING -> {
                    if (upcomingTickets.isEmpty()) {
                        EmptyTicketState(
                            title = "No Upcoming Tickets",
                            subtitle = "Book a movie to get your digital QR ticket.",
                            onBrowseClick = onNavigateHome
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(upcomingTickets, key = { it.id }) { ticket ->
                                TicketCard(ticket = ticket)
                            }
                        }
                    }
                }

                TicketStatus.USED -> {
                    if (usedTickets.isEmpty()) {
                        EmptyTicketState(
                            title = "No Used Tickets",
                            subtitle = "Tickets you have scanned will appear here.",
                            onBrowseClick = onNavigateHome
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(usedTickets, key = { it.id }) { ticket ->
                                TicketCard(ticket = ticket)
                            }
                        }
                    }
                }

                TicketStatus.CANCELLED -> {
                    if (cancelledTickets.isEmpty()) {
                        EmptyTicketState(
                            title = "No Cancelled Tickets",
                            subtitle = "You haven't booked any movies yet.",
                            onBrowseClick = onNavigateHome
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(cancelledTickets, key = { it.id }) { ticket ->
                                TicketCard(ticket = ticket)
                            }
                        }
                    }
                }
            }
        }
    }

    newlyConfirmedTicket?.let { confirmedTicket ->
        TicketDetailDialog(
            ticket = confirmedTicket,
            isJustConfirmed = true,
            onDismiss = onDismissConfirmedTicket,
            onOrderSnacksClick = onNavigateSnacks?.let { navigateToSnacks ->
                {
                    onDismissConfirmedTicket()
                    navigateToSnacks()
                }
            }
        )
    }
}

@Composable
private fun TicketTabButton(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extendedColors = MaterialTheme.extendedColors
    val bg = if (isSelected) extendedColors.goldPrimary else MaterialTheme.colorScheme.surface
    val fg = if (isSelected) MaterialTheme.colorScheme.onPrimary else extendedColors.onSurfaceMuted

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            ),
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun EmptyTicketState(
    title: String,
    subtitle: String,
    onBrowseClick: (() -> Unit)? = null
) {
    val extendedColors = MaterialTheme.extendedColors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .width(220.dp)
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
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = extendedColors.onSurfaceMuted,
            textAlign = TextAlign.Center
        )

        if (onBrowseClick != null) {
            Spacer(modifier = Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(extendedColors.goldPrimary)
                    .clickable { onBrowseClick() }
                    .padding(horizontal = 28.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Browse Movies",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}
