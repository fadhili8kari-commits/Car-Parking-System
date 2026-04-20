package com.example.carparkingsystem.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.carparkingsystem.ui.theme.screens.car.AddCarScreen
import com.example.carparkingsystem.ui.theme.screens.car.CarListScreen
import com.example.carparkingsystem.ui.theme.screens.dashboard.Dashboard
import com.example.carparkingsystem.ui.theme.screens.login.LoginScreen
import com.example.carparkingsystem.ui.theme.screens.register.RegisterScreen


@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController(),
    startDestination: String = ROUTE_LOGIN
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(ROUTE_REGISTER) { RegisterScreen(navController = navController) }
        composable(ROUTE_LOGIN) { LoginScreen(navController = navController) }
        composable(ROUTE_DASHBOARD) { Dashboard(navController = navController) }
        composable(ROUTE_ADDCAR) { AddCarScreen(navController = navController) }
        composable(ROUTE_VIEWCAR) { CarListScreen(navController = navController) }
    }
}
