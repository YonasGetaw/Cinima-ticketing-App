package com.example.cinetix.presentation.snacks

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.CheckCircle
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.cinetix.core.components.CineTixIconButton
import com.example.cinetix.core.components.PrimaryButton
import com.example.cinetix.core.components.SnackCard
import com.example.cinetix.core.theme.extendedColors
import com.example.cinetix.data.repository.MockDataRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SnackCartScreen(
    initialCartItems: Map<String, Int>,
    onOrderPlaced: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extendedColors = MaterialTheme.extendedColors
    val coroutineScope = rememberCoroutineScope()

    val cartQuantities = remember { mutableStateMapOf<String, Int>().apply { putAll(initialCartItems) } }
    var isLoading by remember { mutableStateOf(false) }
    var isOrderConfirmed by remember { mutableStateOf(false) }

    val selectedSnacksList = cartQuantities.entries.mapNotNull { (id, qty) ->
        val snack = MockDataRepository.sampleSnacks.firstOrNull { it.id == id }
        if (snack != null && qty > 0) snack to qty else null
    }

    val totalAmountEtb = selectedSnacksList.sumOf { (snack, qty) -> snack.priceEtb * qty }

    fun placeOrder() {
        isLoading = true
        coroutineScope.launch {
            delay(1200)
            isLoading = false
            isOrderConfirmed = true
            com.example.cinetix.data.repository.NotificationRepository.addNotification(
                title = "Snack Order Confirmed!",
                message = "Your order of ${selectedSnacksList.sumOf { it.second }} item(s) (${totalAmountEtb.toInt()} ETB) is ready for pickup at the counter.",
                targetRoute = com.example.cinetix.navigation.NavRoutes.SNACKS
            )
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
                text = "Snack Cart Summary",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.size(40.dp))
        }

        if (isOrderConfirmed) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, extendedColors.border, RoundedCornerShape(16.dp))
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = extendedColors.success,
                    modifier = Modifier.size(56.dp)
                )

                Text(
                    text = "Snack Order Confirmed!",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "Your snacks will be freshly prepared and ready for pick-up at the cinema counter.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = extendedColors.onSurfaceMuted
                )

                PrimaryButton(
                    text = "Back to Home",
                    onClick = onOrderPlaced
                )
            }
        } else if (selectedSnacksList.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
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
                        onQuantityChange = { newQty ->
                            if (newQty <= 0) {
                                cartQuantities.remove(snack.id)
                            } else {
                                cartQuantities[snack.id] = newQty
                            }
                        }
                    )
                }
            }

            // Total Summary Card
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
                        text = "Total Snack Order",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = "${totalAmountEtb.toInt()} ETB",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = extendedColors.goldPrimary
                    )
                }

                PrimaryButton(
                    text = "Place Snack Order (${totalAmountEtb.toInt()} ETB)",
                    onClick = { placeOrder() },
                    isLoading = isLoading
                )
            }
        }
    }
}
