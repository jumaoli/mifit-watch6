package io.github.jumaoli.mifitwatch6.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import io.github.jumaoli.mifitwatch6.BuildConfig
import io.github.jumaoli.mifitwatch6.R

/** 设置页：语言、关于、链接。 */
@Composable
fun SettingsPage(
    contentPadding: PaddingValues,
    onLanguageChanged: () -> Unit,
    onOpenAdvanced: () -> Unit = {},
) {
    val ctx = LocalContext.current
    val uriHandler = LocalUriHandler.current
    var lang by remember { mutableStateOf(Lang.get(ctx)) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding(),
            bottom = contentPadding.calculateBottomPadding() + 24.dp,
        ),
    ) {
        item {
            Card(modifier = Modifier.fillMaxWidth().firstCard()) {
                Column {
                    SettingRow(
                        title = stringResource(R.string.about_language),
                        subtitle = when (lang) {
                            "zh" -> stringResource(R.string.lang_zh)
                            "en" -> stringResource(R.string.lang_en)
                            else -> stringResource(R.string.lang_system)
                        },
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                    ) {
                        LangChip(stringResource(R.string.lang_system), lang == "system") {
                            lang = "system"; Lang.set(ctx, "system"); onLanguageChanged()
                        }
                        LangChip(stringResource(R.string.lang_zh), lang == "zh") {
                            lang = "zh"; Lang.set(ctx, "zh"); onLanguageChanged()
                        }
                        LangChip(stringResource(R.string.lang_en), lang == "en") {
                            lang = "en"; Lang.set(ctx, "en"); onLanguageChanged()
                        }
                    }
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth().nextCard()) {
                Column {
                    SettingRow(
                        title = stringResource(R.string.app_name),
                        subtitle = "${stringResource(R.string.about_version)} ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                    )
                    SettingRow(
                        title = stringResource(R.string.about_scope),
                        subtitle = "com.mi.health",
                    )
                    SettingRow(
                        title = "高级设置",
                        subtitle = "手动填写目标型号与显示名",
                        onClick = onOpenAdvanced,
                    )
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth().nextCard()) {
                Column {
                    SettingRow(
                        title = stringResource(R.string.about_howto),
                        subtitle = stringResource(R.string.about_howto_body),
                    )
                    SettingRow(
                        title = "GitHub",
                        subtitle = "github.com/jumaoli",
                        onClick = { uriHandler.openUri("https://github.com/jumaoli") },
                    )
                }
            }
        }
    }
}

@Composable
private fun LangChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        text = label,
        style = MiuixTheme.textStyles.body2,
        fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
        color = if (selected) MiuixTheme.colorScheme.primary
        else MiuixTheme.colorScheme.onSurfaceVariantSummary,
        modifier = Modifier.clickable(onClick = onClick),
    )
}

