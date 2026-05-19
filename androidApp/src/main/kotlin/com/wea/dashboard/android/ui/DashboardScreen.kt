package com.wea.dashboard.android.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wea.dashboard.android.theme.DashboardColors
import com.wea.dashboard.android.theme.DashboardTypography
import com.wea.dashboard.store.DashboardIntent
import com.wea.dashboard.store.DashboardState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    state: DashboardState,
    onIntent: (DashboardIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showMenu by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Dashboard",
                        style = DashboardTypography.titleLarge,
                        color = DashboardColors.OnSurface,
                    )
                },
                actions = {
                    IconButton(onClick = {
                        showMenu = true
                        onIntent(DashboardIntent.OpenMenu)
                    }) {
                        Icon(
                            Icons.Filled.MoreVert,
                            contentDescription = "More options",
                            tint = DashboardColors.OnSurface,
                        )
                    }
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        DropdownMenuItem(
                            text = { Text("Settings") },
                            onClick = { showMenu = false }
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = DashboardColors.Background,
                ),
            )
        },
        containerColor = DashboardColors.Background,
    ) { padding ->
        if (state.isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = DashboardColors.OnSurface)
            }
            return@Scaffold
        }
        state.error?.let { err ->
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(err, color = DashboardColors.OnSurfaceMuted)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { onIntent(DashboardIntent.Retry) }) { Text("Retry") }
                }
            }
            return@Scaffold
        }
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(24.dp))
            BalanceDonut(
                segments = state.donut,
                balance  = state.balance,
                modifier = Modifier.size(260.dp),
            )
            Spacer(Modifier.height(28.dp))
            KpiRow(tiles = state.kpis)
            Spacer(Modifier.height(28.dp))
            CategoryGrid(
                categories = state.categories,
                onCategoryTap = { onIntent(DashboardIntent.OpenCategory(it)) },
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}
