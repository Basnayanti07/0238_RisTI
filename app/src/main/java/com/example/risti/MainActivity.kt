package com.example.risti

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.risti.ui.theme.RisTITheme
import com.example.risti.view.uicontroller.RisTIApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RisTITheme {
                RisTIApp()
            }
        }
    }
}