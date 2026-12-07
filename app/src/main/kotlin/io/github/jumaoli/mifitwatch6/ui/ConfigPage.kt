package io.github.jumaoli.mifitwatch6.ui

import android.widget.Toast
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Switch
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.theme.MiuixTheme
import io.github.jumaoli.mifitwatch6.Config
import io.github.jumaoli.mifitwatch6.R

@Composable
fun ConfigPage(padding: PaddingValues, onPickTarget: () -> Unit) {
    val ctx = LocalContext.current
    val devices = remember { Devices.load(ctx) }

    var enabled by remember { mutableStateOf(Config.isEnabled(ctx)) }
    var target by remember { mutableStateOf(Config.target(ctx)) }
    var targetName by remember { mutableStateOf(Config.targetName(ctx)) }
    var sources by remember { mutableStateOf(Config.sources(ctx)) }
    var sourceName by remember { mutableStateOf(Config.sourceName(ctx)) }

    val prettyTarget = remember(target) {
        devices.firstOrNull { it.model == target }?.name ?: targetName
    }

    LazyColumn(
        modifier = Modifier
            .padding(padding)
            .fillMaxWidth(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.enable_spoof),
                            style = MiuixTheme.textStyles.main,
                        )
                        Text(
                            text = stringResource(
                                if (enabled) R.string.status_on else R.string.status_off
                            ),
                            style = MiuixTheme.textStyles.footnote1,
                            color = if (enabled) MiuixTheme.colorScheme.primary
                            else MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        )
                    }
                    Switch(checked = enabled, onCheckedChange = {
                        enabled = it
                        Config.setEnabled(ctx, it)
                    })
                }
            }
        }

        item {
            Card(modifier = Modifier.clickable { onPickTarget() }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.target_section),
                            style = MiuixTheme.textStyles.main,
                        )
                        Text(
                            text = prettyTarget,
                            style = MiuixTheme.textStyles.body2,
                        )
                        Text(
                            text = target,
                            style = MiuixTheme.textStyles.footnote1,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        )
                    }
                    Text(
                        text = stringResource(R.string.pick_device),
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.primary,
                    )
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.source_section),
                        style = MiuixTheme.textStyles.main,
                    )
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
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = {
                        if (target.isBlank()) return@Button
                        Config.save(ctx, sources, target, sourceName, targetName)
                        Toast.makeText(ctx, R.string.saved_toast, Toast.LENGTH_LONG).show()
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    Text(stringResource(R.string.save))
                }
                Button(
                    onClick = {
                        Config.reset(ctx)
                        Config.setEnabled(ctx, true)
                        enabled = true
                        sources = Config.sources(ctx)
                        target = Config.target(ctx)
                        targetName = Config.targetName(ctx)
                        sourceName = Config.sourceName(ctx)
                        Toast.makeText(ctx, R.string.reset_toast, Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    Text(stringResource(R.string.reset))
                }
            }
        }
    }
}


