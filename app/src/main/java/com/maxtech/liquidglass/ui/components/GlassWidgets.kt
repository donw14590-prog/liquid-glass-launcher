package com.maxtech.liquidglass.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maxtech.liquidglass.model.BatteryWidgetState
import com.maxtech.liquidglass.model.NowPlayingState
import com.maxtech.liquidglass.model.WeatherWidgetState
import com.maxtech.liquidglass.shader.liquidGlass
import com.maxtech.liquidglass.ui.theme.IosAccentPreset

@Composable
fun GlassWeatherWidget(
    weather: WeatherWidgetState,
    accent: IosAccentPreset,
    performanceMode: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .liquidGlass(
                cornerRadius = 28.dp,
                tintColor = accent.glassTint,
                accentGlow = accent.primaryAccent,
                performanceMode = performanceMode
            )
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = weather.location.uppercase(),
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.sp
            )
            Icon(
                imageVector = Icons.Rounded.Cloud,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "${weather.temperatureC}°",
            color = Color.White,
            fontSize = 36.sp,
            fontWeight = FontWeight.Light
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = weather.condition,
            color = Color.White.copy(alpha = 0.8f),
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = "H:${weather.highC}°  L:${weather.lowC}°",
            color = Color.White.copy(alpha = 0.65f),
            fontSize = 11.sp
        )
    }
}

@Composable
fun GlassBatteryWidget(
    battery: BatteryWidgetState,
    accent: IosAccentPreset,
    performanceMode: Boolean,
    modifier: Modifier = Modifier
) {
    val barColor = if (battery.isCharging) Color(0xFF30D158) else accent.primaryAccent

    Column(
        modifier = modifier
            .liquidGlass(
                cornerRadius = 28.dp,
                tintColor = accent.glassTint,
                accentGlow = accent.primaryAccent,
                performanceMode = performanceMode
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "BATTERY",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.sp
            )
            Icon(
                imageVector = if (battery.isCharging) {
                    Icons.Rounded.BatteryChargingFull
                } else {
                    Icons.Rounded.BatteryStd
                },
                contentDescription = null,
                tint = barColor,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "${battery.percentage}%",
            color = Color.White,
            fontSize = 32.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { (battery.percentage.coerceIn(0, 100)) / 100f },
            color = barColor,
            trackColor = Color.White.copy(alpha = 0.2f),
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
        )
    }
}

@Composable
fun GlassMusicWidget(
    nowPlaying: NowPlayingState,
    accent: IosAccentPreset,
    performanceMode: Boolean,
    onTogglePlay: () -> Unit,
    onOpenMusic: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .liquidGlass(
                cornerRadius = 24.dp,
                tintColor = accent.glassTint,
                accentGlow = accent.primaryAccent,
                performanceMode = performanceMode
            )
            .clickable { onOpenMusic() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.MusicNote,
            contentDescription = null,
            tint = accent.primaryAccent,
            modifier = Modifier.size(28.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = nowPlaying.trackTitle,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = nowPlaying.artistName,
                color = Color.White.copy(alpha = 0.72f),
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = if (nowPlaying.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
            contentDescription = "Play or Pause",
            tint = Color.White,
            modifier = Modifier
                .size(28.dp)
                .clickable { onTogglePlay() }
        )
    }
}
