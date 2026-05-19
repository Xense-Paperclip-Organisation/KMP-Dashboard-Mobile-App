package com.wea.dashboard.store

import com.wea.dashboard.domain.LoadDashboardUseCase
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class DashboardStore(
    private val loadDashboard: LoadDashboardUseCase,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.Default,
) {
    private val scope = CoroutineScope(SupervisorJob() + ioDispatcher)
    private val _state = MutableStateFlow(DashboardState())
    val state: StateFlow<DashboardState> = _state.asStateFlow()

    private val _effects = MutableSharedFlow<DashboardEffect>(extraBufferCapacity = 8)
    val effects: SharedFlow<DashboardEffect> = _effects.asSharedFlow()

    init { dispatch(DashboardIntent.Load) }

    fun dispatch(intent: DashboardIntent) {
        when (intent) {
            DashboardIntent.Load, DashboardIntent.Refresh, DashboardIntent.Retry -> fetchData()
            DashboardIntent.OpenMenu -> scope.launch { _effects.emit(DashboardEffect.ShowMenu) }
            is DashboardIntent.OpenCategory -> scope.launch {
                _effects.emit(DashboardEffect.NavigateToCategory(intent.categoryId))
            }
        }
    }

    private fun fetchData() {
        _state.update { DashboardReducer.reduce(it, StartLoading) }
        scope.launch {
            val result = loadDashboard()
            _state.update { state ->
                result.fold(
                    onSuccess = { DashboardReducer.reduce(state, LoadSuccess(it)) },
                    onFailure = { DashboardReducer.reduce(state, LoadFailure(it.message ?: "Unknown error")) },
                )
            }
        }
    }

    fun destroy() { scope.cancel() }
}
