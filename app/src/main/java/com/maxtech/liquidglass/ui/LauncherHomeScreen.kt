package com.maxtech.liquidglass.ui

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.accompanist.drawablepainter.rememberDrawablePainter
import com.maxtech.liquidglass.data.AppInfo
import com.maxtech.liquidglass.model.BatteryWidgetState
import com.maxtech.liquidglass.model.NowPlayingState
import com.maxtech.liquidglass.model.WeatherWidgetState
import com.maxtech.liquidglass.shader.liquidGlass
import com.maxtech.liquidglass.ui.components.AppLibraryPage
import com.maxtech.liquidglass.ui.components.GlassBatteryWidget
import com.maxtech.liquidglass.ui.components.GlassMusicWidget
import com.maxtech.liquidglass.ui.components.GlassWeatherWidget
import com.maxtech.liquidglass.ui.theme.IosAccentPreset
import com.maxtech.liquidglass.wallpaper.DepthWallpaperCanvas
import com.maxtech.liquidglass.wallpaper.DepthWallpaperLayers
import kotlinx.coroutines.launch

@Composable
fun LauncherHomeScreen(
    apps: List<AppInfo>,
    wallpaperLayers: DepthWallpaperLayers?,
    batteryState: BatteryWidgetState,
    weatherState: WeatherWidgetState,
    nowPlaying: NowPlayingState,
    onSelectWallpaperBitmap: (Bitmap) -> Unit,
    onLaunchApp: (String) -> Unit,
    onToggleMusic: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(pageCount = { 2 })

    var selectedAccent by remember { mutableStateOf(IosAccentPreset.IOS_BLUE) }
    var performanceMode by remember { mutableStateOf(false) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        // Handled in MainActivity via content resolver or callback
    }

    DepthWallpaperCanvas(
        layers = wallpaperLayers,
        accentColor = selectedAccent.primaryAccent
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                if (page == 0) {
                    HomeWidgetsAndAppsPage(
                        apps = apps.take(8),
                        batteryState = batteryState,
                        weatherState = weatherState,
                        nowPlaying = nowPlaying,
                        accent = selectedAccent,
                        performanceMode = performanceMode,
                        onLaunchApp = onLaunchApp,
                        onToggleMusic = onToggleMusic,
                        onCycleAccent = {
                            val values = IosAccentPreset.entries
                            selectedAccent = values[(values.indexOf(selectedAccent) + 1) % values.size]
                        },
                        onTogglePerformance = {
                            performanceMode = !performanceMode
                        },
                        onOpenAppLibrary = {
                            scope.launch { pagerState.animateScrollToPage(1) }
                        }
                    )
                } else {
                    AppLibraryPage(
                        apps = apps,
                        accent = selectedAccent,
                        performanceMode = performanceMode,
                        onLaunchApp = onLaunchApp
                    )
                }
            }

            BottomGlassDock(
                dockApps = apps.take(4),
                accent = selectedAccent,
                performanceMode = performanceMode,
                onLaunchApp = onLaunchApp,
                onOpenAppLibrary = {
                    scope.launch { pagerState.animateScrollToPage(1) }
                }
            )
        }
    }
}

@Composable
private fun HomeWidgetsAndAppsPage(
    apps: List<AppInfo>,
    batteryState: BatteryWidgetState,
    weatherState: WeatherWidgetState,
    nowPlaying: NowPlayingState,
    accent: IosAccentPreset,
    performanceMode: Boolean,
    onLaunchApp: (String) -> Unit,
    onToggleMusic: () -> Unit,
    onCycleAccent: () -> Unit,
    onTogglePerformance: () -> Unit,
    onOpenAppLibrary: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp)
            .padding(top = 185.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            GlassWeatherWidget(
                weather = weatherState,
                accent = accent,
                performanceMode = performanceMode,
                modifier = Modifier.weight(1f)
            )
            GlassBatteryWidget(
                battery = batteryState,
                accent = accent,
                performanceMode = performanceMode,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        GlassMusicWidget(
            nowPlaying = nowPlaying,
            accent = accent,
            performanceMode = performanceMode,
            onTogglePlay = onToggleMusic,
            onOpenMusic = {
                apps.firstOrNull {
                    it.label.contains("music", ignoreCase = true) ||
                        it.label.contains("audiomack", ignoreCase = true) ||
                        it.label.contains("spotify", ignoreCase = true)
                }?.let { onLaunchApp(it.packageName) }
            }
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            QuickGlassPill(
                label = selectedAccent.displayName,
                icon = Icons.Rounded.Palette,
                accent = accent,
                performanceMode = performanceMode,
                onClick = onCycleAccent,
                modifier = Modifier.weight(1f)
            )
            QuickGlassPill(
                label = if (performanceMode) "Smooth Mode" else "Full Glass",
                icon = Icons.Rounded.Speed,
                accent = accent,
                performanceMode = performanceMode,
                onClick = onTogglePerformance,
                modifier = Modifier.weight(1f)
            )
            QuickGlassPill(
                label = "All Apps",
                icon = Icons.Rounded.Apps,
                accent = accent,
                performanceMode = performanceMode,
                onClick = onOpenAppLibrary,
                modifier = Modifier.weight(0.85f)
            )
        }
    }
}

@Composable
private fun QuickGlassPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: IosAccentPreset,
    performanceMode: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .liquidGlass(
                cornerRadius = 18.dp,
                blurRadius = 24f,
                tintColor = accent.glassTint,
                accentGlow = accent.primaryAccent,
                performanceMode = performanceMode
            )
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.size(5.dp))
        Text(
            text = label,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun BottomGlassDock(
    dockApps: List<AppInfo>,
    accent: IosAccentPreset,
    performanceMode: Boolean,
    onLaunchApp: (String) -> Unit,
    onOpenAppLibrary: () -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 18.dp)
            .liquidGlass(
                cornerRadius = 32.dp,
                blurRadius = 40f,
                tintColor = accent.glassTint,
                accentGlow = accent.primaryAccent,
                performanceMode = performanceMode
            )
            .padding(horizontal = 12.dp, vertical = 12.dp)
    ) {
        dockApps.forEach { app ->
            Image(
                painter = rememberDrawablePainter(drawable = app.icon),
                contentDescription = app.label,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onLaunchApp(app.packageName) }
            )
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable { onOpenAppLibrary() }
        ) {
            Icon(
                imageVector = Icons.Rounded.Wallpaper,
                contentDescription = "App Library",
                tint = Color.White,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}
