package com.example.fifa26schedular

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.fifa26schedular.ui.navigation.AppNavigation
import com.example.fifa26schedular.ui.theme.Fifa26SchedularTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Fifa26SchedularTheme {
                AppNavigation()
            }
        }
    }
}
