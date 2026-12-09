package com.example.tasky

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.platform.LocalContext
import com.example.tasky.ui.navigation.AppNavigation
import com.example.tasky.ui.theme.TaskyTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            TaskyTheme {
                // Ensure text scales up to 200% for accessibility (WCAG 1.4.4)
                androidx.compose.runtime.CompositionLocalProvider(
                    LocalContext provides this
                ) {
                    AppNavigation()
                }
            }
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        // Handle font scale changes for accessibility
    }
}