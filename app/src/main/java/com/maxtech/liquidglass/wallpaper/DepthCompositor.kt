package com.maxtech.liquidglass.wallpaper

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Composable
fun DepthWallpaperCanvas(
    layers: DepthWallpaperLayers?,
    parallaxOffsetX: Float = 0f,
    parallaxOffsetY: Float = 0f,
    accentColor: Color,
    uiOverlay: @Composable () -> Unit
) {
    val timeText = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))

    Box(modifier = Modifier.fillMaxSize()) {
        layers?.background?.let { bg ->
            Image(
                bitmap = bg.asImageBitmap(),
                contentDescription = "Wallpaper Background",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = 1.06f
                        scaleY = 1.06f
                        translationX = parallaxOffsetX * 0.4f
                        translationY = parallaxOffsetY * 0.4f
                    }
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 64.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Text(
                text = timeText,
                fontSize = 96.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = 0.92f),
                letterSpacing = (-3).sp
            )
        }

        layers?.foregroundSubject?.let { subject ->
            Image(
                bitmap = subject.asImageBitmap(),
                contentDescription = "Wallpaper Foreground Subject",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = 1.06f
                        scaleY = 1.06f
                        translationX = parallaxOffsetX
                        translationY = parallaxOffsetY
                    }
            )
        }

        uiOverlay()
    }
}
