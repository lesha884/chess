package com.chessm3.app.web

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.chessm3.app.data.ChessM3Settings
import org.json.JSONObject

object M3SkinEngine {

    private fun Color.toHex(): String {
        val rgb = this.toArgb() and 0x00FFFFFF
        return String.format("#%06X", rgb)
    }

    private fun Color.toRgba(alpha: Float): String {
        val argb = this.toArgb()
        val r = (argb shr 16) and 0xFF
        val g = (argb shr 8) and 0xFF
        val b = argb and 0xFF
        return "rgba($r, $g, $b, $alpha)"
    }

    fun buildInjectionScript(
        colorScheme: ColorScheme,
        settings: ChessM3Settings,
        isDark: Boolean
    ): String {
        val css = buildCss(colorScheme, settings, isDark)
        val quotedCss = JSONObject.quote(css)
        val schemeMode = if (isDark) "dark" else "light"

        return """
            (function() {
                const STYLE_ID = 'chess-m3-expressive-skin';
                const cssText = $quotedCss;

                function applyStyle() {
                    let styleEl = document.getElementById(STYLE_ID);
                    if (!styleEl) {
                        styleEl = document.createElement('style');
                        styleEl.id = STYLE_ID;
                        (document.head || document.documentElement).appendChild(styleEl);
                    }
                    if (styleEl.textContent !== cssText) {
                        styleEl.textContent = cssText;
                    }
                    document.documentElement.style.colorScheme = '$schemeMode';
                }

                applyStyle();

                if (!window.__chessM3Installed) {
                    window.__chessM3Installed = true;

                    // Keep Material 3 styles locked across SPA route changes
                    const observer = new MutationObserver(() => {
                        if (!document.getElementById(STYLE_ID)) {
                            applyStyle();
                        }
                    });
                    observer.observe(document.documentElement, { childList: true, subtree: true });

                    // Native haptic feedback bridge for buttons, moves & controls
                    document.addEventListener('pointerdown', (e) => {
                        const target = e.target && e.target.closest
                            ? e.target.closest('button, a, .piece, wc-chess-board, .move-list-row, .time-selector-button')
                            : null;
                        if (target && window.ChessM3Bridge) {
                            if (target.matches('.piece, wc-chess-board')) {
                                window.ChessM3Bridge.onBoardTouch();
                            } else {
                                window.ChessM3Bridge.onUiTap();
                            }
                        }
                    }, { passive: true });

                    // Track SPA URL changes so native M3 NavigationBar stays synced
                    let lastUrl = location.href;
                    const notifyUrl = () => {
                        if (location.href !== lastUrl) {
                            lastUrl = location.href;
                            if (window.ChessM3Bridge) {
                                window.ChessM3Bridge.onRouteChanged(location.href, document.title || '');
                            }
                        }
                    };
                    const origPush = history.pushState;
                    history.pushState = function() {
                        const res = origPush.apply(this, arguments);
                        notifyUrl();
                        return res;
                    };
                    const origReplace = history.replaceState;
                    history.replaceState = function() {
                        const res = origReplace.apply(this, arguments);
                        notifyUrl();
                        return res;
                    };
                    window.addEventListener('popstate', notifyUrl);
                }

                if (window.ChessM3Bridge) {
                    window.ChessM3Bridge.onRouteChanged(location.href, document.title || '');
                }
            })();
        """.trimIndent()
    }

