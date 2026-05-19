package com.wea.dashboard.android.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wea.dashboard.android.theme.DashboardColors
import com.wea.dashboard.android.theme.DashboardTypography
import com.wea.dashboard.domain.Category

@Composable
fun CategoryCell(
    category: Category,
    onTap: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tint = Color(
        android.graphics.Color.parseColor(category.colorHex)
    )
    Column(
        modifier = modifier
            .clickable(role = Role.Button) { onTap(category.id) }
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Generic icon placeholder — real icons ship as drawable vectors named ic_<iconName>
        // using a unicode-based text fallback for the build-time artifact (no vector assets needed)
        val iconChar = when (category.iconName) {
            "family"        -> "👨‍👩‍👧"
            "purchases"     -> "🛍"
            "food"          -> "🍴"
            "personal"      -> "🎁"
            "entertainment" -> "🎈"
            "transport"     -> "🚗"
            else -> "●"
        }
        Text(
            text = iconChar,
            style = androidx.compose.ui.text.TextStyle(fontSize = 36.sp, color = tint),
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = category.label,
            style = DashboardTypography.labelMedium.copy(color = DashboardColors.OnSurface),
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun CategoryGrid(
    categories: List<Category>,
    onCategoryTap: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val rows = categories.chunked(3)
    Column(modifier = modifier) {
        rows.forEach { row ->
            Row(Modifier.fillMaxWidth()) {
                row.forEach { cat ->
                    CategoryCell(
                        category = cat,
                        onTap = onCategoryTap,
                        modifier = Modifier.weight(1f),
                    )
                }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

private val Int.sp get() = androidx.compose.ui.unit.TextUnit(this.toFloat(), androidx.compose.ui.unit.TextUnitType.Sp)
