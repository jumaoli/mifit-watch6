package io.github.jumaoli.mifitwatch6.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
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
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TabRow
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.theme.MiuixTheme
import io.github.jumaoli.mifitwatch6.Config
import io.github.jumaoli.mifitwatch6.R

/**
 * 目标身份：和「源设备」页同一套结构——手填 + 三个分组 + 搜索 + 列表单选。
 */
@Composable
fun DevicePickerPage(
    contentPadding: PaddingValues,
    onBack: () -> Unit,
    onSaved: () -> Unit,
) {
    val ctx = LocalContext.current
    val all = remember { Devices.load(ctx) }

    var target by remember { mutableStateOf(Config.target(ctx)) }
    var targetName by remember { mutableStateOf(Config.targetName(ctx)) }
    var query by remember { mutableStateOf("") }
    var group by remember { mutableStateOf("") }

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
                    value = target,
                    onValueChange = { target = it },
                    label = "目标型号（可手填）",
                    singleLine = false,
                    maxLines = 4,
                )
            }
        }

        item(key = "name") {
            Card(modifier = Modifier.fillMaxWidth().nextCard()) {
                TextField(
                    value = targetName,
                    onValueChange = { targetName = it },
                    label = stringResource(R.string.target_name_label),
                    singleLine = true,
                )
            }
        }

        item(key = "section") {
            Text(
                text = "从库里选（当前 ${counts.values.sum()} 条）",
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
                        val chosen = dev.model == target
                        SettingRow(
                            title = dev.name,
                            subtitle = buildString {
                                append(dev.model)
                                if (dev.pdId > 0) {
                                    append("   pd_id=")
                                    append(dev.pdId)
                                }
                                if (dev.kind == "third_party") append("   · 第三方")
                                if (dev.env == "switch") append("   · 切换环境")
                            },
                            onClick = {
                                target = dev.model
                                targetName = dev.name
                            },
                            trailing = if (chosen) {
                                {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = MiuixTheme.colorScheme.primary,
                                    )
                                }
                            } else {
                                null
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
                        if (target.isBlank()) return@Button
                        Config.save(ctx, Config.sources(ctx), target, Config.sourceName(ctx), targetName)
                        Toast.makeText(ctx, R.string.saved_toast, Toast.LENGTH_LONG).show()
                        onSaved()
                    },
                    modifier = Modifier.weight(1f).height(48.dp),
                ) { Text(stringResource(R.string.save)) }
            }
        }
    }
}

