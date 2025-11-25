package com.example.animaciones.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.animaciones.ui.screens.Principal
import com.example.animaciones.ui.screens.Galeria

@Composable
fun NavigationWrapper(){
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Principal){

        composable<Principal> {
            Principal()
        }

        composable<Galeria> {
            Galeria()
        }
    }
}