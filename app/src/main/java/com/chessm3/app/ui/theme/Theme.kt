package com.chessm3.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.chessm3.app.data.AccentPalette
import com.chessm3.app.data.ChessM3Settings
import com.chessm3.app.data.ThemeMode

private val EmeraldDark = darkColorScheme(
    primary = Color(0xFF8BD8AD),
    onPrimary = Color(0xFF003821),
    primaryContainer = Color(0xFF005232),
    onPrimaryContainer = Color(0xFFA7F5C8),
    secondary = Color(0xFFB5CCB9),
    onSecondary = Color(0xFF213527),
    secondaryContainer = Color(0xFF374B3D),
    onSecondaryContainer = Color(0xFFD1E8D5),
    tertiary = Color(0xFFA4CDDD),
    onTertiary = Color(0xFF053543),
    tertiaryContainer = Color(0xFF234C5A),
    onTertiaryContainer = Color(0xFFC0E9FA),
    background = Color(0xFF0F1511),
    onBackground = Color(0xFFDFE4DD),
    surface = Color(0xFF0F1511),
    onSurface = Color(0xFFDFE4DD),
    surfaceVariant = Color(0xFF404942),
    onSurfaceVariant = Color(0xFFC0C9BF),
    surfaceContainerLowest = Color(0xFF0A0F0C),
    surfaceContainerLow = Color(0xFF171D19),
    surfaceContainer = Color(0xFF1B211D),
    surfaceContainerHigh = Color(0xFF262C27),
    surfaceContainerHighest = Color(0xFF303631),
    outline = Color(0xFF8A938A),
    outlineVariant = Color(0xFF404942)
)

private val EmeraldLight = lightColorScheme(
    primary = Color(0xFF186B46),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFA7F5C8),
    onPrimaryContainer = Color(0xFF002112),
    secondary = Color(0xFF4E6354),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD1E8D5),
    onSecondaryContainer = Color(0xFF0C1F13),
    tertiary = Color(0xFF3B6473),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFC0E9FA),
    onTertiaryContainer = Color(0xFF001F29),
    background = Color(0xFFF6FBF4),
    onBackground = Color(0xFF181D19),
    surface = Color(0xFFF6FBF4),
    onSurface = Color(0xFF181D19),
    surfaceVariant = Color(0xFFDCE5DB),
    onSurfaceVariant = Color(0xFF404942),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF0F5EE),
    surfaceContainer = Color(0xFFEAEFE8),
    surfaceContainerHigh = Color(0xFFE5EAE3),
    surfaceContainerHighest = Color(0xFFDFE4DD),
    outline = Color(0xFF707971),
    outlineVariant = Color(0xFFC0C9BF)
)

private val VioletDark = darkColorScheme(
    primary = Color(0xFFC7BFFF),
    onPrimary = Color(0xFF2E2270),
    primaryContainer = Color(0xFF453989),
    onPrimaryContainer = Color(0xFFE4DFFF),
    secondary = Color(0xFFC8C3DC),
    onSecondary = Color(0xFF302E41),
    secondaryContainer = Color(0xFF474459),
    onSecondaryContainer = Color(0xFFE4DFF9),
    background = Color(0xFF121118),
    onBackground = Color(0xFFE5E1EC),
    surface = Color(0xFF121118),
    onSurface = Color(0xFFE5E1EC),
    surfaceVariant = Color(0xFF474553),
    onSurfaceVariant = Color(0xFFC8C4D5),
    surfaceContainerLowest = Color(0xFF0C0B12),
    surfaceContainerLow = Color(0xFF1A1921),
    surfaceContainer = Color(0xFF1E1D25),
    surfaceContainerHigh = Color(0xFF292730),
    surfaceContainerHighest = Color(0xFF34323B),
    outline = Color(0xFF928E9E),
    outlineVariant = Color(0xFF474553)
)

private val VioletLight = lightColorScheme(
    primary = Color(0xFF5D52A3),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE4DFFF),
    onPrimaryContainer = Color(0xFF190A5A),
    secondary = Color(0xFF5F5C71),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE4DFF9),
    onSecondaryContainer = Color(0xFF1B192C),
    background = Color(0xFFFCF8FF),
    onBackground = Color(0xFF1C1B21),
    surface = Color(0xFFFCF8FF),
    onSurface = Color(0xFF1C1B21),
    surfaceVariant = Color(0xFFE5E0F0),
    onSurfaceVariant = Color(0xFF474553),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF6F2FA),
    surfaceContainer = Color(0xFFF0ECF5),
    surfaceContainerHigh = Color(0xFFEAE6EF),
    surfaceContainerHighest = Color(0xFFE5E1EC),
    outline = Color(0xFF787585),
    outlineVariant = Color(0xFFC8C4D5)
)

