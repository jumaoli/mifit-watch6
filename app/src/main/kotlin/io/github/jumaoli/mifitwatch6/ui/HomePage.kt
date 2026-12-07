package io.github.jumaoli.mifitwatch6.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import io.github.jumaoli.mifitwatch6.BuildConfig
import io.github.jumaoli.mifitwatch6.Config

/**
 * 主页：状态卡 + 功能卡列表，布局照 HyperMusicCover 的 HomePageView。
 */
@Composable
fun HomePage(
    contentPadding: PaddingValues,
    enabled: Boolean,
    targetLabel: String,
    targetModel: String,
    sourceLabel: String,
    onToggle: (Boolean) -> Unit,
    onPickTarget: () -> Unit,
    onEditSource: () -> Unit,
    onOpenChangelog: () -> Unit,
    onRefresh: () -> Unit,
) {
    val dark = isSystemInDarkTheme()
    val okBg = if (dark) StatusColors.okDark else StatusColors.okLight
    val okIcon = StatusColors.okIcon

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding(),
            bottom = contentPadding.calculateBottomPadding() + 24.dp,
        ),
        verticalArrangement = Arrangement.Top,
    ) {
        item(key = "status") {
            Card(
                modifier = Modifier.fillMaxWidth().firstCard(),
                colors = top.yukonga.miuix.kmp.basic.CardDefaults.defaultColors(color = okBg),
            ) {
                // 三个元素叠放：左上标题、左下应用名、右下角超大图标（照 HyperMusicCover 的卡片）
                Box(modifier = Modifier.fillMaxWidth().height(172.dp)) {
                    Icon(
                        imageVector = if (enabled) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                        contentDescription = null,
                        tint = if (enabled) okIcon else StatusColors.badIcon,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(27.dp, 31.dp)
                            .size(110.dp),
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(16.dp, 14.dp),
                    ) {
                        Text(
                            text = if (enabled) "模块已激活" else "已停用",
                            style = MiuixTheme.textStyles.title3,
                            fontWeight = FontWeight.Medium,
                        )
                        Text(
                            text = "v" + BuildConfig.VERSION_NAME,
                            style = MiuixTheme.textStyles.body2,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        )
                    }
                    Text(
                        text = "手表身份替换",
                        style = MiuixTheme.textStyles.body1,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp, 10.dp),
                    )
                }
            }
        }

        item(key = "target") {
            Card(modifier = Modifier.fillMaxWidth().nextCard()) {
                SettingRow(
                    title = "目标身份",
                    subtitle = "$targetLabel  ·  $targetModel",
                    onClick = onPickTarget,
                )
                SettingRow(
                    title = "源设备",
                    subtitle = sourceLabel,
                    onClick = onEditSource,
                )
                SettingRow(
                    title = "启用替换",
                    subtitle = if (enabled) "生效中" else "已停用",
                    trailing = {
                        top.yukonga.miuix.kmp.basic.Switch(
                            checked = enabled,
                            onCheckedChange = onToggle,
                        )
                    },
                )
            }
        }

        item(key = "more") {
            Card(modifier = Modifier.fillMaxWidth().nextCard()) {
                SettingRow(
                    title = "更新日志",
                    subtitle = "v" + BuildConfig.VERSION_NAME,
                    onClick = onOpenChangelog,
                )
            }
        }

        item(key = "refresh") {
            Row(
                modifier = Modifier.fillMaxWidth().nextCard().padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onRefresh) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "刷新",
                        tint = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }
    }
}



