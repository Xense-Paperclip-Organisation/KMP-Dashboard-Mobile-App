package com.wea.dashboard.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.wea.dashboard.android.theme.DashboardTheme
import com.wea.dashboard.android.ui.DashboardScreen
import com.wea.dashboard.store.DashboardStore
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {
    private val store: DashboardStore by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DashboardTheme {
                val state by store.state.collectAsState()
                DashboardScreen(state = state, onIntent = store::dispatch)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        store.destroy()
    }
}
