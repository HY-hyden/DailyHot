package com.hongyang.dailyhot.ui.reader

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import android.widget.Toast
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import java.util.concurrent.atomic.AtomicBoolean
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun ArticleReaderScreen(
    url: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val activity = context.findActivity()
    var progress by remember { mutableIntStateOf(0) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var loadedUrl by remember { mutableStateOf<String?>(null) }
    var currentUrl by remember { mutableStateOf(url) }
    val douyinHotHandled = remember(url) { AtomicBoolean(false) }

    val chromeClient = remember(activity) {
        ArticleWebChromeClient(activity) { progress = it }
    }
    val webView = remember {
        WebView(context).apply {
            setBackgroundColor(android.graphics.Color.TRANSPARENT)
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                databaseEnabled = true
                loadsImagesAutomatically = true
                mediaPlaybackRequiresUserGesture = true
                allowFileAccess = false
                allowContentAccess = false
                javaScriptCanOpenWindowsAutomatically = false
                setSupportMultipleWindows(false)
                cacheMode = WebSettings.LOAD_DEFAULT
                mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                useWideViewPort = true
                loadWithOverviewMode = true
                builtInZoomControls = false
                displayZoomControls = false
            }
            val cookieManager = CookieManager.getInstance()
            cookieManager.setAcceptCookie(true)
            cookieManager.setAcceptThirdPartyCookies(this, true)
            webChromeClient = chromeClient
            webViewClient = object : WebViewClient() {
                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                    super.onPageStarted(view, url, favicon)
                    errorMessage = null
                    progress = 0
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    val parsed = url?.let(Uri::parse)
                    if (parsed?.host?.endsWith("douyin.com") == true &&
                        parsed.pathSegments.firstOrNull() == "hot" &&
                        douyinHotHandled.compareAndSet(false, true)
                    ) {
                        view?.evaluateJavascript(
                            """
                            (function () {
                              var tries = 0;
                              function parseHot(text) {
                                var matches = (text || '').match(/(\d+(?:\.\d+)?)(万|亿)?/g);
                                if (!matches || !matches.length) return 0;
                                var last = matches[matches.length - 1];
                                var parts = last.match(/(\d+(?:\.\d+)?)(万|亿)?/);
                                if (!parts) return 0;
                                var value = parseFloat(parts[1]);
                                if (parts[2] === '亿') value *= 100000000;
                                if (parts[2] === '万') value *= 10000;
                                return value;
                              }
                              var timer = setInterval(function () {
                                var cards = Array.from(document.querySelectorAll('li'))
                                  .map(function (card) {
                                    var link = card.querySelector('a[href*="/video/"]');
                                    if (!link || !/\/video\/\d+/.test(link.href)) return null;
                                    return { href: link.href, hot: parseHot(card.innerText) };
                                  })
                                  .filter(Boolean)
                                  .sort(function (a, b) { return b.hot - a.hot; });
                                if (cards.length) {
                                  clearInterval(timer);
                                  window.location.href = cards[0].href;
                                } else if (++tries > 40) {
                                  clearInterval(timer);
                                }
                              }, 500);
                            })();
                            """.trimIndent(),
                            null
                        )
                    }
                }

                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                    val target = request?.url ?: return false
                    val scheme = target.scheme?.lowercase()
                    if (scheme == "http" || scheme == "https" || scheme == "about") {
                        return false
                    }
                    val mappedUrl = resolveAppLink(target)
                    if (mappedUrl != null) {
                        view?.loadUrl(mappedUrl)
                    } else {
                        Toast.makeText(view?.context, "该链接必须调用外部 App，已继续保持应用内页面", Toast.LENGTH_SHORT).show()
                    }
                    return true
                }

                override fun onReceivedError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    error: WebResourceError?
                ) {
                    super.onReceivedError(view, request, error)
                    if (request?.isForMainFrame == true) {
                        errorMessage = error?.description?.toString() ?: "页面加载失败"
                    }
                }
            }
        }
    }

    BackHandler {
        if (webView.canGoBack()) webView.goBack() else onBack()
    }

    DisposableEffect(Unit) {
        webView.onResume()
        onDispose {
            chromeClient.exitFullscreen()
            webView.stopLoading()
            webView.loadUrl("about:blank")
            webView.destroy()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = MaterialTheme.colorScheme.surface) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "返回")
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "内容阅读",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        val displayUri = Uri.parse(currentUrl)
                        Text(
                            text = buildString {
                                append(displayUri.host ?: "应用内页面")
                                if (!displayUri.path.isNullOrBlank()) append(displayUri.path)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                    IconButton(onClick = { webView.reload() }) {
                        Icon(Icons.Outlined.Refresh, contentDescription = "重新加载")
                    }
                }
                if (progress in 1..99) {
                    LinearProgressIndicator(
                        progress = { progress / 100f },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            AndroidView(
                factory = { webView },
                modifier = Modifier.fillMaxSize(),
                update = { view ->
                    if (loadedUrl != url) {
                        loadedUrl = url
                        view.loadUrl(url)
                    }
                }
            )

            errorMessage?.let { message ->
                Surface(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp),
                    shape = MaterialTheme.shapes.large,
                    tonalElevation = 8.dp
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("页面无法完整加载", style = MaterialTheme.typography.titleMedium)
                        Text(message, style = MaterialTheme.typography.bodyMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { errorMessage = null; webView.reload() }) {
                                Text("重试")
                            }
                            Button(onClick = onBack) {
                                Text("返回")
                            }
                        }
                    }
                }
            }
        }
    }
}

