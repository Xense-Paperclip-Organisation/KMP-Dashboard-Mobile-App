package com.wea.dashboard.data

import com.wea.dashboard.domain.*

class FakeDashboardRepository : DashboardRepository {
    override suspend fun getDashboard(): Result<Dashboard> = Result.success(
        Dashboard(
            balance = Money(amountMinor = 563900),
            donut = listOf(
                DonutSegment("blue",   17, "#2F6FA6", "17%"),
                DonutSegment("orange", 13, "#E6783A", "13%"),
                DonutSegment("purple", 20, "#6E40C9", "20%"),
                DonutSegment("yellow",  9, "#E8B935",  "9%"),
                DonutSegment("red",    23, "#D33D4F", "23%"),
                DonutSegment("teal",   18, "#3FA9A6", "18%"),
            ),
            kpis = listOf(
                KpiTileModel(
                    id = "kpi1",
                    caption = "Solum facilis ne vim,\ntractatos petentium",
                    bars = listOf(
                        KpiBar(0.6f, "#D33D4F"),
                        KpiBar(1.0f, "#3FA9A6"),
                        KpiBar(0.4f, "#D33D4F"),
                        KpiBar(0.7f, "#3FA9A6"),
                    ),
                ),
                KpiTileModel(
                    id = "kpi2",
                    caption = "Solum facilis ne vim,\ntractatos petentium",
                    bars = listOf(
                        KpiBar(0.5f, "#E8B935"),
                        KpiBar(0.9f, "#2F6FA6"),
                        KpiBar(0.3f, "#E8B935"),
                        KpiBar(0.8f, "#2F6FA6"),
                    ),
                ),
            ),
            categories = listOf(
                Category("family",        "Family",        "family",        "#D33D4F"),
                Category("purchases",     "Purchases",     "purchases",     "#3FA9A6"),
                Category("food",          "Food",          "food",          "#E6783A"),
                Category("personal",      "Personal",      "personal",      "#2F6FA6"),
                Category("entertainment", "Entertainment", "entertainment", "#6E40C9"),
                Category("transport",     "Transport",     "transport",     "#E8B935"),
            ),
        )
    )
}
