package com.tom.intentio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.tom.intentio.ui.IntentioApp
import com.tom.intentio.ui.theme.IntentioTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = (application as IntentioApplication).trackingRepository
        setContent {
            IntentioTheme {
                IntentioApp(repository)
            }
        }
    }
}