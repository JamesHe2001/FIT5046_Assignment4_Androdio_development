package com.example.a4app_development.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import com.example.a4app_development.ui.theme.datacollection.*
import com.example.a4app_development.ui.theme.homepage.HomeScreen
import com.example.a4app_development.ui.theme.login_register.LoginScreen
import com.example.a4app_development.ui.theme.login_register.RegisterScreen
import com.example.a4app_development.ui.theme.map.MapScreen
import com.example.a4app_development.ui.theme.profile.*
import com.google.firebase.auth.FirebaseAuth


@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    val firebaseAuth = FirebaseAuth.getInstance()
    val user = firebaseAuth.currentUser

    var isSessionValid by remember { mutableStateOf<Boolean?>(null) }

    LaunchedEffect(Unit) {
        user?.getIdToken(true)
            ?.addOnSuccessListener {
                isSessionValid = true
            }
            ?.addOnFailureListener {
                firebaseAuth.signOut()
                isSessionValid = false
            } ?: run {
            isSessionValid = false
        }
    }

    if (isSessionValid == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val startDestination = if (isSessionValid == true) MainTab.Home.route else Dest.Login.route

    Scaffold(
        bottomBar = { BottomBar(navController) }
    ) { inner ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(inner)
        ) {
            composable(Dest.Login.route) {
                LoginScreen(
                    onNavigateToRegister = { navController.navigate(Dest.Register.route) },
                    onLoginSuccess = {
                        navController.navigate(MainTab.Home.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    onLoginSuccessFirstTime = {
                        navController.navigate(Dest.Welcome.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
            composable(Dest.Register.route) {
                RegisterScreen(
                    onNavigateBack = { navController.navigate(Dest.Login.route) },
                    onRegisterSuccess = {
                        navController.navigate(Dest.Welcome.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
            composable(Dest.Welcome.route) {
                WelcomeScreen(
                    onStartClick = { navController.navigate(Dest.UserInfo.route) },
                    onSkipClick  = { navController.navigate(MainTab.Home.route) }
                )
            }

            // User Info
            composable(Dest.UserInfo.route) {
                UserInfoScreen(
                    onNextClick = { navController.navigate(Dest.BodyInfo.route) },
                    onBackClick = { navController.popBackStack() }
                )
            }

            // Body Info
            composable(Dest.BodyInfo.route) {
                BodyInfoScreen(
                    onNextClick = { navController.navigate(Dest.Goal.route) },
                    onBackClick = { navController.popBackStack() }
                )
            }

            // Goal Setting
            composable(Dest.Goal.route) {
                GoalSettingScreen(
                    onNextClick = {
                        navController.navigate(MainTab.Home.route) {
                            popUpTo(Dest.Welcome.route) { inclusive = true }
                        }
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }

            // Bottom Tabs
            composable(MainTab.Home.route)    { HomeScreen(inner,
                onLogout = {
                    navController.navigate(Dest.Login.route) {
                        popUpTo(0) { inclusive = true}
                    }
                }) }
            composable(MainTab.Map.route)     { MapScreen(inner) }
            composable(MainTab.Profile.route) {
                ProfileScreen(
                    padding = inner,
                    onNavigate = { navController.navigate(it) },
                    onNavigateToLogin = {
                        navController.navigate(Dest.Login.route) {
                        popUpTo(Dest.Welcome.route) { inclusive = true }
                        }
                    }
                )
            }

            // Edit Screens
            composable(EditDest.Account.route) {
                EditAccountScreen(
                    onBack = { navController.popBackStack() }
                )
            }

            composable(EditDest.Body.route) {
                EditBodyScreen(
                    onBack = { navController.popBackStack() }
                )
            }

            composable(EditDest.Fitness.route) {
                EditFitnessScreen(
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}



private sealed class Dest(val route: String) {
    object Login    : Dest("login")
    object Register : Dest("register")
    object Welcome  : Dest("welcome")
    object UserInfo : Dest("userinfo")
    object BodyInfo : Dest("bodyinfo")
    object Goal     : Dest("goalsetting")
}


private sealed class MainTab(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    object Home    : MainTab("home",    "Home", Icons.Default.Home)
    object Map     : MainTab("map",     "Map",  Icons.Default.LocationOn)
    object Profile : MainTab("profile", "Me",   Icons.Default.Person)

    companion object {
        val items  by lazy { listOf(Home, Map, Profile) }
        val routes by lazy { items.map { it.route } }
    }
}


private sealed class EditDest(val route: String) {
    object Account : EditDest("edit_account")
    object Body    : EditDest("edit_body")
    object Fitness : EditDest("edit_fitness")
}

/* ─────────────────────────── BottomBar ─────────────────────────── */

@Composable
private fun BottomBar(nav: NavHostController) {
    val backEntry by nav.currentBackStackEntryAsState()
    val show = backEntry?.destination?.hierarchy
        ?.any { it.route in MainTab.routes } == true
    if (!show) return

    val current = backEntry?.destination?.route
    NavigationBar(containerColor = Color.White) {
        MainTab.items.forEach { tab ->
            NavigationBarItem(
                selected = current == tab.route,
                onClick  = {
                    nav.navigate(tab.route) {
                        popUpTo(nav.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState    = true
                    }
                },
                icon  = { Icon(tab.icon, null) },
                label = { Text(tab.label) },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor      = Color(0xFFFF6D00),
                    selectedIconColor   = Color.Black,
                    selectedTextColor   = Color.Black,
                    unselectedIconColor = Color.Gray,
                    unselectedTextColor = Color.Gray
                )
            )
        }
    }
}
