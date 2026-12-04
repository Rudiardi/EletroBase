package com.eletrobase

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.eletrobase.data.HistoryStore
import com.eletrobase.ui.App
import com.eletrobase.ui.theme.EletroBaseTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = HistoryStore(applicationContext)
        setContent {
            EletroBaseTheme {
                App(store)
            }
        }
    }
}
