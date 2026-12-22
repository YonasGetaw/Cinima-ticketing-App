package com.example.cinetix.core.components

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.cinetix.core.theme.extendedColors
import com.example.cinetix.domain.model.Movie

fun extractYouTubeVideoId(url: String?): String? {
    val trimmed = url?.trim().orEmpty()
    if (trimmed.isEmpty()) return null
    val id = when {
        trimmed.contains("v=") -> trimmed.substringAfter("v=").substringBefore("&")
        trimmed.contains("youtu.be/") -> trimmed.substringAfter("youtu.be/").substringBefore("?").substringBefore("/")
        trimmed.contains("embed/") -> trimmed.substringAfter("embed/").substringBefore("?").substringBefore("/")
        trimmed.contains("shorts/") -> trimmed.substringAfter("shorts/").substringBefore("?").substringBefore("/")
        trimmed.contains("live/") -> trimmed.substringAfter("live/").substringBefore("?").substringBefore("/")
        !trimmed.startsWith("http", ignoreCase = true) -> trimmed
        else -> ""
    }.trim()
    return id.takeIf { it.isNotEmpty() }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun YouTubeTrailerDialog(
    movie: Movie,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val extendedColors = MaterialTheme.extendedColors
    val rawUrl = movie.trailerUrl?.trim().orEmpty()
    val videoId = remember(rawUrl) { extractYouTubeVideoId(rawUrl) }
    val watchUrl = remember(rawUrl, videoId) {
        when {
            videoId != null -> "https://www.youtube.com/watch?v=$videoId"
            rawUrl.startsWith("http", ignoreCase = true) -> rawUrl
            else -> ""
        }
    }

    var isLoading by remember { mutableStateOf(true) }
    var activeWebView by remember { mutableStateOf<WebView?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            activeWebView?.apply {
                onPause()
                loadUrl("about:blank")
                destroy()
            }
            activeWebView = null
        }
    }

    val embedHtml = remember(videoId, rawUrl) {
        val playerElement = when {
            videoId != null -> """
                <iframe src="https://www.youtube-nocookie.com/embed/$videoId?autoplay=1&playsinline=1&rel=0&modestbranding=1&enablejsapi=1&origin=https://www.youtube-nocookie.com"
                        allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; fullscreen"
                        allowfullscreen></iframe>
            """.trimIndent()
            rawUrl.startsWith("http", ignoreCase = true) -> """
                <video src="$rawUrl" controls autoplay playsinline style="width:100%;height:100%;object-fit:contain;"></video>
            """.trimIndent()
            else -> ""
        }
        """
        <!DOCTYPE html>
        <html>
        <head>
            <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
            <style>
                html, body { margin: 0; padding: 0; background-color: #000000; width: 100%; height: 100%; overflow: hidden; }
                iframe, video { width: 100%; height: 100%; border: none; display: block; }
            </style>
        </head>
        <body>$playerElement</body>
        </html>
        """.trimIndent()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, extendedColors.border, RoundedCornerShape(20.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Official Movie Trailer",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = extendedColors.goldPrimary
                    )
                    Text(
                        text = movie.title + (movie.titleAmharic?.let { " · $it" } ?: ""),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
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

            // Embedded In-App Video Player
            if (videoId == null && !rawUrl.startsWith("http", ignoreCase = true)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No trailer URL available for this movie.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    AndroidView(
                        factory = { ctx ->
                            WebView(ctx).apply {
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.mediaPlaybackRequiresUserGesture = false
                                settings.useWideViewPort = true
                                settings.loadWithOverviewMode = true
                                settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                                webChromeClient = WebChromeClient()
                                webViewClient = object : WebViewClient() {
                                    override fun onPageFinished(view: WebView?, url: String?) {
                                        super.onPageFinished(view, url)
                                        isLoading = false
                                    }
                                }
                                loadDataWithBaseURL(
                                    "https://www.youtube-nocookie.com",
                                    embedHtml,
                                    "text/html",
                                    "UTF-8",
                                    null
                                )
                                activeWebView = this
                            }
                        },
                        modifier = Modifier.matchParentSize()
                    )

                    if (isLoading) {
                        CircularProgressIndicator(
                            color = extendedColors.goldPrimary,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }

                if (watchUrl.isNotBlank()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(watchUrl)))
                                }
                            }
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = null,
                            tint = extendedColors.onSurfaceMuted,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "  Having trouble? Open in YouTube",
                            style = MaterialTheme.typography.labelSmall,
                            color = extendedColors.onSurfaceMuted
                        )
                    }
                }
            }
        }
    }
}
