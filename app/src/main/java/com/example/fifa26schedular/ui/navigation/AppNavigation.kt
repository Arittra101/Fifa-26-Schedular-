package com.example.fifa26schedular.ui.navigation

import android.net.Uri
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.fifa26schedular.feature.dashboard.DashboardScreen
import com.example.fifa26schedular.feature.matches.AllMatchesScreen
import com.example.fifa26schedular.feature.standings.StandingsScreen
import com.example.fifa26schedular.feature.teamprofile.TeamProfileScreen

sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    data object Fixtures  : Screen("fixtures",  "Fixtures",  Icons.Default.Home)
    data object Past      : Screen("past",       "All Past",  Icons.AutoMirrored.Filled.List)
    data object Standings : Screen("standings",  "Standings", Icons.Default.DateRange)
}

private val bottomNavItems = listOf(Screen.Fixtures, Screen.Past, Screen.Standings)

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    Scaffold(
        bottomBar = { BottomNav(navController) }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Fixtures.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Screen.Fixtures.route) {
                DashboardScreen(
                    onNavigateToTeam = { teamId, teamName ->
                        navController.navigate(
                            "team_profile/$teamId?teamName=${Uri.encode(teamName)}"
                        )
                    }
                )
            }
            composable(Screen.Past.route)      { AllMatchesScreen() }
            composable(Screen.Standings.route) { StandingsScreen() }

            composable(
                route = "team_profile/{teamId}?teamName={teamName}",
                arguments = listOf(
                    navArgument("teamId")   { type = NavType.IntType },
                    navArgument("teamName") { type = NavType.StringType; defaultValue = "" }
                )
            ) { back ->
                val teamId   = back.arguments?.getInt("teamId") ?: 0
                val teamName = back.arguments?.getString("teamName") ?: ""
                TeamProfileScreen(
                    teamId           = teamId,
                    teamNameFallback = teamName,
                    onBack           = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
private fun BottomNav(navController: NavController) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    NavigationBar {
        bottomNavItems.forEach { screen ->
            NavigationBarItem(
                icon     = { Icon(screen.icon, contentDescription = screen.label) },
                label    = { Text(screen.label) },
                selected = currentRoute == screen.route,
                onClick  = {
                    navController.navigate(screen.route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState    = true
                    }
                }
            )
        }
    }
}
