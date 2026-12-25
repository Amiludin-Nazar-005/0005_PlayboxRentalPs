
package com.example.playboxrental

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.playboxrental.ui.screens.LoginScreen
import com.example.playboxrental.ui.screens.RegisterScreen
import com.example.playboxrental.ui.theme.PlayboxRentalTheme
import com.example.playboxrental.navigation.AppNavigation
import com.example.playboxrental.ui.screens.HomeScreen

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            PlayboxRentalTheme {
                AppNavigation()
            }
        }
    }
}
