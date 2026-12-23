package com.example.cinetix.presentation.snacks

import android.util.Log
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.cinetix.core.components.CineTixIconButton
import com.example.cinetix.core.components.PrimaryButton
import com.example.cinetix.core.components.SnackCard
import com.example.cinetix.core.di.CineTixContainer
import com.example.cinetix.core.theme.extendedColors
import com.example.cinetix.core.utils.ErrorContext
import com.example.cinetix.core.utils.QrCodeGenerator
import com.example.cinetix.core.utils.TicketActions
import com.example.cinetix.core.utils.toUserFriendlyMessage
import com.example.cinetix.data.api.PaymentRecordDto
import com.example.cinetix.data.api.SnackOrderDto
import com.example.cinetix.domain.model.Snack
import com.example.cinetix.domain.model.SnackOrderItem
import com.example.cinetix.domain.model.TicketStatus
import com.example.cinetix.domain.model.User
import com.example.cinetix.presentation.booking.ChapaPaymentScreen
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

@Composable
fun SnackCartScreen(
    initialCartItems: Map<String, Int>,
    deliveryOption: String = "counter",
    currentUser: User? = null,
    onViewTicketsClick: () -> Unit,
    onContinueShoppingClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    sharedCartQuantities: SnapshotStateMap<String, Int>? = null
) {
    val context = LocalContext.current
    val extendedColors = MaterialTheme.extendedColors
    val coroutineScope = rememberCoroutineScope()
    val movieRepository = CineTixContainer.movieRepository
    val paymentRepository = CineTixContainer.paymentRepository

    val snacksSource by movieRepository.snacks.collectAsStateWithLifecycle()
    val userTickets by movieRepository.userTickets.collectAsStateWithLifecycle()
    val linkedTicket = remember(userTickets) {
        userTickets.firstOrNull { it.status == TicketStatus.UPCOMING }
    }

    val cartQuantities = sharedCartQuantities ?: remember(initialCartItems) {
        mutableStateMapOf<String, Int>().apply {
            putAll(initialCartItems)
        }
    }

    var isConfirmed by remember { mutableStateOf(false) }
    var isInitiatingPayment by remember { mutableStateOf(false) }
    var paymentError by remember { mutableStateOf<String?>(null) }
    var activeChapaUrl by remember { mutableStateOf<String?>(null) }
    var confirmedSnacksSnapshot by remember { mutableStateOf<List<Pair<Snack, Int>>>(emptyList()) }
    var confirmedTotalEtb by remember { mutableDoubleStateOf(0.0) }

    val selectedSnacksList = cartQuantities.entries.mapNotNull { (id, qty) ->
        val snack = snacksSource.firstOrNull { it.id == id }
        if (snack != null && qty > 0) snack to qty else null
    }

    val totalItemCount = cartQuantities.values.sum()
    val itemsSubtotal = selectedSnacksList.sumOf { (snack, qty) -> snack.priceEtb * qty }
    val serviceFee = if (itemsSubtotal > 0) 15.0 else 0.0
    val totalAmountEtb = itemsSubtotal + serviceFee

    val orderRef = remember { "SNK-${(10000..99999).random()}" }
    val orderNumber = "#" + orderRef.takeLast(3)
    val effectiveDeliveryLabel = if (deliveryOption == "seat" && linkedTicket != null) {
        "Express Seat Delivery"
    } else {
        "Counter Pickup"
    }

    fun startChapaCheckout() {
        if (isInitiatingPayment || totalItemCount == 0) return
        val authUser = CineTixContainer.supabaseClient.auth.currentUserOrNull()
        if (authUser == null) {
            paymentError = "Please sign in to place a snack order."
            return
        }

        isInitiatingPayment = true
        paymentError = null
        val userEmail = currentUser?.phoneOrEmail ?: authUser.email ?: "customer@cinetix.app"
        val userName = currentUser?.fullName ?: "Customer"

        coroutineScope.launch {
            paymentRepository.initializeChapaPayment(
                amountEtb = totalAmountEtb,
                email = userEmail,
                fullName = userName,
                txRef = orderRef
            ).fold(
                onSuccess = { url ->
                    isInitiatingPayment = false
                    activeChapaUrl = url
                },
                onFailure = { err ->
                    isInitiatingPayment = false
                    paymentError = err.toUserFriendlyMessage(
                        ErrorContext.PAYMENT,
                        "Unable to connect to Chapa checkout. Please try again."
                    )
                }
            )
        }
    }

    suspend fun verifyAndSaveSnackOrder(): Result<Unit> {
        val verifyResult = paymentRepository.verifyChapaPayment(orderRef)
        if (verifyResult.isFailure) {
            val friendlyMsg = verifyResult.exceptionOrNull()?.toUserFriendlyMessage(
                ErrorContext.PAYMENT,
                "Payment verification failed. Please complete payment and try again."
            ) ?: "Payment verification failed."
            return Result.failure(IllegalStateException(friendlyMsg))
        }

        val chapaRef = verifyResult.getOrNull()
        val authUser = CineTixContainer.supabaseClient.auth.currentUserOrNull()
            ?: return Result.failure(IllegalStateException("Please sign in to complete your order."))

        val orderId = "ord_" + UUID.randomUUID().toString().take(8)
        val itemsSummary = selectedSnacksList.joinToString(", ") { (snack, qty) -> "${qty}x ${snack.name}" }
        val snackOrderItems = selectedSnacksList.map { (snack, qty) -> SnackOrderItem(snack, qty) }

        val snackOrderDto = SnackOrderDto(
            id = orderId,
            orderReference = orderRef,
            userId = authUser.id,
            bookingReference = linkedTicket?.bookingReference,
            itemsSummary = itemsSummary,
            totalPriceEtb = totalAmountEtb,
            status = "PENDING"
        )
        try {
            CineTixContainer.supabaseClient.from("snack_orders").upsert(snackOrderDto) {
                onConflict = "order_reference"
            }
        } catch (e: Exception) {
            Log.e("SnackCart", "Error saving snack order: ${e.message}", e)
            return Result.failure(
                IllegalStateException(
                    e.toUserFriendlyMessage(
                        ErrorContext.PAYMENT,
                        "Payment succeeded, but we could not save your snack order right now. Please try verifying again."
                    )
                )
            )
        }

        if (linkedTicket != null) {
            movieRepository.attachSnacksToBookingRef(linkedTicket.bookingReference, snackOrderItems)
        }
        try {
            val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            CineTixContainer.supabaseClient.from("payments").upsert(
                PaymentRecordDto(
                    bookingReference = linkedTicket?.bookingReference ?: orderRef,
                    chapaTxRef = orderRef,
                    amountEtb = totalAmountEtb,
                    currency = "ETB",
                    paymentMethod = "CHAPA",
                    status = "SUCCESS",
                    chapaReference = chapaRef ?: orderRef,
                    paidAt = isoFormat.format(Date())
                )
            ) {
                onConflict = "chapa_tx_ref"
            }
        } catch (e: Exception) {
            Log.w("SnackCart", "Payment log notice for snack order: ${e.message}")
        }

        movieRepository.addNotification(
            title = "Snack Order Confirmed",
            message = "Order $orderRef ($itemsSummary) has been received.",
            type = "SNACK",
            referenceId = orderRef
        )
        movieRepository.addAdminNotification(
            title = "New Snack Order",
            message = "Order $orderRef ($itemsSummary · ${totalAmountEtb.toInt()} ETB) placed.",
            type = "SNACK",
            referenceId = orderRef
        )

        confirmedSnacksSnapshot = selectedSnacksList
        confirmedTotalEtb = totalAmountEtb
        activeChapaUrl = null
        cartQuantities.clear()
        isConfirmed = true
        return Result.success(Unit)
    }

    if (activeChapaUrl != null) {
        ChapaPaymentScreen(
            checkoutUrl = activeChapaUrl.orEmpty(),
            onVerifyAndComplete = { verifyAndSaveSnackOrder() },
            onBackClick = { activeChapaUrl = null },
            modifier = modifier
        )
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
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
                text = if (!isConfirmed) "Snack Cart" else "Order Confirmed",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.size(40.dp))
        }

        if (!isConfirmed) {
            // ==================== CART VIEW ====================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Your Items",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "$totalItemCount item${if (totalItemCount != 1) "s" else ""}",
                    style = MaterialTheme.typography.labelMedium,
                    color = extendedColors.onSurfaceMuted
                )
            }

            if (selectedSnacksList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Your snack cart is empty.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = extendedColors.onSurfaceMuted
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    selectedSnacksList.forEach { (snack, qty) ->
                        SnackCard(
                            title = snack.name,
                            category = snack.category,
                            priceEtb = snack.priceEtb,
                            imageUrl = snack.imageUrl,
                            quantity = qty,
                            isGrid = false,
                            onQuantityChange = { newQty ->
                                if (newQty <= 0) cartQuantities.remove(snack.id)
                                else cartQuantities[snack.id] = newQty
                            },
                            onRemoveClick = { cartQuantities.remove(snack.id) }
                        )
                    }
                }
            }

            // Linked Movie Ticket / Pickup Details Card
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
                    Text(
                        text = if (linkedTicket != null) "Linked Movie Ticket" else "Pickup Details",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    if (linkedTicket != null) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = linkedTicket.bookingReference,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = extendedColors.goldPrimary
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(extendedColors.border)
                )

                if (linkedTicket != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Selected Cinema",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extendedColors.onSurfaceMuted
                                )
                                Text(
                                    text = "${linkedTicket.cinemaName} · ${linkedTicket.cinemaLocation}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Showtime",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extendedColors.onSurfaceMuted
                                )
                                Text(
                                    text = "${linkedTicket.date} · ${linkedTicket.time}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Booking Reference",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extendedColors.onSurfaceMuted
                                )
                                Text(
                                    text = "${linkedTicket.bookingReference} (${linkedTicket.seatsSummary})",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "F&B Delivery Method",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extendedColors.onSurfaceMuted
                                )
                                Text(
                                    text = effectiveDeliveryLabel,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = extendedColors.goldPrimary
                                )
                            }
                        }
                    }
                } else {
                    Text(
                        text = "No active movie ticket linked. Your order will be prepared for pickup at the cinema snack counter.",
                        style = MaterialTheme.typography.bodySmall,
                        color = extendedColors.onSurfaceMuted
                    )
                }
            }

            // Order Price Breakdown Card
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

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Items Subtotal", style = MaterialTheme.typography.bodyMedium, color = extendedColors.onSurfaceMuted)
                    Text(text = "${itemsSubtotal.toInt()} ETB", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurface)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Service Fee", style = MaterialTheme.typography.bodyMedium, color = extendedColors.onSurfaceMuted)
                    Text(text = "${serviceFee.toInt()} ETB", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurface)
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(extendedColors.border)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Total Price",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${totalAmountEtb.toInt()} ETB",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = extendedColors.goldPrimary
                    )
                }
            }

            if (!paymentError.isNullOrBlank()) {
                Text(
                    text = paymentError.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = extendedColors.error,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(extendedColors.error.copy(alpha = 0.12f))
                        .border(1.dp, extendedColors.error.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                        .padding(12.dp)
                )
            }

            // Checkout Action Button
            PrimaryButton(
                text = "Pay ${totalAmountEtb.toInt()} ETB via Chapa",
                onClick = { startChapaCheckout() },
                enabled = totalItemCount > 0 && !isInitiatingPayment,
                isLoading = isInitiatingPayment,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            // ==================== CONFIRMED VIEW ====================
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(extendedColors.success.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = extendedColors.success,
                        modifier = Modifier.size(44.dp)
                    )
                }

                Text(
                    text = "Snack Order Confirmed!",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "Order $orderRef · $orderNumber has been sent to the cinema counter.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = extendedColors.onSurfaceMuted,
                    textAlign = TextAlign.Center
                )
            }

            val receiptSnacks = confirmedSnacksSnapshot.ifEmpty { selectedSnacksList }
            val receiptTotalEtb = if (confirmedTotalEtb > 0.0) confirmedTotalEtb else totalAmountEtb
            val itemsLine = receiptSnacks.joinToString(", ") { (snack, qty) -> "${qty}x ${snack.name}" }
            val qrPayload = """
                CINETIX SNACK VOUCHER
                Order: $orderRef ($orderNumber)
                Booking: ${linkedTicket?.bookingReference ?: "Counter Pickup"}
                Cinema: ${linkedTicket?.cinemaName ?: "Cinema Snack Counter"}
                Delivery: $effectiveDeliveryLabel
                Items: $itemsLine
                Total Paid: ${receiptTotalEtb.toInt()} ETB
            """.trimIndent()
            val qrBitmap = remember(qrPayload) { QrCodeGenerator.generateCleanQrCode(qrPayload, 512) }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, extendedColors.goldPrimary, RoundedCornerShape(20.dp))
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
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
                            imageVector = Icons.Default.Storefront,
                            contentDescription = null,
                            tint = extendedColors.goldPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Counter Voucher",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(extendedColors.goldPrimary.copy(alpha = 0.2f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "SENT TO COUNTER",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = extendedColors.goldPrimary
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    qrBitmap?.let { bmp ->
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Snack QR Code",
                            modifier = Modifier.matchParentSize()
                        )
                    }
                }

                if (itemsLine.isNotBlank()) {
                    Text(
                        text = "$itemsLine · ${receiptTotalEtb.toInt()} ETB",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = extendedColors.goldPrimary,
                        textAlign = TextAlign.Center
                    )
                }

                Text(
                    text = if (linkedTicket != null) {
                        "Show this QR code at the ${linkedTicket.cinemaName} snack counter or to your seat attendant."
                    } else {
                        "Show this QR code at the cinema snack counter to collect your order."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = extendedColors.onSurfaceMuted,
                    textAlign = TextAlign.Center
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .border(1.dp, extendedColors.border, RoundedCornerShape(10.dp))
                            .clickable {
                                TicketActions.saveTicketQr(context, qrBitmap, orderRef)
                            }
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = null,
                            tint = extendedColors.goldPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = " Save QR",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .border(1.dp, extendedColors.border, RoundedCornerShape(10.dp))
                            .clickable {
                                TicketActions.shareTicket(context, qrPayload, orderRef)
                            }
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = null,
                            tint = extendedColors.goldPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = " Share",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (linkedTicket != null) {
                PrimaryButton(
                    text = "View Digital Ticket",
                    onClick = onViewTicketsClick,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(1.dp, extendedColors.border, RoundedCornerShape(12.dp))
                    .clickable { onContinueShoppingClick() }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Order More Snacks",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
