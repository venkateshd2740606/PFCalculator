package com.pfcalculator.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.pfcalculator.R
import com.pfcalculator.ads.AdManager
import com.pfcalculator.domain.model.UserPreferences
import com.pfcalculator.presentation.ui.screens.*

sealed class PfRoute(val route: String) {
    data object Maturity : PfRoute("maturity")
    data object Withdrawal : PfRoute("withdrawal")
    data object Pension : PfRoute("pension")
    data object Settings : PfRoute("settings")
}

@Composable
fun PfNavHost(
    navController: NavHostController,
    adManager: AdManager,
    preferences: UserPreferences
) {
    val items = listOf(
        Triple(PfRoute.Maturity, Icons.Default.Calculate, R.string.nav_maturity),
        Triple(PfRoute.Withdrawal, Icons.Default.TrendingUp, R.string.nav_withdrawal),
        Triple(PfRoute.Pension, Icons.Default.Info, R.string.nav_pension),
        Triple(PfRoute.Settings, Icons.Default.Settings, R.string.settings)
    )
    val navBackStack by navController.currentBackStackEntryAsState()
    val current = navBackStack?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                items.forEach { (route, icon, labelRes) ->
                    NavigationBarItem(
                        selected = current == route.route,
                        onClick = {
                            navController.navigate(route.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(icon, stringResource(labelRes)) },
                        label = { Text(stringResource(labelRes)) }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController,
            startDestination = PfRoute.Maturity.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(PfRoute.Maturity.route) {
                MaturityCalculatorScreen(adManager, preferences.adsEnabled)
            }
            composable(PfRoute.Withdrawal.route) {
                WithdrawalCalculatorScreen(adManager, preferences.adsEnabled)
            }
            composable(PfRoute.Pension.route) {
                PensionInfoScreen(adManager, preferences.adsEnabled)
            }
            composable(PfRoute.Settings.route) {
                PfSettingsScreen(adManager, preferences.adsEnabled)
            }
        }
    }
}
