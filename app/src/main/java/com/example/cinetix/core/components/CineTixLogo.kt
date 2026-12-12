package com.example.cinetix.core.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cinetix.core.theme.extendedColors

@Composable
fun CineTixLogo(
    modifier: Modifier = Modifier,
    iconSize: Dp = 32.dp,
    showText: Boolean = true,
    showTagline: Boolean = false
) {
    val extendedColors = MaterialTheme.extendedColors

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(iconSize + 12.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(extendedColors.goldPrimary)
                    .padding(6.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Movie,
                    contentDescription = "CineTix Logo",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(iconSize)
                )
            }

            if (showText) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Cine",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = (iconSize.value * 0.75).sp
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Tix",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = (iconSize.value * 0.75).sp
                        ),
                        color = extendedColors.goldPrimary
                    )
                }
            }
        }

        if (showTagline) {
            Text(
                text = "Your Cinema, Your Experience.",
                style = MaterialTheme.typography.bodyMedium,
                color = extendedColors.onSurfaceMuted
            )
        }
    }
}
