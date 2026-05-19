package com.wea.dashboard.android.di

import com.wea.dashboard.di.dashboardModule
import org.koin.dsl.module

val appModule = module {
    includes(dashboardModule)
}
