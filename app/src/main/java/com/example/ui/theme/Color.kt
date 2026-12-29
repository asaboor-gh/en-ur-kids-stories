package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance

// English Urdu Stories for Kids Color Palette
val QaidaCreamBg = Color(0xFFFFF9F0)
val QaidaSurfaceLight = Color(0xFFFFFFFF)
val QaidaSurfaceWarm = Color(0xFFF6EFE2)
val QaidaSurfaceMint = Color(0xFFE6F7F4)
val QaidaSurfaceSaffron = Color(0xFFFFF3D6)

val QaidaTealPrimary = Color(0xFF0F766E)
val QaidaTealDark = Color(0xFF115E59)
val QaidaTealLight = Color(0xFFCCFBF1)

val QaidaMarigoldSecondary = Color(0xFFD97706)
val QaidaMarigoldContainer = Color(0xFFFEF3C7)

val QaidaCoralTertiary = Color(0xFFE11D48)
val QaidaCoralContainer = Color(0xFFFFE4E6)

val QaidaInkDark = Color(0xFF1E293B)
val QaidaInkMuted = Color(0xFF475569)
val QaidaOutlineSoft = Color(0xFFE2D9C8)

val QaidaGoldStar = Color(0xFFF59E0B)
val QaidaEmeraldSuccess = Color(0xFF16A34A)
val QaidaEmeraldBg = Color(0xFFDCFCE7)

// Soft, balanced Dark Theme Palette (clearly dark mode, never pitch-black or harsh)
val QaidaDarkBg = Color(0xFF1D2C2E)
val QaidaDarkSurface = Color(0xFF26383B)
val QaidaDarkSurfaceAlt = Color(0xFF31474B)
val QaidaDarkOutline = Color(0xFF4E6B6F)

val QaidaTealPrimaryDark = Color(0xFF5EEAD4)
val QaidaMarigoldDark = Color(0xFFFCD34D)
val QaidaCoralDark = Color(0xFFFDA4AF)
val QaidaEmeraldDark = Color(0xFF4ADE80)

fun Color.adaptiveAccent(isDark: Boolean): Color {
    if (!isDark) return this
    return if (luminance() < 0.30f) {
        lerp(this, Color.White, 0.42f)
    } else {
        this
    }
}

fun qaidaSuccessAccent(isDark: Boolean): Color =
    if (isDark) QaidaEmeraldDark else QaidaEmeraldSuccess

fun qaidaSuccessContainer(isDark: Boolean): Color =
    if (isDark) Color(0xFF1E3B30) else QaidaEmeraldBg

fun qaidaSuccessOnContainer(isDark: Boolean): Color =
    if (isDark) Color(0xFFBBF7D0) else Color(0xFF14532D)

fun qaidaErrorAccent(isDark: Boolean): Color =
    if (isDark) Color(0xFFFB7185) else Color(0xFFE11D48)

fun qaidaErrorContainer(isDark: Boolean): Color =
    if (isDark) Color(0xFF42262E) else Color(0xFFFFE4E6)

fun qaidaErrorOnContainer(isDark: Boolean): Color =
    if (isDark) Color(0xFFFECDD3) else Color(0xFF881337)

fun qaidaAmberContainer(isDark: Boolean): Color =
    if (isDark) Color(0xFF3A3122) else Color(0xFFFFF8E1)

fun qaidaAmberBorder(isDark: Boolean): Color =
    if (isDark) Color(0xFFFBBF24) else Color(0xFFF59E0B)

fun qaidaAmberTitle(isDark: Boolean): Color =
    if (isDark) Color(0xFFFDE68A) else Color(0xFF92400E)

fun qaidaAmberBody(isDark: Boolean): Color =
    if (isDark) Color(0xFFFEF3C7) else Color(0xFF78350F)

fun qaidaMintContainer(isDark: Boolean): Color =
    if (isDark) Color(0xFF1E3937) else Color(0xFFECFDF5)

fun qaidaMintTitle(isDark: Boolean): Color =
    if (isDark) Color(0xFF5EEAD4) else Color(0xFF115E59)

fun qaidaMintBody(isDark: Boolean): Color =
    if (isDark) Color(0xFFCCFBF1) else Color(0xFF134E4A)

fun qaidaSkyContainer(isDark: Boolean): Color =
    if (isDark) Color(0xFF21344A) else Color(0xFFEFF6FF)

fun qaidaSkyTitle(isDark: Boolean): Color =
    if (isDark) Color(0xFF93C5FD) else Color(0xFF1E3A8A)

fun qaidaSkyBody(isDark: Boolean): Color =
    if (isDark) Color(0xFFDBEAFE) else Color(0xFF1E40AF)