    private fun buildCss(
        c: ColorScheme,
        s: ChessM3Settings,
        isDark: Boolean
    ): String {
        val boardShadow = if (isDark) "rgba(0,0,0,0.48)" else "rgba(0,0,0,0.12)"
        val boardLight = if (isDark) c.surfaceContainerHighest.toHex() else c.surfaceContainerLow.toHex()
        val boardDark = if (isDark) c.primaryContainer.toHex() else c.primary.toRgba(0.68f)

        val boardRadiusCss = if (s.roundedBoard) """
            wc-chess-board,
            chess-board,
            .board-layout-chessboard .board,
            #board-single,
            #board-play-computer,
            #board-analysis-board {
                border-radius: 18px !important;
                overflow: hidden !important;
                box-shadow: 0 8px 28px $boardShadow !important;
                border: 1px solid ${c.outlineVariant.toRgba(0.55f)} !important;
            }
        """ else ""

        val boardPaletteCss = if (s.syncBoardColors) """
            wc-chess-board,
            chess-board,
            .board {
                --board-light: $boardLight;
                --board-dark: $boardDark;
            }
            wc-chess-board svg.coordinates text.coordinate-light,
            .coordinate-light {
                fill: ${c.onSurface.toHex()} !important;
                font-weight: 700 !important;
                font-family: 'Roboto', system-ui, sans-serif !important;
            }
            wc-chess-board svg.coordinates text.coordinate-dark,
            .coordinate-dark {
                fill: ${c.onPrimaryContainer.toHex()} !important;
                font-weight: 700 !important;
                font-family: 'Roboto', system-ui, sans-serif !important;
            }
            .highlight {
                background-color: ${c.tertiary.toRgba(0.45f)} !important;
            }
        """ else ""

        val clutterCss = if (s.hideClutter) """
            #sb,
            .base-sidebar,
            .nav-menu-area,
            .nav-header,
            .mobile-nav-header,
            .toolbar-menu-area,
            .layout-column-one,
            [data-cy="sidebar-promo"],
            [class*="upgrade-"],
            [class*="diamond-"],
            [class*="promo-banner"],
            [class*="ad-wrapper"],
            [class*="smart-banner"],
            .footer-component,
            footer,
            .sidebar-ad,
            .board-layout-ad,
            .banner-component {
                display: none !important;
                visibility: hidden !important;
                height: 0 !important;
                max-height: 0 !important;
                overflow: hidden !important;
                pointer-events: none !important;
            }
            .base-layout,
            .layout-component,
            body {
                padding-left: 0 !important;
                margin-left: 0 !important;
            }
        """ else ""

        val zenCss = if (s.zenMode) """
            .user-tagline-rating,
            .user-tagline-flair,
            .chat-room-component,
            .sidebar-tab-component,
            .board-layout-controls,
            .board-layout-bottom .game-over-modal-promo,
            .live-game-buttons-component .game-buttons-resign-draw-extra {
                opacity: 0.15 !important;
                transition: opacity 220ms cubic-bezier(0.2, 0, 0, 1) !important;
            }
            .user-tagline-rating:hover,
            .chat-room-component:hover,
            .board-layout-controls:hover {
                opacity: 1 !important;
            }
        """ else ""

        return """
            :root {
                --m3-primary: ${c.primary.toHex()};
                --m3-on-primary: ${c.onPrimary.toHex()};
                --m3-primary-container: ${c.primaryContainer.toHex()};
                --m3-on-primary-container: ${c.onPrimaryContainer.toHex()};
                --m3-secondary: ${c.secondary.toHex()};
                --m3-on-secondary: ${c.onSecondary.toHex()};
                --m3-secondary-container: ${c.secondaryContainer.toHex()};
                --m3-on-secondary-container: ${c.onSecondaryContainer.toHex()};
                --m3-tertiary: ${c.tertiary.toHex()};
                --m3-background: ${c.background.toHex()};
                --m3-surface: ${c.surface.toHex()};
                --m3-surface-lowest: ${c.surfaceContainerLowest.toHex()};
                --m3-surface-low: ${c.surfaceContainerLow.toHex()};
                --m3-surface-container: ${c.surfaceContainer.toHex()};
                --m3-surface-high: ${c.surfaceContainerHigh.toHex()};
                --m3-surface-highest: ${c.surfaceContainerHighest.toHex()};
                --m3-on-surface: ${c.onSurface.toHex()};
                --m3-on-surface-variant: ${c.onSurfaceVariant.toHex()};
                --m3-outline: ${c.outline.toHex()};
                --m3-outline-variant: ${c.outlineVariant.toHex()};
                --m3-error: ${c.error.toHex()};

                --color-bg-primary: var(--m3-background) !important;
                --color-bg-secondary: var(--m3-surface-container) !important;
                --color-bg-tertiary: var(--m3-surface-high) !important;
                --color-bg-opaque: var(--m3-surface-low) !important;
                --color-bg-hover: var(--m3-surface-highest) !important;
                --color-bg-accent: var(--m3-primary) !important;
                --color-text-default: var(--m3-on-surface) !important;
                --color-text-boldest: var(--m3-on-surface) !important;
                --color-text-subtle: var(--m3-on-surface-variant) !important;
                --color-text-muted: var(--m3-on-surface-variant) !important;
                --color-border-default: var(--m3-outline-variant) !important;
                --color-green-300: var(--m3-primary) !important;
                --color-green-400: var(--m3-primary) !important;
                --color-green-500: var(--m3-primary-container) !important;
                --globalBackground: var(--m3-background) !important;
                --globalSecondaryBackground: var(--m3-surface-container) !important;
                --globalColorThemeBackground: var(--m3-background) !important;
                --globalColorThemeMid: var(--m3-surface-container) !important;
                --globalColorThemeHigh: var(--m3-surface-high) !important;
                --globalColorThemeFull: var(--m3-on-surface) !important;
                --globalColorThemeLight: var(--m3-on-surface-variant) !important;
                --globalFont: 'Roboto', 'Google Sans', system-ui, -apple-system, sans-serif !important;
            }

            html, body {
                background-color: var(--m3-background) !important;
                color: var(--m3-on-surface) !important;
                font-family: 'Roboto', system-ui, -apple-system, sans-serif !important;
                font-size: ${(16f * s.fontScale)}px !important;
                -webkit-font-smoothing: antialiased !important;
                overscroll-behavior-y: contain !important;
            }

            .board-layout-sidebar,
            .sidebar-component,
            .v5-section,
            .v5-section-shadow,
            .section-wrapper,
            .card-component,
            .play-quick-links-component,
            .daily-game-card,
            .archive-tab-component,
            .new-game-index-component,
            .bot-selection-component,
            .puzzle-sidebar-component,
            .game-over-modal-content,
            .cc-modal-body,
            .modal-container-component {
                background-color: var(--m3-surface-container) !important;
                color: var(--m3-on-surface) !important;
                border-radius: 24px !important;
                border: 1px solid ${c.outlineVariant.toRgba(0.35f)} !important;
                box-shadow: none !important;
            }

            .time-selector-button,
            .selector-button-button,
            .play-quick-links-link,
            .direct-menu-item-component,
            .move-list-wrapper-component,
            .vertical-move-list,
            .horizontal-move-list,
            .chat-scroll-area-component,
            .analysis-view-scrollable {
                background-color: var(--m3-surface-high) !important;
                color: var(--m3-on-surface) !important;
                border-radius: 18px !important;
                border: 1px solid ${c.outlineVariant.toRgba(0.25f)} !important;
            }

            .cc-button-primary,
            .ui_v5-button-primary,
            button[class*="button-primary"],
            a[class*="button-primary"] {
                background: var(--m3-primary) !important;
                background-color: var(--m3-primary) !important;
                color: var(--m3-on-primary) !important;
                border-radius: 9999px !important;
                border: none !important;
                box-shadow: 0 2px 10px ${c.primary.toRgba(0.28f)} !important;
                font-weight: 600 !important;
                letter-spacing: 0.15px !important;
                text-shadow: none !important;
                transition: transform 160ms cubic-bezier(0.2, 0, 0, 1), filter 160ms ease !important;
            }
            .cc-button-primary:active,
            .ui_v5-button-primary:active {
                transform: scale(0.97) !important;
                filter: brightness(0.95) !important;
            }
            .cc-button-primary *,
            .ui_v5-button-primary * {
                color: var(--m3-on-primary) !important;
                text-shadow: none !important;
            }

            .cc-button-secondary,
            .ui_v5-button-basic,
            .ui_v5-button-basic-dark,
            button[class*="button-secondary"],
            .game-buttons-button,
            .primary-controls-button {
                background: var(--m3-secondary-container) !important;
                background-color: var(--m3-secondary-container) !important;
                color: var(--m3-on-secondary-container) !important;
                border-radius: 9999px !important;
                border: none !important;
                box-shadow: none !important;
                text-shadow: none !important;
                transition: transform 140ms cubic-bezier(0.2, 0, 0, 1) !important;
            }
            .cc-button-secondary:active,
            .ui_v5-button-basic:active {
                transform: scale(0.96) !important;
            }

            .clock-component {
                background-color: var(--m3-surface-high) !important;
                color: var(--m3-on-surface-variant) !important;
                border-radius: 16px !important;
                padding: 6px 14px !important;
                border: 1px solid ${c.outlineVariant.toRgba(0.4f)} !important;
                font-variant-numeric: tabular-nums !important;
                font-weight: 700 !important;
                box-shadow: none !important;
                transition: background-color 220ms cubic-bezier(0.2, 0, 0, 1), color 220ms ease !important;
            }
            .clock-component.clock-player-turn {
                background-color: var(--m3-primary-container) !important;
                color: var(--m3-on-primary-container) !important;
                border-color: ${c.primary.toRgba(0.55f)} !important;
            }
            .clock-component.clock-low-time {
                background-color: ${c.errorContainer.toHex()} !important;
                color: ${c.onErrorContainer.toHex()} !important;
                border-color: ${c.error.toHex()} !important;
            }

            .player-component {
                padding: 8px 6px !important;
                background: transparent !important;
            }
            .player-avatar,
            .user-avatar-component,
            img[class*="avatar"] {
                border-radius: 14px !important;
                border: 1.5px solid ${c.outlineVariant.toRgba(0.5f)} !important;
            }

            .node.selected,
            .move-node-highlighted,
            .selected {
                background-color: var(--m3-primary-container) !important;
                color: var(--m3-on-primary-container) !important;
                border-radius: 10px !important;
            }

            input[type="text"],
            input[type="email"],
            input[type="password"],
            input[type="search"],
            textarea,
            select,
            .cc-input-component {
                background-color: var(--m3-surface-highest) !important;
                color: var(--m3-on-surface) !important;
                border-radius: 16px !important;
                border: 1px solid var(--m3-outline-variant) !important;
                padding-left: 14px !important;
                padding-right: 14px !important;
            }
            input:focus,
            textarea:focus,
            select:focus {
                border-color: var(--m3-primary) !important;
                outline: none !important;
            }

            .tabs-component,
            .cc-tab-group-component {
                background-color: var(--m3-surface-low) !important;
                border-radius: 9999px !important;
                padding: 4px !important;
                border: 1px solid ${c.outlineVariant.toRgba(0.35f)} !important;
            }
            .tabs-tab,
            .cc-tab-item-component {
                border-radius: 9999px !important;
                color: var(--m3-on-surface-variant) !important;
            }
            .tabs-tab.tabs-active,
            .cc-tab-item-component.cc-tab-item-active {
                background-color: var(--m3-secondary-container) !important;
                color: var(--m3-on-secondary-container) !important;
            }

            .modal-backdrop,
            .cc-modal-backdrop {
                backdrop-filter: blur(10px) !important;
                background-color: rgba(0, 0, 0, 0.52) !important;
            }
            .cc-modal-container,
            .ui_outside-close-component {
                border-radius: 28px !important;
                overflow: hidden !important;
            }

            a {
                color: var(--m3-primary) !important;
            }

            ::-webkit-scrollbar {
                width: 5px;
                height: 5px;
            }
            ::-webkit-scrollbar-track {
                background: transparent;
            }
            ::-webkit-scrollbar-thumb {
                background: ${c.outlineVariant.toRgba(0.6f)};
                border-radius: 9999px;
            }

            .board-layout-main {
                padding: 4px 8px 16px 8px !important;
                background-color: var(--m3-background) !important;
            }

            $boardRadiusCss
            $boardPaletteCss
            $clutterCss
            $zenCss
        """.trimIndent()
    }
}
