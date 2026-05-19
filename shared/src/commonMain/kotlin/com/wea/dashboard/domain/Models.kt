package com.wea.dashboard.domain

data class Money(val amountMinor: Long, val currency: String = "USD") {
    val formatted: String get() {
        val dollars = amountMinor / 100
        val cents = amountMinor % 100
        return if (cents == 0L) "\$${formatThousands(dollars)}"
        else "\$${formatThousands(dollars)}.${cents.toString().padStart(2, '0')}"
    }
    private fun formatThousands(n: Long): String {
        val s = n.toString()
        val sb = StringBuilder()
        s.reversed().forEachIndexed { i, c ->
            if (i > 0 && i % 3 == 0) sb.append(',')
            sb.append(c)
        }
        return sb.reverse().toString()
    }
}

data class DonutSegment(
    val id: String,
    val percent: Int,
    val colorHex: String,
    val label: String,
)

data class KpiTileModel(
    val id: String,
    val caption: String,
    val bars: List<KpiBar>,
)

data class KpiBar(val heightFraction: Float, val colorHex: String)

data class Category(
    val id: String,
    val label: String,
    val iconName: String,
    val colorHex: String,
)

data class Dashboard(
    val balance: Money,
    val donut: List<DonutSegment>,
    val kpis: List<KpiTileModel>,
    val categories: List<Category>,
)
