package com.example.playboxrental.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest

@Composable
fun GameThumbnail(
    imageUrl: String?,
    contentDescription: String,
    size: Dp = 44.dp,
    cornerRadius: Dp = 10.dp,
    placeholderBg: Color = Color(0xFFEEF4FC),
    placeholderTint: Color = Color(0xFF123B83)
) {
    val cleanUrl = imageUrl?.trim()
    val isValidHttp = !cleanUrl.isNullOrBlank() &&
        (cleanUrl.startsWith("http://", ignoreCase = true) ||
            cleanUrl.startsWith("https://", ignoreCase = true))

    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(placeholderBg),
        contentAlignment = Alignment.Center
    ) {
        if (isValidHttp) {
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(cleanUrl)
                    .addHeader(
                        "User-Agent",
                        "PatachiRentalApp/1.0 (Android; PlayboxRental)"
                    )
                    .crossfade(true)
                    .build(),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Icon(
                            imageVector = Icons.Outlined.SportsEsports,
                            contentDescription = null,
                            tint = placeholderTint.copy(alpha = 0.5f),
                            modifier = Modifier.size(size * 0.48f)
                        )
                    }
                },
                error = {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Icon(
                            imageVector = Icons.Outlined.SportsEsports,
                            contentDescription = null,
                            tint = placeholderTint,
                            modifier = Modifier.size(size * 0.48f)
                        )
                    }
                }
            )
        } else {
            Icon(
                imageVector = Icons.Outlined.SportsEsports,
                contentDescription = null,
                tint = placeholderTint,
                modifier = Modifier.size(size * 0.48f)
            )
        }
    }
}
