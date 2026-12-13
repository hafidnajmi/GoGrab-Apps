package com.example.go_grabapps

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.go_grabapps.navigation.GoGrabNavGraph
import com.example.go_grabapps.ui.theme.CreamBackground
import com.example.go_grabapps.ui.theme.GoGrabTheme
import com.example.go_grabapps.viewmodel.AuthViewModel
import com.example.go_grabapps.viewmodel.CartViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GoGrabTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = CreamBackground
                ) {
                    val navController = rememberNavController()
                    val authViewModel: AuthViewModel = viewModel()
                    val cartViewModel: CartViewModel = viewModel()
                    GoGrabNavGraph(
                        navController = navController,
                        authViewModel = authViewModel,
                        viewModel = cartViewModel
                    )
                }
            }
        }
    }
}
