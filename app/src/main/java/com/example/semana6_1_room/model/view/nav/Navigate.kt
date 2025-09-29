package com.example.semana6_1_room.model.view.nav

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.semana6_1_room.model.view.Home
import com.example.semana6_1_room.model.view.ListUser
import com.example.semana6_1_room.viewmodel.UserViewModel

@Composable
fun Navigate(viewModel: UserViewModel, context : Context) {
    val saveScreen = rememberNavController()
    NavHost(navController = saveScreen, startDestination = "V1"){
        composable("V1") { Home(viewModel, context, saveScreen) }
        composable("V2") { ListUser(viewModel, context, saveScreen) }
    }
}