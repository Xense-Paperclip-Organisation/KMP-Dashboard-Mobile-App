package com.wea.dashboard.android.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wea.dashboard.android.theme.DashboardColors
import com.wea.dashboard.domain.DonutSegment
import com.wea.dashboard.domain.Money
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun BalanceDonut(
    segments: List<DonutSegment>,
    balance: Money,
    modifier: Modifier = Modifier,
) {
    val textMeasurer = rememberTextMeasurer()
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = size.minDimension * 0.20f
            val radius = (size.minDimension - strokeWidth) / 2f
            val topLeft = Offset((size.width - 2 * radius) / 2f, (size.height - 2 * radius) / 2f)
            val arcSize = Size(2 * radius, 2 * radius)
            val gapDeg = 2f
            val totalGap = gapDeg * segments.size
            val total = segments.sumOf { it.percent }.toFloat()

            var startAngle = -90f
            segments.forEach { seg ->
                val sweep = (seg.percent / total) * (360f - totalGap)
                val hex = seg.colorHex.trimStart('#').toLong(16)
                val color = Color(
                    red   = ((hex shr 16) and 0xFF).toInt() / 255f,
                    green = ((hex shr 8)  and 0xFF).toInt() / 255f,
                    blue  = (hex          and 0xFF).toInt() / 255f,
                )
                drawArc(
                    color = color,
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(strokeWidth),
                )
                // label at centroid
                val midAngle = Math.toRadians((startAngle + sweep / 2).toDouble())
                val labelRadius = radius
                val cx = size.width / 2f + (labelRadius * cos(midAngle)).toFloat()
                val cy = size.height / 2f + (labelRadius * sin(midAngle)).toFloat()
                val measured = textMeasurer.measure(
                    seg.label,
                    style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White),
                )
                drawText(
                    textMeasurer,
                    seg.label,
                    topLeft = Offset(cx - measured.size.width / 2f, cy - measured.size.height / 2f),
                    style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White),
                )
                startAngle += sweep + gapDeg
            }
        }
        // Centre balance label
        Text(
            text = balance.formatted,
            style = TextStyle(
                fontSize = 26.sp,
                fontWeight = FontWeight.SemiBold,
                color = DashboardColors.OnSurface,
            ),
        )
    }
}
