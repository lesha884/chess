package com.chessm3.app.web

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.viewinterop.AndroidView
import com.chessm3.app.data.ChessM3Settings

class ChessJsBridge(
    private val hostView: View,
    private val isHapticEnabled: () -> Boolean,
    private val onRouteChangedCallback: (String, String) -> Unit
) {
    @JavascriptInterface
    fun onUiTap() {
        if (isHapticEnabled()) {
            hostView.post {
                hostView.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
            }
        }
    }

    @JavascriptInterface
    fun onBoardTouch() {
        if (isHapticEnabled()) {
            hostView.post {
                hostView.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            }
        }
    }

    @JavascriptInterface
    fun onRouteChanged(url: String, title: String) {
        hostView.post {
            onRouteChangedCallback(url, title)
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun ChessM3WebView(
    initialUrl: String,
    colorScheme: ColorScheme,
    settings: ChessM3Settings,
    isDark: Boolean,
    onWebViewReady: (WebView) -> Unit,
    onProgressChanged: (Int) -> Unit,
    onLoadingStateChanged: (Boolean) -> Unit,
    onRouteChanged: (String, String) -> Unit,
    onCanGoBackChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val latestScheme = rememberUpdatedState(colorScheme)
    val latestSettings = rememberUpdatedState(settings)
    val latestDark = rememberUpdatedState(isDark)

    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    val injectThemeNow: (WebView) -> Unit = { view ->
        val script = M3SkinEngine.buildInjectionScript(
            colorScheme = latestScheme.value,
            settings = latestSettings.value,
            isDark = latestDark.value
        )
        view.setBackgroundColor(latestScheme.value.background.toArgb())
        view.evaluateJavascript(script, null)
    }

    AndroidView(
        modifier = modifier,
        factory = { context ->
            WebView(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                setBackgroundColor(latestScheme.value.background.toArgb())
                overScrollMode = View.OVER_SCROLL_NEVER

                val cleanUa = WebSettings.getDefaultUserAgent(context)
                    .replace("; wv", "")
                    .replace("Version/4.0 ", "")

                with(this.settings) {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    databaseEnabled = true
                    userAgentString = cleanUa
                    useWideViewPort = true
                    loadWithOverviewMode = true
                    setSupportZoom(false)
                    builtInZoomControls = false
                    displayZoomControls = false
                    mediaPlaybackRequiresUserGesture = false
                    mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                    cacheMode = WebSettings.LOAD_DEFAULT
                }

                val webViewInstance = this
                CookieManager.getInstance().apply {
                    setAcceptCookie(true)
                    setAcceptThirdPartyCookies(webViewInstance, true)
                }


                addJavascriptInterface(
                    ChessJsBridge(
                        hostView = this,
                        isHapticEnabled = { latestSettings.value.hapticFeedback },
                        onRouteChangedCallback = onRouteChanged
                    ),
                    "ChessM3Bridge"
                )

                webChromeClient = object : WebChromeClient() {
                    override fun onProgressChanged(view: WebView?, newProgress: Int) {
                        onProgressChanged(newProgress)
                        if (newProgress >= 35 && view != null) {
                            injectThemeNow(view)
                        }
                    }
                }

                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(
                        view: WebView?,
                        request: WebResourceRequest?
                    ): Boolean {
                        val uri = request?.url ?: return false
                        val host = uri.host?.lowercase().orEmpty()

                        val isInternal = host.endsWith("chess.com") ||
                            host.endsWith("chesscomfiles.com") ||
                            host.endsWith("cloudflare.com") ||
                            host.endsWith("challenges.cloudflare.com") ||
                            host.endsWith("apple.com") ||
                            host.endsWith("google.com") ||
                            host.endsWith("gstatic.com")

                        return if (isInternal) {
                            false
                        } else {
                            runCatching {
                                CustomTabsIntent.Builder()
                                    .setShowTitle(true)
                                    .build()
                                    .launchUrl(context, uri)
                            }.onFailure {
                                context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                            }
                            true
                        }
                    }

                    override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                        onLoadingStateChanged(true)
                        view?.let {
                            onCanGoBackChanged(it.canGoBack())
                            injectThemeNow(it)
                        }
                    }

                    override fun onPageCommitVisible(view: WebView?, url: String?) {
                        view?.let { injectThemeNow(it) }
                    }

                    override fun onPageFinished(view: WebView?, url: String?) {
                        onLoadingStateChanged(false)
                        view?.let {
                            onCanGoBackChanged(it.canGoBack())
                            injectThemeNow(it)
                        }
                        if (url != null) {
                            onRouteChanged(url, view?.title.orEmpty())
                        }
                    }
                }

                loadUrl(initialUrl)
                webViewRef = this
                onWebViewReady(this)
            }
        },
        update = { view ->
            webViewRef = view
            injectThemeNow(view)
        }
    )

    LaunchedEffect(colorScheme, settings, isDark) {
        webViewRef?.let { injectThemeNow(it) }
    }
}
