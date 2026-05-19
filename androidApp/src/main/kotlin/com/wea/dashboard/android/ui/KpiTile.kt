package com.wea.dashboard.android.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wea.dashboard.android.theme.DashboardColors
import com.wea.dashboard.android.theme.DashboardTypography
import com.wea.dashboard.domain.KpiTileModel

@Composable
fun KpiTile(model: KpiTileModel, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
        Canvas(modifier = Modifier.height(32.dp).fillMaxWidth()) {
            val barCount = model.bars.size
            if (barCount == 0) return@Canvas
            val barWidth = size.width / (barCount * 2f)
            model.bars.forEachIndexed { i, bar ->
                val barHeight = size.height * bar.heightFraction.coerceIn(0f, 1f)
                val hex = bar.colorHex.trimStart('#').toLong(16)
                val color = Color(
                    red   = ((hex shr 16) and 0xFF).toInt() / 255f,
                    green = ((hex shr 8)  and 0xFF).toInt() / 255f,
                    blue  = (hex          and 0xFF).toInt() / 255f,
                )
                val x = i * 2f * barWidth + barWidth / 2f
                drawRect(
                    color = color,
                    topLeft = androidx.compose.ui.geometry.Offset(x, size.height - barHeight),
                    size = androidx.compose.ui.geometry.Size(barWidth, barHeight),
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = model.caption,
            style = DashboardTypography.bodySmall.copy(color = DashboardColors.OnSurfaceMuted),
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun KpiRow(tiles: List<KpiTileModel>, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        tiles.forEach { tile ->
            KpiTile(model = tile, modifier = Modifier.weight(1f).padding(horizontal = 8.dp))
        }
    }
}
