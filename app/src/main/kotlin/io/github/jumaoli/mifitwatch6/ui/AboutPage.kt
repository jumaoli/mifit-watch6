package io.github.jumaoli.mifitwatch6.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import io.github.jumaoli.mifitwatch6.BuildConfig
import io.github.jumaoli.mifitwatch6.R

@Composable
fun AboutPage(padding: PaddingValues, onLanguageChanged: () -> Unit) {
    val ctx = LocalContext.current
    val uriHandler = LocalUriHandler.current
    var lang by remember { mutableStateOf(Lang.get(ctx)) }

    LazyColumn(
        modifier = Modifier
            .padding(padding)
            .fillMaxWidth(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MiuixTheme.textStyles.title3,
                    )
                    Text(
                        text = stringResource(R.string.about_desc),
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                    Text(
                        text = "${stringResource(R.string.about_version)} ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                    Text(
                        text = "${stringResource(R.string.about_scope)} com.mi.health",
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.about_language),
                        style = MiuixTheme.textStyles.main,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        LangChip(stringResource(R.string.lang_system), lang == "system") {
                            lang = "system"
                            Lang.set(ctx, "system")
                            onLanguageChanged()
                        }
                        LangChip(stringResource(R.string.lang_zh), lang == "zh") {
                            lang = "zh"
                            Lang.set(ctx, "zh")
                            onLanguageChanged()
                        }
                        LangChip(stringResource(R.string.lang_en), lang == "en") {
                            lang = "en"
                            Lang.set(ctx, "en")
                            onLanguageChanged()
                        }
                    }
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.about_howto),
                        style = MiuixTheme.textStyles.main,
                    )
                    Text(
                        text = stringResource(R.string.about_howto_body),
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                }
            }
        }

        item {
            Card(modifier = Modifier.clickable {
                uriHandler.openUri("https://github.com/jumaoli")
            }) {
                Text(
                    text = "GitHub",
                    style = MiuixTheme.textStyles.main,
                    color = MiuixTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun LangChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        text = label,
        style = MiuixTheme.textStyles.body2,
        color = if (selected) MiuixTheme.colorScheme.primary
        else MiuixTheme.colorScheme.onSurfaceVariantSummary,
        modifier = Modifier.clickable { onClick() },
    )
}


