package com.subleq.vm

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

// TODO: Save this using DAO/Room/SQLite
data class TerminalStyle(
    val color: Color = Color.Green,
    val fontSize: Int = 12,
    val fontFamily: FontFamily = FontFamily.Monospace
)

class SettingsState {
    var isDarkMode by mutableStateOf(true)
    var terminalStyle by mutableStateOf(TerminalStyle())
}