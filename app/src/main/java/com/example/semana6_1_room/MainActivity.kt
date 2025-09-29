package com.example.semana6_1_room

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.semana6_1_room.model.view.Home
import com.example.semana6_1_room.model.view.nav.Navigate
import com.example.semana6_1_room.ui.theme.Semana6_1_roomTheme
import com.example.semana6_1_room.viewmodel.UserViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val viewModel by viewModels<UserViewModel>()

        setContent {
            Semana6_1_roomTheme {
                Navigate(viewModel, this)
            }
        }
    }
}