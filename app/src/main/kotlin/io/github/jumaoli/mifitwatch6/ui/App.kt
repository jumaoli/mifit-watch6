package io.github.jumaoli.mifitwatch6.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController
import io.github.jumaoli.mifitwatch6.BuildConfig
import io.github.jumaoli.mifitwatch6.Config

private const val ROUTE_MAIN = "main"
private const val ROUTE_PICKER = "picker"
private const val ROUTE_EDIT = "edit"
private const val ROUTE_SOURCE = "source"
private const val ROUTE_CHANGELOG = "changelog"

@Composable
fun App(onLanguageChanged: () -> Unit) {
    val ctx = LocalContext.current
    val dark = isSystemInDarkTheme()
    val controller = remember { ThemeController(ColorSchemeMode.System) }
    val devices = remember { Devices.load(ctx) }

    var tab by rememberSaveable { mutableIntStateOf(0) }
    var route by rememberSaveable { mutableStateOf(ROUTE_MAIN) }
    // 底栏背景模糊：页面录进 GraphicsLayer，定期取一张位图给导航栏用
    val graphicsLayer = rememberGraphicsLayer()
    var barSnapshot by remember { mutableStateOf<ImageBitmap?>(null) }
    // 玻璃是否可用：上次如果崩在模糊上，这次自动退回普通胶囊
    val glassOk = remember { GlassGuard.usable(ctx).also { if (it) GlassGuard.markPending(ctx) } }
    LaunchedEffect(glassOk) {
        if (glassOk) {
            kotlinx.coroutines.delay(2500)
            GlassGuard.markOk(ctx)
            while (true) {
                barSnapshot = runCatching { graphicsLayer.toImageBitmap() }.getOrNull()
                kotlinx.coroutines.delay(600)
            }
        }
    }
    var enabled by remember { mutableStateOf(Config.isEnabled(ctx)) }
    var target by remember { mutableStateOf(Config.target(ctx)) }
    var targetName by remember { mutableStateOf(Config.targetName(ctx)) }
    var sources by remember { mutableStateOf(Config.sources(ctx)) }
    var sourceName by remember { mutableStateOf(Config.sourceName(ctx)) }

    val targetLabel = remember(target, devices) {
        devices.firstOrNull { it.model == target }?.name ?: targetName
    }

    MiuixTheme(controller = controller) {
        SystemBarAppearance(dark)
        when (route) {
            ROUTE_PICKER -> SubRoute(title = stringResourceSafe("目标身份", "Target identity"), onBack = { route = ROUTE_MAIN }) { padding ->
                DevicePickerPage(
                    contentPadding = padding,
                    onBack = { route = ROUTE_MAIN },
                    onSaved = {
                        target = Config.target(ctx)
                        targetName = Config.targetName(ctx)
                        route = ROUTE_MAIN
                    },
                )
            }

            ROUTE_SOURCE -> SubRoute(title = stringResourceSafe("源设备", "Source devices"), onBack = { route = ROUTE_MAIN }) { padding ->
                SourcePickerPage(
                    contentPadding = padding,
                    onBack = { route = ROUTE_MAIN },
                    onSaved = {
                        sources = Config.sources(ctx)
                        sourceName = Config.sourceName(ctx)
                        route = ROUTE_MAIN
                    },
                )
            }

            ROUTE_EDIT -> SubRoute(title = stringResourceSafe("高级设置", "Advanced"), onBack = { route = ROUTE_MAIN }) { padding ->
                EditPage(contentPadding = padding) {
                    sources = Config.sources(ctx)
                    sourceName = Config.sourceName(ctx)
                    target = Config.target(ctx)
                    targetName = Config.targetName(ctx)
                    route = ROUTE_MAIN
                }
            }

            ROUTE_CHANGELOG -> SubRoute(title = stringResourceSafe("更新日志", "Changelog"), onBack = { route = ROUTE_MAIN }) { padding ->
                ChangelogPage(padding)
            }

            else -> Box(Modifier.fillMaxSize()) {
                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (glassOk) {
                                Modifier.drawWithContent {
                                    graphicsLayer.record { this@drawWithContent.drawContent() }
                                    drawLayer(graphicsLayer)
                                }
                            } else {
                                Modifier
                            }
                        ),
                    topBar = {
                        TopAppBar(title = if (tab == 0) stringResourceSafe("主页", "Home")
                        else stringResourceSafe("设置", "Settings"))
                    },
                ) { padding ->
                    if (tab == 0) {
                        HomePage(
                            contentPadding = padding,
                            enabled = enabled,
                            targetLabel = targetLabel,
                            targetModel = target,
                            sourceLabel = sources,
                            onToggle = {
                                enabled = it
                                Config.setEnabled(ctx, it)
                            },
                            onPickTarget = { route = ROUTE_PICKER },
                            onEditSource = { route = ROUTE_SOURCE },
                            onOpenChangelog = { route = ROUTE_CHANGELOG },
                            onRefresh = {
                                enabled = Config.isEnabled(ctx)
                                target = Config.target(ctx)
                                targetName = Config.targetName(ctx)
                                sources = Config.sources(ctx)
                                sourceName = Config.sourceName(ctx)
                            },
                        )
                    } else {
                        SettingsPage(
                            contentPadding = padding,
                            onLanguageChanged = onLanguageChanged,
                            onOpenAdvanced = { route = ROUTE_EDIT },
                        )
                    }
                }

                // 悬浮底栏：压在内容上，内容可以滚到它下面被模糊
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 12.dp),
                ) {
                    val navItems = listOf(
                        Icons.Filled.Home to stringResourceSafe("主页", "Home"),
                        Icons.Filled.Settings to stringResourceSafe("设置", "Settings"),
                    )
                    if (glassOk) {
                        BlurredPillNav(
                            items = navItems,
                            selected = tab,
                            onSelect = { tab = it },
                            dark = dark,
                            bitmap = barSnapshot,
                        )
                    } else {
                        PillNav(
                            items = navItems,
                            selected = tab,
                            onSelect = { tab = it },
                            dark = dark,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SubRoute(
    title: String,
    onBack: () -> Unit,
    content: @Composable (androidx.compose.foundation.layout.PaddingValues) -> Unit,
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            SmallTopAppBar(
                title = title,
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "返回",
                            modifier = Modifier.size(22.dp),
                        )
                    }
                },
            )
        },
    ) { padding -> content(padding) }
}

