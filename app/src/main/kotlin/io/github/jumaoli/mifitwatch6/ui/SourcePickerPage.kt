package io.github.jumaoli.mifitwatch6.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Checkbox
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TabRow
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.theme.MiuixTheme
import io.github.jumaoli.mifitwatch6.Config
import io.github.jumaoli.mifitwatch6.R

/**
 * 源设备：既能从库里多选，也能自己手填型号。
 *
 * 型号列表（逗号分隔字符串）是唯一事实来源：
 * - 手填：直接改文本
 * - 勾选：往字符串里加/删对应型号
 * 两者实时互通。
 */
@Composable
fun SourcePickerPage(
    contentPadding: PaddingValues,
    onBack: () -> Unit,
    onSaved: () -> Unit,
) {
    val ctx = LocalContext.current
    val all = remember { Devices.load(ctx) }

    var sources by remember { mutableStateOf(Config.sources(ctx)) }
    var prefix by remember { mutableStateOf(Config.sourceName(ctx)) }
    var query by remember { mutableStateOf("") }
    // 分组筛选："" 全部 / "reg" 注册表 / "doc" 文档 / "switch" 切换环境
    var group by remember { mutableStateOf("") }

    val selected = remember(sources) { parseModels(sources) }
    val counts = remember(all) {
        mapOf(
            "reg" to all.count { groupOf(it) == "reg" },
            "doc" to all.count { groupOf(it) == "doc" },
            "switch" to all.count { groupOf(it) == "switch" },
        )
    }
    val filtered = remember(query, all, group) {
        all.filter { d ->
            (group.isEmpty() || groupOf(d) == group) && (
                query.isBlank() || d.name.contains(query, true) ||
                    d.model.contains(query, true) || d.pdId.toString().contains(query)
                )
        }
    }

    BackHandler(onBack = onBack)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding(),
            bottom = contentPadding.calculateBottomPadding() + 24.dp,
        ),
    ) {
        item(key = "manual") {
            Card(modifier = Modifier.fillMaxWidth().firstCard()) {
                TextField(
                    value = sources,
                    onValueChange = { sources = it },
                    label = "源型号（逗号分隔，可手填）",
                    singleLine = false,
                    maxLines = 4,
                )
            }
        }

        item(key = "prefix") {
            Card(modifier = Modifier.fillMaxWidth().nextCard()) {
                TextField(
                    value = prefix,
                    onValueChange = { prefix = it },
                    label = stringResource(R.string.source_name_label),
                    singleLine = true,
                )
            }
        }

        item(key = "section") {
            Text(
                text = "从库里选（可多选，已选 ${selected.size} 个；「新增」= 切换环境后出现的）",
                style = MiuixTheme.textStyles.footnote1,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(start = 24.dp, top = 4.dp, bottom = 8.dp),
            )
        }

        item(key = "tabs") {
            TabRow(
                tabs = listOf("全部", "注册表", "文档", "新增"),
                minWidth = 60.dp,
                maxWidth = 200.dp,
                itemSpacing = 6.dp,
                selectedTabIndex = TAB_GROUPS.indexOf(group),
                onTabSelected = { group = TAB_GROUPS[it] },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .padding(bottom = 12.dp),
            )
        }

        item(key = "search") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .padding(bottom = 12.dp)
            ) {
                TextField(
                    value = query,
                    onValueChange = { query = it },
                    label = stringResource(R.string.search_hint),
                    singleLine = true,
                )
            }
        }

        filtered.chunked(8).forEachIndexed { index, chunk ->
            item(key = "group$index") {
                Card(modifier = Modifier.fillMaxWidth().nextCard()) {
                    chunk.forEach { dev ->
                        val checked = selected.contains(dev.model)
                        val subtitle = buildString {
                            append(dev.model)
                            if (dev.pdId > 0) {
                                append("   pd_id=")
                                append(dev.pdId)
                            }
                            if (dev.kind == "third_party") {
                                append("   · 第三方")
                            } else if (dev.pdId == 0) {
                                append("   · 仅文档收录")
                            }
                            if (dev.env == "switch") {
                                append("   · 切换环境")
                            }
                            if (dev.aliasOf.isNotEmpty()) {
                                append(" · ")
                                append(dev.aliasOf)
                                append(" 的区域别名")
                            }
                        }
                        SettingRow(
                            title = dev.name,
                            subtitle = subtitle,
                            onClick = {
                                sources = toggleModel(sources, dev.model)
                                if (!checked && prefix.isBlank()) prefix = dev.name
                            },
                            trailing = {
                                Checkbox(
                                    state = if (checked) androidx.compose.ui.state.ToggleableState.On
                                    else androidx.compose.ui.state.ToggleableState.Off,
                                    onClick = {
                                        sources = toggleModel(sources, dev.model)
                                        if (!checked && prefix.isBlank()) prefix = dev.name
                                    },
                                )
                            },
                        )
                    }
                }
            }
        }

        item(key = "save") {
            Row(
                modifier = Modifier.fillMaxWidth().nextCard(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Button(
                    onClick = {
                        if (sources.isBlank()) return@Button
                        Config.save(ctx, sources, Config.target(ctx), prefix, Config.targetName(ctx))
                        Toast.makeText(ctx, R.string.saved_toast, Toast.LENGTH_LONG).show()
                        onSaved()
                    },
                    modifier = Modifier.weight(1f).height(48.dp),
                ) { Text(stringResource(R.string.save)) }
            }
        }
    }
}

private fun parseModels(raw: String): Set<String> =
    raw.split(",", "，", " ").map { it.trim() }.filter { it.isNotEmpty() }.toSet()

private fun toggleModel(raw: String, model: String): String {
    val set = parseModels(raw).toMutableSet()
    if (!set.add(model)) set.remove(model)
    return set.joinToString(",")
}



internal fun groupOf(d: Device): String = d.group.ifEmpty {
    when {
        d.env == "switch" -> "switch"
        d.pdId > 0 -> "reg"
        else -> "doc"
    }
}

/** TabRow 的四个档位：全部 / 注册表 / 文档 / 切换环境。 */
internal val TAB_GROUPS = listOf("", "reg", "doc", "switch")
