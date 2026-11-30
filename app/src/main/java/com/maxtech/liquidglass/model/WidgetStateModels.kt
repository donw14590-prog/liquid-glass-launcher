package com.maxtech.liquidglass.model

data class BatteryWidgetState(
    val percentage: Int = 84,
    val isCharging: Boolean = false
)

data class WeatherWidgetState(
    val location: String = "Awka",
    val temperatureC: Int = 29,
    val condition: String = "Partly Cloudy",
    val highC: Int = 32,
    val lowC: Int = 23
)

data class NowPlayingState(
    val trackTitle: String = "No Track Playing",
    val artistName: String = "Tap to open music",
    val isPlaying: Boolean = false
)
