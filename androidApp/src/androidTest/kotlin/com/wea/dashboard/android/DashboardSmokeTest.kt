package com.wea.dashboard.android

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DashboardSmokeTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    @Test fun dashboardScreenLoads() {
        rule.onNodeWithText("Dashboard").assertIsDisplayed()
    }

    @Test fun balanceVisible() {
        rule.onNodeWithText("\$5,639").assertIsDisplayed()
    }

    @Test fun categoriesVisible() {
        rule.onNodeWithText("Family").assertIsDisplayed()
        rule.onNodeWithText("Purchases").assertIsDisplayed()
        rule.onNodeWithText("Food").assertIsDisplayed()
        rule.onNodeWithText("Transport").assertIsDisplayed()
    }
}