/** 底部胶囊导航，照 HyperMusicCover 的悬浮导航栏。 */
@Composable
fun PillNav(
    items: List<Pair<ImageVector, String>>,
    selected: Int,
    onSelect: (Int) -> Unit,
    dark: Boolean,
) {
    val bg = if (dark) Color(0xFF2A2A2C) else Color.White
    val selBg = if (dark) Color(0xFF3A3A3E) else Color(0xFFEDEDED)
    Row(
        modifier = Modifier
            .shadow(12.dp, RoundedCornerShape(60.dp))
            .background(bg, RoundedCornerShape(60.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        items.forEachIndexed { index, (icon, label) ->
            val selectedItem = index == selected
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(60.dp))
                    .background(if (selectedItem) selBg else Color.Transparent)
                    .clickable { onSelect(index) }
                    .padding(horizontal = 26.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    modifier = Modifier.size(24.dp),
                    tint = if (selectedItem) MiuixTheme.colorScheme.onSurface
                    else MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
                Text(
                    text = label,
                    style = MiuixTheme.textStyles.footnote1,
                    color = if (selectedItem) MiuixTheme.colorScheme.onSurface
                    else MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
            }
        }
    }
}

/** 简易双语字符串：优先用系统语言判断，避免为每个字串都加资源。 */
@Composable
private fun stringResourceSafe(zh: String, en: String): String {
    val config = androidx.compose.ui.platform.LocalContext.current.resources.configuration
    val isZh = config.locales[0]?.language?.startsWith("zh") == true
    return if (isZh) zh else en
}


