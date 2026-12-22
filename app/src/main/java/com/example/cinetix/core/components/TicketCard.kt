package com.example.cinetix.core.components

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.cinetix.core.theme.extendedColors
import com.example.cinetix.core.utils.QrCodeGenerator
import com.example.cinetix.core.utils.TicketActions
import com.example.cinetix.domain.model.SnackOrderItem
import com.example.cinetix.domain.model.Ticket
import com.example.cinetix.domain.model.TicketStatus

@Composable
fun TicketCard(
    ticket: Ticket,
    modifier: Modifier = Modifier,
    onViewDetailsClick: (() -> Unit)? = null,
    onDownloadClick: (() -> Unit)? = null,
    onShareClick: (() -> Unit)? = null
) {
    var showDetailsDialog by remember { mutableStateOf(false) }

    if (showDetailsDialog) {
        TicketDetailDialog(
            ticket = ticket,
            onDismiss = { showDetailsDialog = false },
            onDownloadClick = onDownloadClick,
            onShareClick = onShareClick
        )
    }

    TicketCard(
        movieTitle = ticket.movieTitle,
        cinemaName = ticket.cinemaName,
        date = ticket.date,
        showtime = ticket.time,
        seats = ticket.seatsSummary,
        bookingRef = ticket.bookingReference,
        totalPriceEtb = ticket.totalPriceEtb,
        modifier = modifier,
        movieTitleAmharic = ticket.movieTitleAmharic,
        cinemaLocation = ticket.cinemaLocation,
        hall = ticket.hall,
        ticketCountText = ticket.ticketCountText,
        posterUrl = ticket.posterUrl,
        status = ticket.status,
        purchasedSnacks = ticket.purchasedSnacks,
        qrCodePayload = ticket.fullQrScanPayload,
        onViewDetailsClick = {
            onViewDetailsClick?.invoke()
            showDetailsDialog = true
        },
        onDownloadClick = onDownloadClick,
        onShareClick = onShareClick
    )
}

