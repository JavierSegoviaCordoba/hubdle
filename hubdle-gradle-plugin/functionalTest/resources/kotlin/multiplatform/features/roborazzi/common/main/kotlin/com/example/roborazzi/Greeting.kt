package com.example.roborazzi

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun Greeting(name: String) {
    BasicText(
        text = "Hello, $name!",
        modifier = Modifier.background(Color.Yellow).padding(16.dp),
    )
}