private val WalnutDark = darkColorScheme(
    primary = Color(0xFFFFB780),
    onPrimary = Color(0xFF4F2500),
    primaryContainer = Color(0xFF703800),
    onPrimaryContainer = Color(0xFFFFDCC4),
    secondary = Color(0xFFE2C0A8),
    onSecondary = Color(0xFF412C1C),
    secondaryContainer = Color(0xFF5A4230),
    onSecondaryContainer = Color(0xFFFFDCC4),
    background = Color(0xFF17120E),
    onBackground = Color(0xFFECE0D8),
    surface = Color(0xFF17120E),
    onSurface = Color(0xFFECE0D8),
    surfaceVariant = Color(0xFF51443B),
    onSurfaceVariant = Color(0xFFD6C3B6),
    surfaceContainerLowest = Color(0xFF110D0A),
    surfaceContainerLow = Color(0xFF1F1A16),
    surfaceContainer = Color(0xFF241E1A),
    surfaceContainerHigh = Color(0xFF2F2824),
    surfaceContainerHighest = Color(0xFF3A332E),
    outline = Color(0xFF9E8E82),
    outlineVariant = Color(0xFF51443B)
)

private val WalnutLight = lightColorScheme(
    primary = Color(0xFF924C0D),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFDCC4),
    onPrimaryContainer = Color(0xFF2F1400),
    secondary = Color(0xFF745946),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFDCC4),
    onSecondaryContainer = Color(0xFF2A1709),
    background = Color(0xFFFFF8F5),
    onBackground = Color(0xFF211A15),
    surface = Color(0xFFFFF8F5),
    onSurface = Color(0xFF211A15),
    surfaceVariant = Color(0xFFF3DFD2),
    onSurfaceVariant = Color(0xFF51443B),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFEF1E9),
    surfaceContainer = Color(0xFFF8EBE3),
    surfaceContainerHigh = Color(0xFFF2E5DD),
    surfaceContainerHighest = Color(0xFFECE0D8),
    outline = Color(0xFF83746A),
    outlineVariant = Color(0xFFD6C3B6)
)

private val OceanDark = darkColorScheme(
    primary = Color(0xFF8ACEFF),
    onPrimary = Color(0xFF00344E),
    primaryContainer = Color(0xFF004B6F),
    onPrimaryContainer = Color(0xFFC9E6FF),
    secondary = Color(0xFFB7C9D8),
    onSecondary = Color(0xFF21323F),
    secondaryContainer = Color(0xFF384956),
    onSecondaryContainer = Color(0xFFD3E5F5),
    background = Color(0xFF0F1418),
    onBackground = Color(0xFFDFE3E8),
    surface = Color(0xFF0F1418),
    onSurface = Color(0xFFDFE3E8),
    surfaceVariant = Color(0xFF41484E),
    onSurfaceVariant = Color(0xFFC1C7CE),
    surfaceContainerLowest = Color(0xFF0A0F12),
    surfaceContainerLow = Color(0xFF171C20),
    surfaceContainer = Color(0xFF1B2024),
    surfaceContainerHigh = Color(0xFF252B2F),
    surfaceContainerHighest = Color(0xFF30353A),
    outline = Color(0xFF8B9198),
    outlineVariant = Color(0xFF41484E)
)

private val OceanLight = lightColorScheme(
    primary = Color(0xFF006492),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFC9E6FF),
    onPrimaryContainer = Color(0xFF001E2F),
    secondary = Color(0xFF4F606E),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD3E5F5),
    onSecondaryContainer = Color(0xFF0C1D29),
    background = Color(0xFFF6FAFE),
    onBackground = Color(0xFF181C20),
    surface = Color(0xFFF6FAFE),
    onSurface = Color(0xFF181C20),
    surfaceVariant = Color(0xFFDDE3EA),
    onSurfaceVariant = Color(0xFF41484E),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF0F4F8),
    surfaceContainer = Color(0xFFEAEFF3),
    surfaceContainerHigh = Color(0xFFE5E9ED),
    surfaceContainerHighest = Color(0xFFDFE3E8),
    outline = Color(0xFF71787E),
    outlineVariant = Color(0xFFC1C7CE)
)

private val ChessM3Typography = Typography(
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp
    )
)

@Composable
fun isDarkThemeForSettings(settings: ChessM3Settings): Boolean {
    return when (settings.themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK, ThemeMode.AMOLED -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
}

@Composable
fun resolveChessColorScheme(settings: ChessM3Settings): ColorScheme {
    val context = LocalContext.current
    val darkTheme = isDarkThemeForSettings(settings)

    val baseScheme = when {
        settings.dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        else -> when (settings.accentPalette) {
            AccentPalette.EMERALD -> if (darkTheme) EmeraldDark else EmeraldLight
            AccentPalette.OBSIDIAN_VIOLET -> if (darkTheme) VioletDark else VioletLight
            AccentPalette.WALNUT -> if (darkTheme) WalnutDark else WalnutLight
            AccentPalette.OCEAN -> if (darkTheme) OceanDark else OceanLight
        }
    }

    return if (settings.themeMode == ThemeMode.AMOLED) {
        baseScheme.copy(
            background = Color(0xFF000000),
            surface = Color(0xFF000000),
            surfaceContainerLowest = Color(0xFF000000),
            surfaceContainerLow = Color(0xFF0B0B0D),
            surfaceContainer = Color(0xFF121216),
            surfaceContainerHigh = Color(0xFF1A1A20),
            surfaceContainerHighest = Color(0xFF23232A)
        )
    } else {
        baseScheme
    }
}

@Composable
fun ChessM3Theme(
    settings: ChessM3Settings,
    content: @Composable () -> Unit
) {
    val colorScheme = resolveChessColorScheme(settings)
    MaterialTheme(
        colorScheme = colorScheme,
        typography = ChessM3Typography,
        content = content
    )
}
