package com.example.cinetix.core.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.cinetix.core.theme.extendedColors
import com.example.cinetix.core.utils.ErrorContext
import com.example.cinetix.core.utils.toUserFriendlyMessage
import com.example.cinetix.domain.model.Movie
import kotlinx.coroutines.launch

@Composable
fun RateMovieDialog(
    movie: Movie,
    verifiedBookingRef: String,
    onDismiss: () -> Unit,
    onSubmitRating: suspend (Double, String) -> Result<Unit>,
    modifier: Modifier = Modifier
) {
    val extendedColors = MaterialTheme.extendedColors
    val coroutineScope = rememberCoroutineScope()
    var selectedRating by remember { mutableDoubleStateOf(5.0) }
    var reviewComment by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = modifier
                .fillMaxWidth(0.95f)
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, extendedColors.border, RoundedCornerShape(20.dp))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Rate & Review Movie",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = movie.title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = extendedColors.goldPrimary
                    )
                }

                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Verified Ticket Buyer Badge
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(extendedColors.success.copy(alpha = 0.12f))
                    .border(1.dp, extendedColors.success.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Verified,
                    contentDescription = null,
                    tint = extendedColors.success,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Verified Ticket Buyer ($verifiedBookingRef)",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = extendedColors.success
                )
            }

            // 5 Star Rating Selector
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Tap stars to rate:",
                    style = MaterialTheme.typography.labelMedium,
                    color = extendedColors.onSurfaceMuted
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    (1..5).forEach { starIndex ->
                        val isStarred = starIndex <= selectedRating.toInt()
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Star $starIndex",
                            tint = if (isStarred) extendedColors.goldPrimary else extendedColors.border,
                            modifier = Modifier
                                .size(36.dp)
                                .clickable { selectedRating = starIndex.toDouble() }
                        )
                    }
                }

                Text(
                    text = "${selectedRating.toInt()} / 5 Stars",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = extendedColors.goldPrimary
                )
            }

            // Review Comment Field
            OutlinedTextField(
                value = reviewComment,
                onValueChange = { reviewComment = it },
                placeholder = {
                    Text(
                        text = "Share your review with the CineTix community...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = extendedColors.onSurfaceMuted
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 4,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = extendedColors.goldPrimary,
                    unfocusedBorderColor = extendedColors.border
                )
            )

            if (!errorMessage.isNullOrBlank()) {
                Text(
                    text = errorMessage.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = extendedColors.error,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(extendedColors.error.copy(alpha = 0.12f))
                        .border(1.dp, extendedColors.error.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                        .padding(10.dp)
                )
            }

            // Submit Button
            PrimaryButton(
                text = if (isSubmitting) "Submitting..." else "Submit Rating & Review",
                enabled = !isSubmitting,
                isLoading = isSubmitting,
                onClick = {
                    if (isSubmitting) return@PrimaryButton
                    isSubmitting = true
                    errorMessage = null
                    coroutineScope.launch {
                        onSubmitRating(selectedRating, reviewComment).onFailure { err ->
                            errorMessage = err.toUserFriendlyMessage(
                                ErrorContext.BOOKING,
                                "Unable to submit rating right now. Please try again."
                            )
                        }
                        isSubmitting = false
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
