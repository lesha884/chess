package com.chessm3.app.data

import android.content.Context
import android.content.SharedPreferences

enum class ThemeMode(val label: String) {
    SYSTEM("Авто"),
    LIGHT("Светлая"),
    DARK("Тёмная"),
    AMOLED("AMOLED")
}

enum class AccentPalette(val label: String, val previewHex: Long) {
    EMERALD("Изумруд", 0xFF34A86F),
    OBSIDIAN_VIOLET("Аметист", 0xFF7B61FF),
    WALNUT("Орех", 0xFFC47A3B),
    OCEAN("Океан", 0xFF2B8CBE)
}

data class ChessM3Settings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = true,
    val accentPalette: AccentPalette = AccentPalette.EMERALD,
    val syncBoardColors: Boolean = true,
    val roundedBoard: Boolean = true,
    val hideClutter: Boolean = true,
    val zenMode: Boolean = false,
    val hapticFeedback: Boolean = true,
    val fontScale: Float = 1.0f
)

class SettingsStore(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("chess_m3_prefs", Context.MODE_PRIVATE)

    fun load(): ChessM3Settings {
        val themeName = prefs.getString("theme_mode", ThemeMode.SYSTEM.name)
        val paletteName = prefs.getString("accent_palette", AccentPalette.EMERALD.name)
        return ChessM3Settings(
            themeMode = runCatching { ThemeMode.valueOf(themeName ?: "") }.getOrDefault(ThemeMode.SYSTEM),
            dynamicColor = prefs.getBoolean("dynamic_color", true),
            accentPalette = runCatching { AccentPalette.valueOf(paletteName ?: "") }.getOrDefault(AccentPalette.EMERALD),
            syncBoardColors = prefs.getBoolean("sync_board_colors", true),
            roundedBoard = prefs.getBoolean("rounded_board", true),
            hideClutter = prefs.getBoolean("hide_clutter", true),
            zenMode = prefs.getBoolean("zen_mode", false),
            hapticFeedback = prefs.getBoolean("haptic_feedback", true),
            fontScale = prefs.getFloat("font_scale", 1.0f).coerceIn(0.85f, 1.2f)
        )
    }

    fun save(settings: ChessM3Settings) {
        prefs.edit()
            .putString("theme_mode", settings.themeMode.name)
            .putBoolean("dynamic_color", settings.dynamicColor)
            .putString("accent_palette", settings.accentPalette.name)
            .putBoolean("sync_board_colors", settings.syncBoardColors)
            .putBoolean("rounded_board", settings.roundedBoard)
            .putBoolean("hide_clutter", settings.hideClutter)
            .putBoolean("zen_mode", settings.zenMode)
            .putBoolean("haptic_feedback", settings.hapticFeedback)
            .putFloat("font_scale", settings.fontScale)
            .apply()
    }
}
