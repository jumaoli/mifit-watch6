package io.github.jumaoli.mifitwatch6.ui

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.window.Dialog
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.theme.MiuixTheme
import io.github.jumaoli.mifitwatch6.Config
import io.github.jumaoli.mifitwatch6.R

/** 编辑源/目标型号与显示名，以及序列号、软件版本、pd_id。 */
@Composable
fun EditPage(
    contentPadding: PaddingValues,
    onSaved: () -> Unit,
) {
    val ctx = LocalContext.current
    val devices = remember { Devices.load(ctx).filter { it.pdId > 0 } }

    var sources by remember { mutableStateOf(Config.sources(ctx)) }
    var sourceName by remember { mutableStateOf(Config.sourceName(ctx)) }
    var target by remember { mutableStateOf(Config.target(ctx)) }
    var targetName by remember { mutableStateOf(Config.targetName(ctx)) }
    var sn by remember { mutableStateOf(Config.sn(ctx)) }
    var fw by remember { mutableStateOf(Config.fw(ctx)) }
    var deviceModel by remember { mutableStateOf(Config.deviceModel(ctx)) }
    var mac by remember { mutableStateOf(Config.mac(ctx)) }
    var pdIdSrc by remember { mutableStateOf(Config.pdIdSource(ctx)) }
    var pdIdTgt by remember { mutableStateOf(Config.pdIdTarget(ctx)) }
    // 正在从库里挑 pd_id 的字段："src" / "tgt" / null
    var picker by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding(),
            bottom = contentPadding.calculateBottomPadding() + 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        item {
            Card(modifier = Modifier.fillMaxWidth().firstCard()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    TextField(
                        value = sources,
                        onValueChange = { sources = it },
                        label = stringResource(R.string.source_models_label),
                        singleLine = true,
                    )
                    TextField(
                        value = sourceName,
                        onValueChange = { sourceName = it },
                        label = stringResource(R.string.source_name_label),
                        singleLine = true,
                    )
                }
            }
        }
        item {
            Card(modifier = Modifier.fillMaxWidth().nextCard()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    TextField(
                        value = target,
                        onValueChange = { target = it },
                        label = stringResource(R.string.target_model_label),
                        singleLine = true,
                    )
                    TextField(
                        value = targetName,
                        onValueChange = { targetName = it },
                        label = stringResource(R.string.target_name_label),
                        singleLine = true,
                    )
                }
            }
        }
        item {
            Card(modifier = Modifier.fillMaxWidth().nextCard()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    TextField(
                        value = sn,
                        onValueChange = { sn = it },
                        label = "设备序列号（留空不改）",
                        singleLine = true,
                    )
                    TextField(
                        value = fw,
                        onValueChange = { fw = it },
                        label = "软件版本（留空不改）",
                        singleLine = true,
                    )
                    TextField(
                        value = deviceModel,
                        onValueChange = { deviceModel = it },
                        label = "设备型号（留空不改，如 M2505W1）",
                        singleLine = true,
                    )
                    TextField(
                        value = mac,
                        onValueChange = { mac = it },
                        label = "MAC 地址（留空不改）",
                        singleLine = true,
                    )
                    TextField(
                        value = pdIdSrc,
                        onValueChange = { pdIdSrc = it },
                        label = "源 pd_id（留空表示不限制）",
                        singleLine = true,
                    )
                    TextField(
                        value = pdIdTgt,
                        onValueChange = { pdIdTgt = it },
                        label = "目标 pd_id（留空不改）",
                        singleLine = true,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                        PickerLink("从库里选源 pd_id") { picker = "src" }
                        PickerLink("从库里选目标 pd_id") { picker = "tgt" }
                    }
                }
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth().nextCard(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Button(
                    onClick = {
                        if (target.isNotBlank()) {
                            Config.save(ctx, sources, target, sourceName, targetName)
                            Config.setSn(ctx, sn)
                            Config.setFw(ctx, fw)
                            Config.setDeviceModel(ctx, deviceModel)
                            Config.setMac(ctx, mac)
                            Config.setPdIdSource(ctx, pdIdSrc)
                            Config.setPdIdTarget(ctx, pdIdTgt)
                            Toast.makeText(ctx, R.string.saved_toast, Toast.LENGTH_LONG).show()
                            onSaved()
                        }
                    },
                    modifier = Modifier.weight(1f).height(48.dp),
                ) { Text(stringResource(R.string.save)) }
                Button(
                    onClick = {
                        Config.reset(ctx)
                        sources = Config.sources(ctx)
                        sourceName = Config.sourceName(ctx)
                        target = Config.target(ctx)
                        targetName = Config.targetName(ctx)
                        sn = Config.sn(ctx)
                        fw = Config.fw(ctx)
                        deviceModel = Config.deviceModel(ctx)
                        mac = Config.mac(ctx)
                        pdIdSrc = Config.pdIdSource(ctx)
                        pdIdTgt = Config.pdIdTarget(ctx)
                        Toast.makeText(ctx, R.string.reset_toast, Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.weight(1f).height(48.dp),
                ) { Text(stringResource(R.string.reset)) }
            }
        }
    }

    if (picker != null) {
        Dialog(onDismissRequest = { picker = null }) {
            Card(modifier = Modifier.fillMaxWidth().heightIn(max = 520.dp)) {
                LazyColumn {
                    items(devices) { d ->
                        SettingRow(
                            title = d.name,
                            subtitle = "${d.model}   pd_id=${d.pdId}",
                            onClick = {
                                if (picker == "src") pdIdSrc = d.pdId.toString()
                                else pdIdTgt = d.pdId.toString()
                                picker = null
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PickerLink(label: String, onClick: () -> Unit) {
    Text(
        text = label,
        style = MiuixTheme.textStyles.body2,
        fontWeight = FontWeight.Medium,
        color = MiuixTheme.colorScheme.primary,
        modifier = Modifier.clickable(onClick = onClick),
    )
}