@Composable
fun TicketCard(
    movieTitle: String,
    cinemaName: String,
    date: String,
    showtime: String,
    seats: String,
    bookingRef: String,
    totalPriceEtb: Double,
    modifier: Modifier = Modifier,
    movieTitleAmharic: String? = null,
    cinemaLocation: String = "Bole, Addis Ababa",
    hall: String = "Hall 2 · 2D",
    ticketCountText: String = "2 Tickets",
    posterUrl: String = "",
    status: TicketStatus = TicketStatus.UPCOMING,
    purchasedSnacks: List<SnackOrderItem> = emptyList(),
    qrCodePayload: String? = null,
    onViewDetailsClick: (() -> Unit)? = null,
    onDownloadClick: (() -> Unit)? = null,
    onShareClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val extendedColors = MaterialTheme.extendedColors
    val titleFormatted = if (!movieTitleAmharic.isNullOrEmpty()) "$movieTitle ($movieTitleAmharic)" else movieTitle
    val effectivePayload = qrCodePayload ?: """
        CINETIX OFFICIAL TICKET
        Ref: $bookingRef
        Movie: $titleFormatted
        Cinema: $cinemaName ($cinemaLocation)
        Showtime: $date @ $showtime ($hall)
        Seats: $seats ($ticketCountText)
        Total Paid: ${totalPriceEtb.toInt()} ETB
        Status: ${status.name}
    """.trimIndent()

    val qrBitmap = remember(effectivePayload) { QrCodeGenerator.generateCleanQrCode(effectivePayload, 512) }
    val displayTitle = if (!movieTitleAmharic.isNullOrEmpty()) "$movieTitle · $movieTitleAmharic" else movieTitle

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, extendedColors.border, RoundedCornerShape(16.dp)),
        verticalArrangement = Arrangement.Top
    ) {
        // Top Movie & Cinema Block
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Poster
            Box(
                modifier = Modifier
                    .width(72.dp)
                    .aspectRatio(2f / 3f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                if (posterUrl.isNotBlank()) {
                    AsyncImage(
                        model = posterUrl,
                        contentDescription = movieTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().fillMaxHeight()
                    )
                }
            }

            // Info Column
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Status Badge
                    val (badgeBg, badgeFg, statusLabel) = when (status) {
                        TicketStatus.UPCOMING -> Triple(extendedColors.success, Color(0xFF09090B), "Confirmed")
                        TicketStatus.USED -> Triple(MaterialTheme.colorScheme.surfaceVariant, extendedColors.onSurfaceMuted, "Used")
                        TicketStatus.CANCELLED -> Triple(extendedColors.error, Color.White, "Cancelled")
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(badgeBg)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = statusLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = badgeFg
                        )
                    }

                    Text(
                        text = bookingRef,
                        style = MaterialTheme.typography.labelSmall,
                        color = extendedColors.onSurfaceMuted
                    )
                }

                Text(
                    text = displayTitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "$cinemaName · $cinemaLocation",
                    style = MaterialTheme.typography.bodySmall,
                    color = extendedColors.onSurfaceMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Ticket Metadata Grid (3 columns)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetadataItem(label = "Date", value = date, modifier = Modifier.weight(1f))
                MetadataItem(label = "Showtime", value = showtime, modifier = Modifier.weight(1f))
                MetadataItem(label = "Hall", value = hall, modifier = Modifier.weight(1f))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetadataItem(
                    label = "Seats",
                    value = seats,
                    isHighlighted = true,
                    modifier = Modifier.weight(1f)
                )
                MetadataItem(label = "Tickets", value = ticketCountText, modifier = Modifier.weight(1f))
                MetadataItem(label = "Total Paid", value = "${totalPriceEtb.toInt()} ETB", modifier = Modifier.weight(1f))
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Perforation Divider
        TicketPerforationDivider()

        Spacer(modifier = Modifier.height(12.dp))

        // QR Code Area
        if (status != TicketStatus.CANCELLED) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .border(1.dp, extendedColors.border, RoundedCornerShape(12.dp))
                        .clickable { onViewDetailsClick?.invoke() }
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (qrBitmap != null) {
                        Image(
                            bitmap = qrBitmap.asImageBitmap(),
                            contentDescription = "Cinema entry QR code",
                            modifier = Modifier.size(140.dp)
                        )
                    }
                }

                Text(
                    text = "Show this QR code at the cinema entrance.",
                    style = MaterialTheme.typography.bodySmall,
                    color = extendedColors.onSurfaceMuted
                )
            }
        }

        // Attached Purchased Snacks Section (if any)
        if (purchasedSnacks.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Fastfood,
                        contentDescription = null,
                        tint = extendedColors.goldPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Purchased Cinema Snacks",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = extendedColors.goldPrimary
                    )
                }

                purchasedSnacks.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${item.quantity}x ${item.snack.name}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${(item.snack.priceEtb * item.quantity).toInt()} ETB",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Ticket Action Buttons
        Spacer(modifier = Modifier.height(16.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(extendedColors.goldPrimary)
                    .clickable { onViewDetailsClick?.invoke() }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "View Ticket Details",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(1.dp, extendedColors.border, RoundedCornerShape(12.dp))
                        .clickable {
                            if (onDownloadClick != null) {
                                onDownloadClick()
                            } else {
                                TicketActions.saveTicketQr(context, qrBitmap, bookingRef)
                            }
                        }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Download Ticket",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(1.dp, extendedColors.border, RoundedCornerShape(12.dp))
                        .clickable {
                            if (onShareClick != null) {
                                onShareClick()
                            } else {
                                TicketActions.shareTicket(context, effectivePayload, bookingRef)
                            }
                        }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Share Ticket",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetadataItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    isHighlighted: Boolean = false
) {
    val context = LocalContext.current
    val extendedColors = MaterialTheme.extendedColors
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = extendedColors.onSurfaceMuted
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = if (isHighlighted) 15.sp else 13.sp
            ),
            color = if (isHighlighted) extendedColors.goldPrimary else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun TicketPerforationDivider() {
    val context = LocalContext.current
    val extendedColors = MaterialTheme.extendedColors
    val bgColor = MaterialTheme.colorScheme.background

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(20.dp),
        contentAlignment = Alignment.Center
    ) {
        // Dashed line center
        Canvas(modifier = Modifier.fillMaxWidth().height(1.dp)) {
            val pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
            drawLine(
                color = extendedColors.border,
                start = Offset(24.dp.toPx(), 0f),
                end = Offset(size.width - 24.dp.toPx(), 0f),
                strokeWidth = 2.dp.toPx(),
                pathEffect = pathEffect
            )
        }

        // Notch Left
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = (-10).dp)
                .size(20.dp)
                .clip(CircleShape)
                .background(bgColor)
                .border(1.dp, extendedColors.border, CircleShape)
        )

        // Notch Right
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = 10.dp)
                .size(20.dp)
                .clip(CircleShape)
                .background(bgColor)
                .border(1.dp, extendedColors.border, CircleShape)
        )
    }
}
