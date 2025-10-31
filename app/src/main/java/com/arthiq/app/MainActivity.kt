package com.arthiq.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.navigation.compose.rememberNavController
import com.arthiq.app.data.local.TokenManager
import com.arthiq.app.navigation.NavGraph
import com.arthiq.app.ui.theme.ArthIQTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var tokenManager: TokenManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            ArthIQTheme {
                val navController = rememberNavController()
                var startDestination by remember { mutableStateOf<String?>(null) }

                // Check if user is logged in
                LaunchedEffect(Unit) {
                    val token = tokenManager.getToken().first()
                    startDestination = if (token != null) {
                        "home"
                    } else {
                        "login"
                    }
                }

                // Show navigation only when start destination is determined
                startDestination?.let { destination ->
                    NavGraph(
                        navController = navController,
                        startDestination = destination
                    )
                }
            }
        }
    }
}
