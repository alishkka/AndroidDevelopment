package com.example.capitallog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.capitallog.navigation.FinTrackerApp
import com.example.capitallog.ui.theme.CapitalLogTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CapitalLogTheme {
                FinTrackerApp()
            }
        }
    }
}
