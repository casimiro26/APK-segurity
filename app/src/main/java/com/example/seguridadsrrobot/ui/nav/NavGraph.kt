package com.example.seguridadsrrobot.ui.nav

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Photo
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable

enum class Dest(val route: String, val label: String, val icon: ImageVector) {
    Home("home", "Inicio", Icons.Filled.Home),
    Logs("logs", "Registros", Icons.Filled.History),
    Photos("photos", "Fotos", Icons.Filled.Photo),
    Profile("profile", "Perfil", Icons.Filled.Person);
}

@Composable
fun AppNavHost(navController: NavHostController, startDestination: Dest = Dest.Home,
               home: @Composable () -> Unit,
               logs: @Composable () -> Unit,
               photos: @Composable () -> Unit,
               profile: @Composable () -> Unit) {
    NavHost(navController = navController, startDestination = startDestination.route) {
        composable(Dest.Home.route) { home() }
        composable(Dest.Logs.route) { logs() }
        composable(Dest.Photos.route) { photos() }
        composable(Dest.Profile.route) { profile() }
    }
}


