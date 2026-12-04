package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color

// Premium Clean White & Crisp Slate Scrap Trading Theme
val EmeraldPrimary = Color(0xFF059669) // Rich Emerald Green
val EmeraldPrimaryLight = Color(0xFF10B981)
val EmeraldPrimaryContainer = Color(0xFFD1FAE5)

val GoldAccent = Color(0xFFD97706) // Rich Bullion Gold / Copper Scrap Accent
val GoldAccentDark = Color(0xFFB45309)
val GoldContainer = Color(0xFFFEF3C7)

val ElectricCyan = Color(0xFF0284C7) // Silicon IC / Chipset Accent
val ObsidianBackground = Color(0xFFF8FAFC) // Crisp Off-White Canvas
val ObsidianSurface = Color(0xFFFFFFFF) // Pure White Cards
val ObsidianSurfaceVariant = Color(0xFFF1F5F9) // Card Variant Soft Light Gray
val ObsidianBorder = Color(0xFFE2E8F0) // Subtle Clean Silver Border

val TextMutedDark: Color
    @Composable
    @ReadOnlyComposable
    get() = MaterialTheme.colorScheme.onSurfaceVariant

val PureWhite: Color
    @Composable
    @ReadOnlyComposable
    get() = MaterialTheme.colorScheme.onSurface

// Accents (High contrast across Day & Night Mode)
val NeonMint = Color(0xFF059669) // Vibrant Mint/Emerald
val CyberCyan = Color(0xFF0284C7) // Vibrant Blue/Cyan
val NeonPurple = Color(0xFF7C3AED) // Mobile Boards
val NeonMagenta = Color(0xFFE11D48) // Memory ICs
val NeonBlue = Color(0xFF2563EB) // Laptops & SSDs

val GlassCardBg: Color
    @Composable
    @ReadOnlyComposable
    get() = MaterialTheme.colorScheme.surface

val GlassCardBorder: Color
    @Composable
    @ReadOnlyComposable
    get() = MaterialTheme.colorScheme.outlineVariant

val CircularGaugeTrack = Color(0xFFE2E8F0)

// Rate Trend Indicators
val RateUpGreen = Color(0xFF059669) // Green for Rate Gains
val RateDownRed = Color(0xFFDC2626) // Crisp Red for Rate Drops
val RateNeutral = Color(0xFF64748B) // Neutral Muted

// Backward-compatible tokens
val DarkNavyBackground = ObsidianBackground
val DarkNavySurface = ObsidianSurface
val DarkNavySurfaceVariant = ObsidianSurfaceVariant
val DarkNavyBorder = ObsidianBorder
val SolidBlack = Color(0xFF0F172A)
val SurfaceBlack = ObsidianSurface
val SurfaceElevatedBlack = ObsidianSurfaceVariant
val BorderDark = ObsidianBorder

// Light Theme Tokens
val LightBg = Color(0xFFF8FAFC)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFF1F5F9)
val LightBorder = Color(0xFFE2E8F0)
val LightOnSurface = Color(0xFF0F172A)
val TextMutedLight = Color(0xFF64748B)
