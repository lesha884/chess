package com.chessm3.app.ui

import android.os.Build
import android.webkit.WebView
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RoundedCorner
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.chessm3.app.data.AccentPalette
import com.chessm3.app.data.ChessM3Settings
import com.chessm3.app.data.ThemeMode
import com.chessm3.app.ui.theme.isDarkThemeForSettings
import com.chessm3.app.web.ChessM3WebView

enum class ChessNavTab(
    val label: String,
    val url: String,
    val matchPrefix: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    PLAY(
        label = "Играть",
        url = "https://www.chess.com/play/online",
        matchPrefix = "/play",
        selectedIcon = Icons.Rounded.SportsEsports,
        unselectedIcon = Icons.Outlined.SportsEsports
    ),
    PUZZLES(
        label = "Задачи",
        url = "https://www.chess.com/puzzles/rated",
        matchPrefix = "/puzzles",
        selectedIcon = Icons.Rounded.Extension,
        unselectedIcon = Icons.Outlined.Extension
    ),
    ANALYSIS(
        label = "Анализ",
        url = "https://www.chess.com/analysis",
        matchPrefix = "/analysis",
        selectedIcon = Icons.Rounded.Analytics,
        unselectedIcon = Icons.Outlined.Analytics
    ),
    LEARN(
        label = "Учёба",
        url = "https://www.chess.com/learn",
        matchPrefix = "/learn",
        selectedIcon = Icons.Rounded.School,
        unselectedIcon = Icons.Outlined.School
    ),
    HOME(
        label = "Профиль",
        url = "https://www.chess.com/home",
        matchPrefix = "/home",
        selectedIcon = Icons.Rounded.Person,
        unselectedIcon = Icons.Outlined.Person
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChessM3App(
    settings: ChessM3Settings,
    onSettingsChanged: (ChessM3Settings) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = isDarkThemeForSettings(settings)
    val haptic = LocalHapticFeedback.current

    var webView by remember { mutableStateOf<WebView?>(null) }
    var activeTab by remember { mutableStateOf(ChessNavTab.PLAY) }
    var progress by remember { mutableIntStateOf(0) }
    var isLoading by remember { mutableStateOf(true) }
    var canGoBack by remember { mutableStateOf(false) }
    var showThemeStudio by remember { mutableStateOf(false) }

    BackHandler(enabled = canGoBack || settings.zenMode) {
        when {
            settings.zenMode -> onSettingsChanged(settings.copy(zenMode = false))
            webView?.canGoBack() == true -> webView?.goBack()
        }
    }

    Scaffold(
        containerColor = colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            AnimatedVisibility(
                visible = !settings.zenMode,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .background(colorScheme.surface)
                        .statusBarsPadding()
                ) {
                    TopAppBar(
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = colorScheme.primaryContainer,
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = activeTab.selectedIcon,
                                            contentDescription = null,
                                            tint = colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = "Chess M3",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = activeTab.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = {
                                    if (settings.hapticFeedback) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    webView?.reload()
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Обновить",
                                    tint = colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = {
                                    if (settings.hapticFeedback) {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    }
                                    onSettingsChanged(settings.copy(zenMode = true))
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Fullscreen,
                                    contentDescription = "Дзен-режим",
                                    tint = colorScheme.onSurfaceVariant
                                )
                            }
                            FilledTonalIconButton(
                                onClick = {
                                    if (settings.hapticFeedback) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    showThemeStudio = true
                                },
                                modifier = Modifier.padding(end = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Palette,
                                    contentDescription = "Дизайн Material 3"
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = colorScheme.surface
                        ),
                        windowInsets = WindowInsets(0, 0, 0, 0)
                    )

                    if (isLoading && progress in 1..99) {
                        LinearProgressIndicator(
                            progress = { progress / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.5.dp),
                            color = colorScheme.primary,
                            trackColor = colorScheme.surfaceContainerHighest
                        )
                    } else {
                        HorizontalDivider(
                            thickness = 0.5.dp,
                            color = colorScheme.outlineVariant.copy(alpha = 0.45f)
                        )
                    }
                }
            }
        },
        bottomBar = {
            AnimatedVisibility(
                visible = !settings.zenMode,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                NavigationBar(
                    containerColor = colorScheme.surfaceContainer,
                    tonalElevation = 0.dp
                ) {
                    ChessNavTab.entries.forEach { tab ->
                        val selected = activeTab == tab
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (settings.hapticFeedback) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                activeTab = tab
                                webView?.loadUrl(tab.url)
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label
                                )
                            },
                            label = {
                                Text(
                                    text = tab.label,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = colorScheme.onSecondaryContainer,
                                selectedTextColor = colorScheme.onSurface,
                                indicatorColor = colorScheme.secondaryContainer,
                                unselectedIconColor = colorScheme.onSurfaceVariant,
                                unselectedTextColor = colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .then(
                    if (settings.zenMode) {
                        Modifier
                            .statusBarsPadding()
                            .navigationBarsPadding()
                    } else {
                        Modifier
                    }
                )
        ) {
            ChessM3WebView(
                initialUrl = ChessNavTab.PLAY.url,
                colorScheme = colorScheme,
                settings = settings,
                isDark = isDark,
                onWebViewReady = { webView = it },
                onProgressChanged = { progress = it },
                onLoadingStateChanged = { isLoading = it },
                onCanGoBackChanged = { canGoBack = it },
                onRouteChanged = { url, _ ->
                    val matched = ChessNavTab.entries.firstOrNull { url.contains(it.matchPrefix) }
                    if (matched != null) {
                        activeTab = matched
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            AnimatedVisibility(
                visible = settings.zenMode,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SmallFloatingActionButton(
                        onClick = { showThemeStudio = true },
                        containerColor = colorScheme.surfaceContainerHigh.copy(alpha = 0.92f),
                        contentColor = colorScheme.onSurface,
                        elevation = FloatingActionButtonDefaults.elevation(2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = "Тема"
                        )
                    }
                    SmallFloatingActionButton(
                        onClick = { onSettingsChanged(settings.copy(zenMode = false)) },
                        containerColor = colorScheme.primaryContainer.copy(alpha = 0.95f),
                        contentColor = colorScheme.onPrimaryContainer,
                        elevation = FloatingActionButtonDefaults.elevation(2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FullscreenExit,
                            contentDescription = "Выйти из Дзен-режима"
                        )
                    }
                }
            }
        }
    }

    if (showThemeStudio) {
        M3ThemeStudioSheet(
            settings = settings,
            onSettingsChanged = onSettingsChanged,
            onDismiss = { showThemeStudio = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun M3ThemeStudioSheet(
    settings: ChessM3Settings,
    onSettingsChanged: (ChessM3Settings) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val colorScheme = MaterialTheme.colorScheme
    val supportsDynamicColor = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colorScheme.primaryContainer,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = colorScheme.onPrimaryContainer
                        )
                    }
                }
                Column {
                    Text(
                        text = "Material 3 Studio",
                        style = MaterialTheme.typography.titleLarge,
                        color = colorScheme.onSurface
                    )
                    Text(
                        text = "Меняет интерфейс Chess.com в реальном времени без перезагрузки",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Режим оформления",
                    style = MaterialTheme.typography.labelLarge,
                    color = colorScheme.onSurface
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    ThemeMode.entries.forEachIndexed { index, mode ->
                        SegmentedButton(
                            selected = settings.themeMode == mode,
                            onClick = { onSettingsChanged(settings.copy(themeMode = mode)) },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = ThemeMode.entries.size
                            ),
                            label = {
                                Text(
                                    text = mode.label,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = colorScheme.surfaceContainer
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (supportsDynamicColor) {
                        SettingSwitchRow(
                            icon = Icons.Rounded.AutoAwesome,
                            title = "Material You (обои Android)",
                            subtitle = "Берёт цвета напрямую из вашей системы",
                            checked = settings.dynamicColor,
                            onCheckedChange = { onSettingsChanged(settings.copy(dynamicColor = it)) }
                        )
                    }

                    if (!supportsDynamicColor || !settings.dynamicColor) {
                        Text(
                            text = "Палитра акцентов",
                            style = MaterialTheme.typography.labelLarge,
                            color = colorScheme.onSurface
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            AccentPalette.entries.forEach { palette ->
                                val selected = settings.accentPalette == palette
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable {
                                            onSettingsChanged(settings.copy(accentPalette = palette))
                                        }
                                        .padding(6.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(Color(palette.previewHex))
                                            .border(
                                                width = if (selected) 3.dp else 0.dp,
                                                color = if (selected) colorScheme.onSurface else Color.Transparent,
                                                shape = CircleShape
                                            )
                                    ) {
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = palette.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = colorScheme.surfaceContainer
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    SettingSwitchRow(
                        icon = Icons.Rounded.Palette,
                        title = "Синхронизация доски",
                        subtitle = "Подгоняет подсветку и координаты под Material You",
                        checked = settings.syncBoardColors,
                        onCheckedChange = { onSettingsChanged(settings.copy(syncBoardColors = it)) }
                    )
                    HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.4f))
                    SettingSwitchRow(
                        icon = Icons.Rounded.RoundedCorner,
                        title = "Скруглённая доска",
                        subtitle = "Мягкие 18dp углы и аккуратная M3-тень",
                        checked = settings.roundedBoard,
                        onCheckedChange = { onSettingsChanged(settings.copy(roundedBoard = it)) }
                    )
                    HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.4f))
                    SettingSwitchRow(
                        icon = Icons.Rounded.CleaningServices,
                        title = "Чистый интерфейс",
                        subtitle = "Убирает старую шапку Chess.com, баннеры Diamond и рекламу",
                        checked = settings.hideClutter,
                        onCheckedChange = { onSettingsChanged(settings.copy(hideClutter = it)) }
                    )
                    HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.4f))
                    SettingSwitchRow(
                        icon = Icons.Rounded.Vibration,
                        title = "Тактильный отклик",
                        subtitle = "Лёгкая вибрация при ходах и нажатиях",
                        checked = settings.hapticFeedback,
                        onCheckedChange = { onSettingsChanged(settings.copy(hapticFeedback = it)) }
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = colorScheme.surfaceContainer
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Масштаб текста",
                            style = MaterialTheme.typography.titleSmall,
                            color = colorScheme.onSurface
                        )
                        Text(
                            text = "${(settings.fontScale * 100).toInt()}%",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = colorScheme.primary
                        )
                    }
                    Slider(
                        value = settings.fontScale,
                        onValueChange = { onSettingsChanged(settings.copy(fontScale = it)) },
                        valueRange = 0.85f..1.15f,
                        steps = 5
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
