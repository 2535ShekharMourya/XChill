package com.azad.xchill

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.azad.xchill.core.designsystem.theme.NanoPlayTheme
import com.azad.xchill.feature.auth.AuthScreen
import com.azad.xchill.feature.auth.AuthViewModel
import com.azad.xchill.feature.favorite.FavoriteScreen
import com.azad.xchill.feature.favorite.FavoriteViewModel
import com.azad.xchill.feature.feed.FeedScreen
import com.azad.xchill.feature.feed.FeedViewModel
import com.azad.xchill.feature.home.HomeScreen
import com.azad.xchill.feature.home.HomeViewModel
import com.azad.xchill.feature.profile.ProfileScreen
import com.azad.xchill.feature.profile.ProfileViewModel
import com.azad.xchill.feature.search.SearchScreen
import com.azad.xchill.feature.search.SearchViewModel
import com.azad.xchill.feature.settings.SettingsScreen
import com.azad.xchill.feature.settings.SettingsViewModel

sealed class Screen(val route: String, val title: String, val icon: ImageVector?) {
    data object Home : Screen("home", "Home", Icons.Default.Home)
    data object Search : Screen("search", "Search", Icons.Default.Search)
    data object Favorite : Screen("favorite", "Favorites", Icons.Default.Favorite)
    data object Profile : Screen("profile", "Profile", Icons.Default.Person)
    data object Settings : Screen("settings", "Settings", Icons.Default.Settings)
    data object Feed : Screen("feed/{seriesId}", "Feed", Icons.Default.PlayArrow) {
        fun createRoute(seriesId: String) = "feed/$seriesId"
    }
}

@Composable
fun App() {
    val authViewModel: AuthViewModel = hiltViewModel()
    val profileViewModel: ProfileViewModel = hiltViewModel()
    val user by profileViewModel.currentUser.collectAsState()

    val navController = rememberNavController()

    NanoPlayTheme {
        if (user == null) {
            AuthScreen(
                viewModel = authViewModel,
                onAuthSuccess = { /* Collected automatically by Hilt currentUser */ }
            )
        } else {
            MainLayout(navController = navController, profileViewModel = profileViewModel)
        }
    }
}

@Composable
fun MainLayout(
    navController: NavHostController,
    profileViewModel: ProfileViewModel
) {
    val items = listOf(
        Screen.Home,
        Screen.Feed,
        Screen.Profile
    )

    Scaffold(
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route
            
            // Only show bottom bar on main screens, hide in video feed player!
            val showBottomBar = when {
                currentRoute == Screen.Home.route -> true
                currentRoute == Screen.Profile.route -> true
                currentRoute?.startsWith("feed/") == true -> true
                else -> false
            }

            if (showBottomBar) {
                NavigationBar {
                    items.forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(screen.icon!!, contentDescription = screen.title) },
                            label = { Text(screen.title) },
                            selected = when (screen) {
                                Screen.Feed -> currentRoute?.startsWith("feed/") == true
                                else -> currentRoute == screen.route
                            },
                            onClick = {
                                val routeToNavigate = if (screen == Screen.Feed) {
                                    Screen.Feed.createRoute("series_001")
                                } else {
                                    screen.route
                                }
                                navController.navigate(routeToNavigate) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        },
        modifier = Modifier.fillMaxSize()
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(Screen.Home.route) {
                val homeViewModel: HomeViewModel = hiltViewModel()
                HomeScreen(
                    viewModel = homeViewModel,
                    onSeriesClick = { seriesId ->
                        navController.navigate(Screen.Feed.createRoute(seriesId))
                    },
                    onSearchClick = {
                        navController.navigate(Screen.Search.route)
                    },
                    onFavoritesClick = {
                        navController.navigate(Screen.Favorite.route)
                    },
                    onSettingsClick = {
                        navController.navigate(Screen.Settings.route)
                    }
                )
            }

            composable(Screen.Search.route) {
                val searchViewModel: SearchViewModel = hiltViewModel()
                SearchScreen(
                    viewModel = searchViewModel,
                    onSeriesClick = { seriesId ->
                        navController.navigate(Screen.Feed.createRoute(seriesId))
                    }
                )
            }

            composable(Screen.Favorite.route) {
                val favoriteViewModel: FavoriteViewModel = hiltViewModel()
                FavoriteScreen(
                    viewModel = favoriteViewModel,
                    onSeriesClick = { seriesId ->
                        navController.navigate(Screen.Feed.createRoute(seriesId))
                    }
                )
            }

            composable(Screen.Profile.route) {
                ProfileScreen(
                    viewModel = profileViewModel,
                    onLogoutSuccess = { /* Handled automatically by auth user state */ }
                )
            }

            composable(Screen.Settings.route) {
                val settingsViewModel: SettingsViewModel = hiltViewModel()
                SettingsScreen(viewModel = settingsViewModel)
            }

            composable(
                route = Screen.Feed.route,
                arguments = listOf(navArgument("seriesId") { type = NavType.StringType }),
                deepLinks = listOf(
                    navDeepLink { uriPattern = "nanoplay://series/{seriesId}" }
                )
            ) { backStackEntry ->
                val seriesId = backStackEntry.arguments?.getString("seriesId") ?: ""
                val feedViewModel: FeedViewModel = hiltViewModel()
                FeedScreen(
                    seriesId = seriesId,
                    viewModel = feedViewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}