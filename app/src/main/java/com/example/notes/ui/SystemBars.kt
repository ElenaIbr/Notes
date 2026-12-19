package com.example.notes.ui

import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge

// The list and editor stay light even when the device uses dark mode.
internal fun ComponentActivity.enableLightEdgeToEdge() {
    val lightSurface = SystemBarStyle.light(Color.TRANSPARENT, 0x66000000)
    enableEdgeToEdge(statusBarStyle = lightSurface, navigationBarStyle = lightSurface)
}
