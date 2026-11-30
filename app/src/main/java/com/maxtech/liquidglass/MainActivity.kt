package com.maxtech.liquidglass

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.os.BatteryManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.maxtech.liquidglass.data.InstalledAppsRepository
import com.maxtech.liquidglass.model.BatteryWidgetState
import com.maxtech.liquidglass.model.NowPlayingState
import com.maxtech.liquidglass.model.WeatherWidgetState
import com.maxtech.liquidglass.ui.LauncherHomeScreen
import com.maxtech.liquidglass.wallpaper.DepthWallpaperEngine
import com.maxtech.liquidglass.wallpaper.DepthWallpaperLayers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val context = LocalContext.current
            val scope = rememberCoroutineScope()
            val appsRepo = remember { InstalledAppsRepository(context) }
            val depthEngine = remember { DepthWallpaperEngine() }

            val apps = remember { appsRepo.loadLaunchableApps() }

            var wallpaperLayers by remember {
                mutableStateOf<DepthWallpaperLayers?>(
                    DepthWallpaperLayers(
                        background = createDefaultLiquidWallpaper(),
                        foregroundSubject = null
                    )
                )
            }

            var batteryState by remember { mutableStateOf(BatteryWidgetState()) }
            val weatherState by remember { mutableStateOf(WeatherWidgetState()) }
            var nowPlaying by remember {
                mutableStateOf(
                    NowPlayingState(
                        trackTitle = "LiquidGlass OS",
                        artistName = "Tap to launch music",
                        isPlaying = false
                    )
                )
            }

            DisposableEffect(context) {
                val receiver = object : BroadcastReceiver() {
                    override fun onReceive(ctx: Context?, intent: Intent?) {
                        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
                        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
                        val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
                        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                            status == BatteryManager.BATTERY_STATUS_FULL
                        if (level >= 0) {
                            batteryState = BatteryWidgetState(
                                percentage = (level * 100) / scale,
                                isCharging = isCharging
                            )
                        }
                    }
                }
                context.registerReceiver(receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
                onDispose { context.unregisterReceiver(receiver) }
            }

            LaunchedEffect(Unit) {
                val defaultBmp = createDefaultLiquidWallpaper()
                wallpaperLayers = depthEngine.extractDepthLayers(defaultBmp)
            }

            LauncherHomeScreen(
                apps = apps,
                wallpaperLayers = wallpaperLayers,
                batteryState = batteryState,
                weatherState = weatherState,
                nowPlaying = nowPlaying,
                onSelectWallpaperBitmap = { bitmap ->
                    scope.launch {
                        wallpaperLayers = depthEngine.extractDepthLayers(bitmap)
                    }
                },
                onLaunchApp = { packageName ->
                    appsRepo.launchApp(packageName)
                },
                onToggleMusic = {
                    nowPlaying = nowPlaying.copy(isPlaying = !nowPlaying.isPlaying)
                }
            )
        }
    }

    private fun createDefaultLiquidWallpaper(): Bitmap {
        val width = 1080
        val height = 2400
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(0xFF0A192F.toInt(), 0xFF1B3B6F.toInt(), 0xFF007AFF.toInt(), 0xFF08101E.toInt()),
                floatArrayOf(0f, 0.35f, 0.72f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
        return bitmap
    }
}
