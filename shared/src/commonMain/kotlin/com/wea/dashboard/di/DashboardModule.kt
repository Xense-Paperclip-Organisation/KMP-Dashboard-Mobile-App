package com.wea.dashboard.di

import com.wea.dashboard.data.FakeDashboardRepository
import com.wea.dashboard.domain.DashboardRepository
import com.wea.dashboard.domain.LoadDashboardUseCase
import com.wea.dashboard.store.DashboardStore
import org.koin.dsl.module

val dashboardModule = module {
    single<DashboardRepository> { FakeDashboardRepository() }
    factory { LoadDashboardUseCase(get()) }
    factory { DashboardStore(get()) }
}
