package com.cornerpocket.pos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.cornerpocket.pos.ui.PosApp
import com.cornerpocket.pos.ui.theme.BilliardPosTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BilliardPosTheme {
                PosApp()
            }
        }
    }
}
