package com.example.consistenthashing

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.consistenthashing.ui.navigation.AppNavigation
import com.example.consistenthashing.ui.theme.ConsistentHashingTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ConsistentHashingTheme {
                AppNavigation()
            }
        }
    }
}
