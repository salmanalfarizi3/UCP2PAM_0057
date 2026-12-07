package com.example.pamucp2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.pamucp2.ui.route.TernakNavHost
import com.example.pamucp2.ui.theme.PamUCP2Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PamUCP2Theme {
                TernakNavHost()
            }
        }
    }
}