private class ArticleWebChromeClient(
    private val activity: Activity?,
    private val onProgressChanged: (Int) -> Unit
) : WebChromeClient() {
    private var customView: View? = null
    private var customViewCallback: CustomViewCallback? = null

    override fun onProgressChanged(view: WebView?, newProgress: Int) {
        onProgressChanged(newProgress)
    }

    override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
        if (customView != null || activity == null || view == null) {
            callback?.onCustomViewHidden()
            return
        }
        customView = view
        customViewCallback = callback
        val decor = activity.window.decorView as? FrameLayout ?: return
        decor.addView(
            view,
            FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        )
        WindowCompat.getInsetsController(activity.window, decor)
            .hide(WindowInsetsCompat.Type.systemBars())
    }

    override fun onHideCustomView() {
        exitFullscreen()
    }

    fun exitFullscreen() {
        val view = customView ?: return
        val decor = activity?.window?.decorView as? FrameLayout
        decor?.removeView(view)
        customView = null
        customViewCallback?.onCustomViewHidden()
        customViewCallback = null
        if (activity != null && decor != null) {
            WindowCompat.getInsetsController(activity.window, decor)
                .show(WindowInsetsCompat.Type.systemBars())
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
private fun resolveAppLink(uri: Uri): String? {
    val scheme = uri.scheme?.lowercase().orEmpty()
    if (scheme == "intent") {
        val fallback = Regex("S\\.browser_fallback_url=([^;]+)")
            .find(uri.toString())
            ?.groupValues
            ?.getOrNull(1)
            ?.let { java.net.URLDecoder.decode(it, Charsets.UTF_8.name()) }
        if (fallback?.startsWith("http") == true) return fallback
    }
    val segments = uri.pathSegments.orEmpty()
    val id = segments.lastOrNull().orEmpty()
    return when (scheme) {
        "bilibili" -> when {
            uri.host == "video" && id.startsWith("BV", ignoreCase = true) -> "https://www.bilibili.com/video/$id"
            uri.host == "video" && id.all(Char::isDigit) -> "https://www.bilibili.com/video/av$id"
            uri.host == "live" && id.all(Char::isDigit) -> "https://live.bilibili.com/$id"
            uri.host == "space" && id.all(Char::isDigit) -> "https://space.bilibili.com/$id"
            segments.contains("bangumi") && id.all(Char::isDigit) -> "https://www.bilibili.com/bangumi/play/ss$id"
            uri.host == "search" -> "https://search.bilibili.com/all?keyword=${Uri.encode(uri.getQueryParameter("keyword").orEmpty())}"
            else -> null
        }
        "snssdk1128", "aweme", "douyin" -> {
            val videoId = uri.getQueryParameter("aweme_id")
                ?: uri.getQueryParameter("video_id")
                ?: segments.firstOrNull { it.all(Char::isDigit) }
            val keyword = uri.getQueryParameter("keyword")
            when {
                keyword != null -> "https://www.douyin.com/search/${Uri.encode(keyword)}"
                uri.getQueryParameter("url")?.startsWith("http") == true -> uri.getQueryParameter("url")
                videoId != null -> "https://www.douyin.com/video/$videoId"
                uri.host == "user" && id.isNotBlank() -> "https://www.douyin.com/user/$id"
                else -> null
            }
        }
        else -> null
    }
}
