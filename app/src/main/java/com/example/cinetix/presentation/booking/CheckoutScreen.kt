package com.example.cinetix.presentation.booking

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.cinetix.core.components.CineTixIconButton
import com.example.cinetix.core.components.PrimaryButton
import com.example.cinetix.core.components.SeatItem
import com.example.cinetix.core.theme.extendedColors
import com.example.cinetix.data.repository.MockDataRepository
import com.example.cinetix.domain.model.Cinema
import com.example.cinetix.domain.model.Movie
import com.example.cinetix.domain.model.PaymentType
import com.example.cinetix.domain.model.Showtime
import com.example.cinetix.domain.model.Ticket
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun CheckoutScreen(
    movie: Movie,
    cinema: Cinema,
    showtime: Showtime,
    selectedSeats: List<SeatItem>,
    selectedSnacks: Map<String, Int> = emptyMap(),
    ticketsSubtotalEtb: Double,
    onPaymentSuccess: (Ticket) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extendedColors = MaterialTheme.extendedColors
    var selectedPaymentType by remember { mutableStateOf(PaymentType.TELEBIRR) }
    var isLoading by remember { mutableStateOf(false) }

    val snacksSubtotalEtb = selectedSnacks.entries.sumOf { (id, qty) ->
        val snack = MockDataRepository.sampleSnacks.firstOrNull { it.id == id }
        (snack?.priceEtb ?: 0.0) * qty
    }
    val serviceFeeEtb = 20.0
    val totalEtb = ticketsSubtotalEtb + snacksSubtotalEtb + serviceFeeEtb
    val seatsSummary = selectedSeats.joinToString(", ") { it.id }

    val snacksSummaryStr = if (selectedSnacks.isEmpty()) null else selectedSnacks.entries.mapNotNull { (id, qty) ->
        val snack = MockDataRepository.sampleSnacks.firstOrNull { it.id == id }
        if (snack != null && qty > 0) "${qty}x ${snack.name}" else null
    }.joinToString(", ")

    fun processPayment() {
        isLoading = true
        coroutineScope.launch {
            delay(1500)
            isLoading = false
            val bookingRef = "CTX-${(10000..99999).random()}"
            val ticket = Ticket(
                id = "tkt_${(100..999).random()}",
                bookingReference = bookingRef,
                movieTitle = movie.title,
                cinemaName = "${cinema.name} — ${showtime.hallName}",
                date = showtime.date,
                time = showtime.time,
                seatsSummary = "Seats: $seatsSummary",
                snacksSummary = snacksSummaryStr,
                totalPriceEtb = totalEtb,
                qrCodeData = "CINETIX-$bookingRef-${cinema.locationName}-$seatsSummary"
            )
            onPaymentSuccess(ticket)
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
                text = "Checkout & Payment",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.size(40.dp))
        }

        // Summary Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, extendedColors.border, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Order Summary",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = movie.title,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = extendedColors.goldPrimary
            )

            Text(
                text = "${cinema.name} (${cinema.locationName}) • ${showtime.hallName}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "Showtime: ${showtime.date} at ${showtime.time}",
                style = MaterialTheme.typography.bodySmall,
                color = extendedColors.onSurfaceMuted
            )

            Text(
                text = "Seats: $seatsSummary (${selectedSeats.size} Tickets)",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            if (!snacksSummaryStr.isNullOrBlank()) {
                Text(
                    text = "🍿 Snacks: $snacksSummaryStr",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = extendedColors.goldPrimary
                )
            }
        }

        // Payment Method Selector
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Select Payment Method",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )

            PaymentOptionCard(
                type = PaymentType.TELEBIRR,
                title = "Telebirr",
                description = "Pay instantly using your Telebirr account",
                icon = Icons.Default.PhoneAndroid,
                isSelected = selectedPaymentType == PaymentType.TELEBIRR,
                onSelect = { selectedPaymentType = PaymentType.TELEBIRR }
            )

            PaymentOptionCard(
                type = PaymentType.CBE_BIRR,
                title = "CBE Birr",
                description = "Commercial Bank of Ethiopia Mobile Money",
                icon = Icons.Default.PhoneAndroid,
                isSelected = selectedPaymentType == PaymentType.CBE_BIRR,
                onSelect = { selectedPaymentType = PaymentType.CBE_BIRR }
            )

            PaymentOptionCard(
                type = PaymentType.BANK_CARD,
                title = "Bank Card",
                description = "Credit or Debit Card",
                icon = Icons.Default.CreditCard,
                isSelected = selectedPaymentType == PaymentType.BANK_CARD,
                onSelect = { selectedPaymentType = PaymentType.BANK_CARD }
            )

            PaymentOptionCard(
                type = PaymentType.BANK_TRANSFER,
                title = "Bank Transfer",
                description = "CBE / BOA Direct Mobile Banking",
                icon = Icons.Default.AccountBalance,
                isSelected = selectedPaymentType == PaymentType.BANK_TRANSFER,
                onSelect = { selectedPaymentType = PaymentType.BANK_TRANSFER }
            )
        }

        // Price Breakdown
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, extendedColors.border, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PriceRow(label = "Tickets Subtotal", amountEtb = ticketsSubtotalEtb)
            if (snacksSubtotalEtb > 0) {
                PriceRow(label = "Snacks & Drinks Subtotal", amountEtb = snacksSubtotalEtb)
            }
            PriceRow(label = "Service & Booking Fee", amountEtb = serviceFeeEtb)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(extendedColors.border)
            )
            PriceRow(
                label = "Total Amount",
                amountEtb = totalEtb,
                isTotal = true
            )
        }

        PrimaryButton(
            text = "Pay ${totalEtb.toInt()} ETB via Chapa (${selectedPaymentType.name.replace("_", " ")})",
            onClick = {
                onInitiatePayment(totalEtb, selectedPaymentType)
            },
            isLoading = isLoading
        )
    }
}

@Composable
private fun PaymentOptionCard(
    type: PaymentType,
    title: String,
    description: String,
    icon: ImageVector,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    val extendedColors = MaterialTheme.extendedColors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(
                1.dp,
                if (isSelected) extendedColors.goldPrimary else extendedColors.border,
                RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onSelect)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        RadioButton(
            selected = isSelected,
            onClick = onSelect,
            colors = RadioButtonDefaults.colors(
                selectedColor = extendedColors.goldPrimary,
                unselectedColor = extendedColors.onSurfaceMuted
            )
        )

        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isSelected) extendedColors.goldPrimary else extendedColors.onSurfaceMuted,
            modifier = Modifier.size(24.dp)
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = extendedColors.onSurfaceMuted
            )
        }
    }
}

@Composable
private fun PriceRow(label: String, amountEtb: Double, isTotal: Boolean = false) {
    val extendedColors = MaterialTheme.extendedColors

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = if (isTotal) MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold) else MaterialTheme.typography.bodyMedium,
            color = if (isTotal) MaterialTheme.colorScheme.onSurface else extendedColors.onSurfaceMuted
        )
        Text(
            text = "${amountEtb.toInt()} ETB",
            style = if (isTotal) MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold) else MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = if (isTotal) extendedColors.goldPrimary else MaterialTheme.colorScheme.onSurface
        )
    }
}
