package io.github.jumaoli.mifitwatch6.ui

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.BlendColorEntry
import top.yukonga.miuix.kmp.blur.BlurDefaults
import top.yukonga.miuix.kmp.blur.textureBlur
import top.yukonga.miuix.kmp.material.EdgeStrokes
import top.yukonga.miuix.kmp.material.edgeStroke
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 液态玻璃导航栏的防崩暗桩。
 *
 * 这台机器上 AGSL 背景模糊有可能把 RenderThread 打崩（SIGSEGV），崩了进程直接没，
 * 用户再打开就是无限闪退。所以在启用玻璃前先落一个 pending 标记，活过 2.5 秒才算成功；
 * 下次启动如果发现 pending 还在，说明上次崩了，自动退回普通胶囊导航。
 */
object GlassGuard {
    private const val FILE = "ui"
    private const val KEY = "glass_pending"

    private fun sp(ctx: Context) = ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun usable(ctx: Context): Boolean = !sp(ctx).getBoolean(KEY, false)

    fun markPending(ctx: Context) {
        sp(ctx).edit().putBoolean(KEY, true).commit()
    }

    fun markOk(ctx: Context) {
        sp(ctx).edit().putBoolean(KEY, false).commit()
    }
}

/** 液态玻璃胶囊导航：背景模糊 + 边缘高光 + 投影，内容沿用原来的图标文字样式。 */
@Composable
fun GlassPillNav(
    items: List<Pair<ImageVector, String>>,
    selected: Int,
    onSelect: (Int) -> Unit,
    backdrop: Backdrop,
    dark: Boolean,
) {
    val shape = RoundedCornerShape(60.dp)
    val tint = if (dark) Color(0xFF2A2A2C).copy(alpha = 0.55f) else Color.White.copy(alpha = 0.62f)
    val selBg = if (dark) Color(0xFF3A3A3E) else Color(0xFFEDEDED)

    Box(
        modifier = Modifier
            .shadow(18.dp, shape)
            .textureBlur(
                backdrop = backdrop,
                shape = shape,
                blurRadius = 25f,
                colors = BlurDefaults.blurColors(
                    blendColors = listOf(BlendColorEntry(color = tint)),
                ),
            )
            .edgeStroke(
                shape = shape,
                stroke = if (dark) EdgeStrokes.MiddleDark else EdgeStrokes.MiddleLight,
            )
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Row(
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
}
