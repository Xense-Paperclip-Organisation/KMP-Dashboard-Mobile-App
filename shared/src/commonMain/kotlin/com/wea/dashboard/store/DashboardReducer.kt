package com.wea.dashboard.store

import com.wea.dashboard.domain.Dashboard

internal sealed interface ReducerInput
internal data class LoadSuccess(val data: Dashboard) : ReducerInput
internal data class LoadFailure(val message: String) : ReducerInput
internal data object StartLoading : ReducerInput

internal object DashboardReducer {
    fun reduce(state: DashboardState, input: ReducerInput): DashboardState = when (input) {
        StartLoading -> state.copy(isLoading = true, error = null)
        is LoadSuccess -> DashboardState(
            isLoading = false,
            balance = input.data.balance,
            donut = input.data.donut,
            kpis = input.data.kpis,
            categories = input.data.categories,
            error = null,
        )
        is LoadFailure -> state.copy(isLoading = false, error = input.message)
    }
}
