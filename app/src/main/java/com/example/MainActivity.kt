package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.lumaglass.keyboard.theme.LumaGlassAppTheme
import com.lumaglass.keyboard.ui.LumaGlassAppRoot

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LumaGlassAppTheme {
                LumaGlassAppRoot()
            }
        }
    }
}
