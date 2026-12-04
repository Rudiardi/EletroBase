package com.eletrobase

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.eletrobase.core.ENGINE_VERSION

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Fundacao()
        }
    }
}

@Composable
private fun Fundacao() {
    Text(
        text = "EletroBase — Fundação (Etapa 1)\nMotor de cálculo v$ENGINE_VERSION",
        modifier = Modifier.padding(16.dp)
    )
}
