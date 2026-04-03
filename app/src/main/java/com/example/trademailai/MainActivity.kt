package com.example.trademailai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.trademailai.ui.TradeMailApp
import com.example.trademailai.ui.theme.TradeMailAITheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TradeMailAITheme {
                TradeMailApp()
            }
        }
    }
}
