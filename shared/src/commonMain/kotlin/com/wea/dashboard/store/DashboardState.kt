package com.wea.dashboard.store

import com.wea.dashboard.domain.*

data class DashboardState(
    val isLoading: Boolean = true,
    val balance: Money = Money(0),
    val donut: List<DonutSegment> = emptyList(),
    val kpis: List<KpiTileModel> = emptyList(),
    val categories: List<Category> = emptyList(),
    val error: String? = null,
)

sealed interface DashboardIntent {
    data object Load : DashboardIntent
    data object Refresh : DashboardIntent
    data object Retry : DashboardIntent
    data object OpenMenu : DashboardIntent
    data class OpenCategory(val categoryId: String) : DashboardIntent
}

sealed interface DashboardEffect {
    data object ShowMenu : DashboardEffect
    data class NavigateToCategory(val categoryId: String) : DashboardEffect
}
