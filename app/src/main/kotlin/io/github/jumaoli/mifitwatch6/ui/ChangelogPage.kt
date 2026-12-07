package io.github.jumaoli.mifitwatch6.ui

import android.content.Context
import android.graphics.Color
import android.webkit.WebView
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.commonmark.parser.Parser
import org.commonmark.renderer.html.HtmlRenderer

/**
 * 更新日志：markdown -> HTML，套 github-markdown-css（浅色/深色按当前主题选），WebView 呈现。
 */
@Composable
fun ChangelogPage(padding: PaddingValues) {
    val ctx = LocalContext.current
    val dark = isSystemInDarkTheme()
    var html by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(dark) {
        html = withContext(Dispatchers.IO) { render(ctx, dark) }
    }

    Box(
        modifier = Modifier
            .padding(padding)
            .fillMaxSize()
    ) {
        val content = html ?: return@Box
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { c ->
                WebView(c).apply {
                    setBackgroundColor(Color.TRANSPARENT)
                    settings.javaScriptEnabled = false
                }
            },
            update = { wv -> wv.loadDataWithBaseURL(null, content, "text/html", "utf-8", null) },
        )
    }
}

private fun render(ctx: Context, dark: Boolean): String {
    val md = ctx.assets.open("changelog.md").bufferedReader().use { it.readText() }
    val cssFile = if (dark) "markdown-dark.css" else "markdown-light.css"
    val css = ctx.assets.open(cssFile).bufferedReader().use { it.readText() }
    val body = HtmlRenderer.builder().build().render(Parser.builder().build().parse(md))
    val fg = if (dark) "#e6edf3" else "#1f2328"
    return """
        <!doctype html>
        <html><head>
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <style>
          $css
          html, body { background: transparent !important; margin: 0; }
          body { padding: 4px 18px 140px; }
          .markdown-body {
            background: transparent !important;
            color: $fg !important;
            font-size: 15px;
            padding: 0;
          }
          .markdown-body h1, .markdown-body h2, .markdown-body h3,
          .markdown-body h4, .markdown-body h5, .markdown-body h6,
          .markdown-body p, .markdown-body li, .markdown-body strong {
            color: $fg !important;
            border-color: ${if (dark) "#3d444d" else "#d1d9e0"};
          }
          .markdown-body pre { border-radius: 10px; }
        </style>
        </head><body><article class="markdown-body">$body</article></body></html>
    """.trimIndent()
}
