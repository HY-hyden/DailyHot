package com.hongyang.dailyhot

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.hongyang.dailyhot.ui.navigation.DailyHotNavHost
import com.hongyang.dailyhot.ui.theme.DailyHotTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DailyHotTheme {
                DailyHotNavHost()
            }
        }
    }
}