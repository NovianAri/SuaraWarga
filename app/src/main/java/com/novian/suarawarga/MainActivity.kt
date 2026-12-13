package com.novian.suarawarga

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.novian.suarawarga.navigasi.NavGraph
import com.novian.suarawarga.ui.theme.SuaraWargaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SuaraWargaTheme {
                NavGraph()
            }
        }
    }
}