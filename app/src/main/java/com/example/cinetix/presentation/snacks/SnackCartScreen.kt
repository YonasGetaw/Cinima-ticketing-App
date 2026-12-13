package com.example.cinetix.presentation.snacks

import android.graphics.Bitmap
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
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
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
import com.example.cinetix.core.components.CineTixIconButton
import com.example.cinetix.core.components.PrimaryButton
import com.example.cinetix.core.components.SnackCard
import com.example.cinetix.core.network.SupabaseClientModule
import com.example.cinetix.core.theme.extendedColors
import com.example.cinetix.core.utils.QrCodeGenerator
import com.example.cinetix.data.api.SnackOrderDto
import com.example.cinetix.data.repository.MockDataRepository
import com.example.cinetix.domain.model.SnackOrderItem
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID

@Composable
fun SnackCartScreen(
    initialCartItems: Map<String, Int>,
    onViewTicketsClick: () -> Unit,
    onContinueShoppingClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extendedColors = MaterialTheme.extendedColors
    val coroutineScope = rememberCoroutineScope()

    val liveSnacks by MockDataRepository.snacksFlow.collectAsStateWithLifecycle()
    val snacksSource = if (liveSnacks.isNotEmpty()) liveSnacks else MockDataRepository.sampleSnacks

    val cartQuantities = remember(initialCartItems) {
        mutableStateMapOf<String, Int>().apply {
            putAll(initialCartItems)
        }
    }

    var currentViewMode by remember { mutableStateOf("cart") } // "cart" or "confirm"
    var isProcessingPayment by remember { mutableStateOf(false) }

    val selectedSnacksList = cartQuantities.entries.mapNotNull { (id, qty) ->
        val snack = snacksSource.firstOrNull { it.id == id } ?: MockDataRepository.sampleSnacks.firstOrNull { it.id == id }
        if (snack != null && qty > 0) snack to qty else null
    }

    val totalItemCount = cartQuantities.values.sum()
    val itemsSubtotal = selectedSnacksList.sumOf { (snack, qty) -> snack.priceEtb * qty }
    val serviceFee = if (itemsSubtotal > 0) 15.0 else 0.0
    val totalAmountEtb = itemsSubtotal + serviceFee

    val orderRef = remember { "SNK-${(10000..99999).random()}" }
    val orderNumber = "#" + orderRef.takeLast(3)
    val linkedBookingRef = "CTX-84920"

    fun handleConfirmOrder() {
        isProcessingPayment = true
        coroutineScope.launch {
            // Chapa Payment simulation
            delay(1200)
            isProcessingPayment = false

            // Attach purchased snacks to ticket in repository
            val snackOrderItems = selectedSnacksList.map { (snack, qty) -> SnackOrderItem(snack, qty) }
            MockDataRepository.attachSnacksToBookingRef(linkedBookingRef, snackOrderItems)

            // Sync to Supabase 'snack_orders' table for Admin visibility
            val orderId = "ord_" + UUID.randomUUID().toString().take(8)
            val itemsSummary = selectedSnacksList.joinToString(", ") { (snack, qty) -> "${qty}x ${snack.name}" }
            val authUser = SupabaseClientModule.client.auth.currentUserOrNull()

            try {
                val snackOrderDto = SnackOrderDto(
                    id = orderId,
                    orderReference = orderRef,
                    userId = authUser?.id,
                    bookingReference = null,
                    itemsSummary = itemsSummary,
                    totalPriceEtb = totalAmountEtb,
                    status = "PENDING"
                )
                SupabaseClientModule.client.from("snack_orders").insert(snackOrderDto)
                Log.d("SnackCart", "Snack order successfully inserted into Supabase: $orderRef")
            } catch (e: Exception) {
                Log.e("SnackCart", "Error inserting snack_order into Supabase: ${e.message}", e)
                try {
                    val fallbackSnackOrderDto = SnackOrderDto(
                        id = orderId,
                        orderReference = orderRef,
                        userId = null,
                        bookingReference = null,
                        itemsSummary = itemsSummary,
                        totalPriceEtb = totalAmountEtb,
                        status = "PENDING"
                    )
                    SupabaseClientModule.client.from("snack_orders").insert(fallbackSnackOrderDto)
                } catch (e2: Exception) {
                    Log.e("SnackCart", "Fallback snack_order insert notice: ${e2.message}")
                }
            }

            // Switch view to confirmed state
            currentViewMode = "confirm"
        }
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CineTixIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    onClick = onBackClick,
                    contentDescription = "Back"
                )

                Text(
                    text = if (currentViewMode == "cart") "Snack Cart" else "Order Confirmed",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // View State Switcher Pill (Cart vs Confirmed Preview)
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, extendedColors.border, CircleShape)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (currentViewMode == "cart") extendedColors.goldPrimary else MaterialTheme.colorScheme.surface)
                        .clickable { currentViewMode = "cart" }
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Cart",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (currentViewMode == "cart") MaterialTheme.colorScheme.onPrimary else extendedColors.onSurfaceMuted
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (currentViewMode == "confirm") extendedColors.goldPrimary else MaterialTheme.colorScheme.surface)
                        .clickable { currentViewMode = "confirm" }
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Confirmed",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (currentViewMode == "confirm") MaterialTheme.colorScheme.onPrimary else extendedColors.onSurfaceMuted
                    )
                }
            }
        }

        // Processing / Loading State overlay
        if (isProcessingPayment) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CircularProgressIndicator(
                    color = extendedColors.goldPrimary,
                    modifier = Modifier.size(48.dp)
                )

                Text(
                    text = "Connecting to Chapa Payment Gateway...",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )

                Text(
                    text = "Processing ${totalAmountEtb.toInt()} ETB for your snack order.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = extendedColors.onSurfaceMuted
                )
            }
        } else if (currentViewMode == "cart") {
            // ==================== CART VIEW ====================

            // Your Items Header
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

            // Items List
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

            // Linked Movie Ticket Card (Connected to Existing Movie Ticket)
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
                        text = "Linked Movie Ticket",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = linkedBookingRef,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = extendedColors.goldPrimary
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(extendedColors.border)
                )

                // 2x2 Metadata Grid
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
                                text = "Edna Mall Cinema · Bole",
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
                                text = "Sat, Dec 5 · 17:45",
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
                                text = "$linkedBookingRef (F4, F5)",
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
                                text = "Express Seat Delivery",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = extendedColors.goldPrimary
                            )
                        }
                    }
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

            // Checkout Action Button
            PrimaryButton(
                text = "Pay ${totalAmountEtb.toInt()} ETB via Chapa",
                onClick = { handleConfirmOrder() },
                enabled = totalItemCount > 0,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            // ==================== CONFIRMED VIEW ====================

            // Big Success Header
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

            // Digital QR Voucher Card
            val qrBitmap = remember(orderRef) { QrCodeGenerator.generateCleanQrCode("CINETIX_SNACK:$orderRef", 512) }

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
                            text = "READY AT COUNTER",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = extendedColors.goldPrimary
                        )
                    }
                }

                // QR Code Image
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

                Text(
                    text = "Show this QR code at the Edna Mall Cinema snack counter or to your seat attendant.",
                    style = MaterialTheme.typography.bodySmall,
                    color = extendedColors.onSurfaceMuted,
                    textAlign = TextAlign.Center
                )
            }

            // Action Buttons
            PrimaryButton(
                text = "View Digital Ticket",
                onClick = onViewTicketsClick,
                modifier = Modifier.fillMaxWidth()
            )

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
