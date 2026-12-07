package io.github.jumaoli.mifitwatch6.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 带真实背景模糊的胶囊导航栏。
 *
 * 不碰 AGSL runtime shader：页面内容先被录进 GraphicsLayer，隔一段时间取一张位图，
 * 用 Modifier.blur（RenderEffect）模糊后垫在药丸里。这样没有 shader 编译，
 * 走的是另一条渲染管线，和之前崩掉的 miuix backdrop 不是一条路。
 *
 * [bitmap] 为空时退化成半透明底，视觉上仍然是玻璃胶囊。
 */
@Composable
fun BlurredPillNav(
    items: List<Pair<ImageVector, String>>,
    selected: Int,
    onSelect: (Int) -> Unit,
    dark: Boolean,
    bitmap: ImageBitmap?,
) {
    val shape = RoundedCornerShape(60.dp)
    val tint = if (dark) Color(0xFF2A2A2C).copy(alpha = 0.42f) else Color.White.copy(alpha = 0.48f)
    val selBg = if (dark) Color(0xFF3A3A3E).copy(alpha = 0.85f) else Color(0xFFEDEDED).copy(alpha = 0.9f)

    Box(
        modifier = Modifier
            .shadow(18.dp, shape)
            .clip(shape)
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.BottomCenter,
                modifier = Modifier.matchParentSize().blur(22.dp),
            )
        }
        Box(Modifier.matchParentSize().background(tint))
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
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

