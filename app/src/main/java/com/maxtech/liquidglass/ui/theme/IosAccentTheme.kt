package com.maxtech.liquidglass.ui.theme

import androidx.compose.ui.graphics.Color

enum class IosAccentPreset(
    val displayName: String,
    val primaryAccent: Color,
    val glassTint: Color
) {
    IOS_BLUE("iOS Classic Blue", Color(0xFF007AFF), Color(0x26007AFF)),
    TITANIUM_NATURAL("Natural Titanium", Color(0xFFBEB8AE), Color(0x26BEB8AE)),
    DESERT_GOLD("Desert Titanium", Color(0xFFC5A880), Color(0x26C5A880)),
    DEEP_PURPLE("Deep Purple", Color(0xFF5E5CE6), Color(0x265E5CE6)),
    EMERALD_GREEN("Alpine Green", Color(0xFF30D158), Color(0x2630D158)),
    CRYSTAL_CLEAR("Pure Liquid Clear", Color(0xFFFFFFFF), Color(0x24FFFFFF))
}
