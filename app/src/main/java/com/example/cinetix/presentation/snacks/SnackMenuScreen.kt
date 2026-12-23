package com.example.cinetix.presentation.snacks

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.EventSeat
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.cinetix.core.components.CineTixPullToRefreshBox
import com.example.cinetix.core.components.SnackCard
import com.example.cinetix.core.di.CineTixContainer
import com.example.cinetix.core.theme.extendedColors
import com.example.cinetix.domain.model.Snack
import com.example.cinetix.domain.model.TicketStatus
import kotlinx.coroutines.launch

@Composable
fun SnackMenuScreen(
    onNavigateCart: (Map<String, Int>, String) -> Unit,
    modifier: Modifier = Modifier,
    cartQuantities: SnapshotStateMap<String, Int> = remember { mutableStateMapOf() },
    selectedOrderOption: String = "counter",
    onOrderOptionChange: (String) -> Unit = {}
) {
    val extendedColors = MaterialTheme.extendedColors
    val movieRepository = CineTixContainer.movieRepository
    val snacksList by movieRepository.snacks.collectAsStateWithLifecycle()
    val userTickets by movieRepository.userTickets.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        movieRepository.fetchHomeData()
    }
    val activeTicket = remember(userTickets) {
        userTickets.firstOrNull { it.status == TicketStatus.UPCOMING }
    }

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var localOrderOption by remember(selectedOrderOption) { mutableStateOf(selectedOrderOption) }
    var isRefreshing by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    val categories = remember(snacksList) {
        val dynamicCats = snacksList.map { it.category.trim() }.filter { it.isNotBlank() }.distinct()
        val defaults = if (dynamicCats.isNotEmpty()) dynamicCats else listOf("Popcorn", "Beverages", "Combos", "Sweets")
        listOf("All") + defaults
    }

    val filteredSnacks = remember(selectedCategory, searchQuery, snacksList) {
        snacksList.filter { snack ->
            val matchesCat = selectedCategory == "All" || snack.category.equals(selectedCategory, ignoreCase = true)
            val matchesQuery = searchQuery.isBlank() ||
                    snack.name.contains(searchQuery, ignoreCase = true) ||
                    snack.description.contains(searchQuery, ignoreCase = true)
            matchesCat && matchesQuery
        }
    }

    val totalItemCount = cartQuantities.values.sum()
    val cartItemsList = cartQuantities.entries.mapNotNull { (id, qty) ->
        val snack = snacksList.firstOrNull { it.id == id }
        if (snack != null && qty > 0) snack to qty else null
    }
    val totalAmountEtb = cartItemsList.sumOf { (snack, qty) -> snack.priceEtb * qty }

    CineTixPullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = {
            if (!isRefreshing) {
                coroutineScope.launch {
                    isRefreshing = true
                    try {
                        movieRepository.fetchHomeData()
                    } finally {
                        isRefreshing = false
                    }
                }
            }
        },
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
        // Top Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Snacks & Drinks",
                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, extendedColors.border, CircleShape)
                        .clickable { onNavigateCart(cartQuantities.toMap(), localOrderOption) }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (totalItemCount > 0) "$totalItemCount in cart" else "View Cart",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = extendedColors.goldPrimary
                    )
                }
            }
        }

        // Search Bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = "Search popcorn, drinks, sambusa...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = extendedColors.onSurfaceMuted
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = extendedColors.onSurfaceMuted
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = extendedColors.goldPrimary,
                    unfocusedBorderColor = extendedColors.border,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Category Filter Row
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { category ->
                    val isSelected = selectedCategory == category
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isSelected) extendedColors.goldPrimary else MaterialTheme.colorScheme.surface)
                            .border(
                                1.dp,
                                if (isSelected) extendedColors.goldPrimary else extendedColors.border,
                                CircleShape
                            )
                            .clickable { selectedCategory = category }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = category,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else extendedColors.onSurfaceMuted
                        )
                    }
                }
            }
        }

        // Product Cards Grid (2 columns in pairs)
        items(filteredSnacks.chunked(2)) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { snack ->
                    val qty = cartQuantities[snack.id] ?: 0
                    SnackCard(
                        title = snack.name,
                        category = snack.category,
                        description = snack.description,
                        priceEtb = snack.priceEtb,
                        imageUrl = snack.imageUrl,
                        quantity = qty,
                        isGrid = true,
                        onQuantityChange = { newQty ->
                            if (newQty <= 0) {
                                cartQuantities.remove(snack.id)
                            } else {
                                cartQuantities[snack.id] = newQty
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        // Order Options Section
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Order Options",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Option 1: Collect at Counter
                    val isCounter = localOrderOption == "counter"
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(
                                2.dp,
                                if (isCounter) extendedColors.goldPrimary else extendedColors.border,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                localOrderOption = "counter"
                                onOrderOptionChange("counter")
                            }
                            .padding(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(
                                imageVector = Icons.Default.Storefront,
                                contentDescription = null,
                                tint = if (isCounter) extendedColors.goldPrimary else extendedColors.onSurfaceMuted,
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = "Collect at Counter",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = activeTicket?.cinemaName ?: "Cinema Snack Counter",
                                style = MaterialTheme.typography.bodySmall,
                                color = extendedColors.onSurfaceMuted
                            )
                        }
                    }

                    // Option 2: Deliver to Seat
                    val isSeat = localOrderOption == "seat"
                    val canDeliverToSeat = activeTicket != null
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(
                                if (isSeat) 2.dp else 1.dp,
                                if (isSeat) extendedColors.goldPrimary else extendedColors.border,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable(enabled = canDeliverToSeat) {
                                localOrderOption = "seat"
                                onOrderOptionChange("seat")
                            }
                            .padding(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(
                                imageVector = Icons.Default.EventSeat,
                                contentDescription = null,
                                tint = if (isSeat) extendedColors.goldPrimary else extendedColors.onSurfaceMuted,
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = "Deliver to Seat",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (canDeliverToSeat) MaterialTheme.colorScheme.onSurface else extendedColors.onSurfaceMuted
                            )
                            Text(
                                text = activeTicket?.let { "${it.hall} · ${it.seatsSummary}" } ?: "Requires active ticket",
                                style = MaterialTheme.typography.bodySmall,
                                color = extendedColors.onSurfaceMuted
                            )
                        }
                    }
                }
            }
        }

        // Cart Summary Section
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, extendedColors.border, RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Cart Summary",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "$totalItemCount item${if (totalItemCount != 1) "s" else ""}",
                        style = MaterialTheme.typography.labelMedium,
                        color = extendedColors.onSurfaceMuted
                    )
                }

                if (cartItemsList.isEmpty()) {
                    Text(
                        text = "Your cart is empty. Add snacks above to get started.",
                        style = MaterialTheme.typography.bodySmall,
                        color = extendedColors.onSurfaceMuted
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        cartItemsList.forEach { (snack, qty) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = snack.name,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${snack.priceEtb.toInt()} ETB",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = extendedColors.onSurfaceMuted
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(MaterialTheme.colorScheme.surfaceVariant)
                                            .border(1.dp, extendedColors.border, RoundedCornerShape(6.dp))
                                            .clickable {
                                                val currentQty = cartQuantities[snack.id] ?: 0
                                                if (currentQty <= 1) cartQuantities.remove(snack.id)
                                                else cartQuantities[snack.id] = currentQty - 1
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Remove,
                                            contentDescription = "Decrease",
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }

                                    Text(
                                        text = qty.toString(),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 4.dp)
                                    )

                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(extendedColors.goldPrimary)
                                            .clickable {
                                                val currentQty = cartQuantities[snack.id] ?: 0
                                                cartQuantities[snack.id] = currentQty + 1
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = "Increase",
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(extendedColors.border)
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Subtotal",
                                style = MaterialTheme.typography.bodyMedium,
                                color = extendedColors.onSurfaceMuted
                            )
                            Text(
                                text = "${totalAmountEtb.toInt()} ETB",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Total Amount",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${totalAmountEtb.toInt()} ETB",
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = extendedColors.goldPrimary
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(extendedColors.goldPrimary)
                            .clickable { onNavigateCart(cartQuantities.toMap(), selectedOrderOption) }
                            .padding(vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Continue to Checkout",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }
        }
    }
}
