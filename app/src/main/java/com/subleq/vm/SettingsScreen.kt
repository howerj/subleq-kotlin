package com.subleq.vm
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SettingsScreen(modifier: Modifier = Modifier, settingsState: SettingsState) {
    // Options for the user to select
    val terminalFonts = mapOf(
        "Monospace" to FontFamily.Monospace,
        "Serif" to FontFamily.Serif,
        "Cursive" to FontFamily.Cursive
    )
    val terminalColors = listOf(Color.Green, colorResource(R.color.orange), Color.Cyan, Color.White)
    var fontMenuExpanded by remember { mutableStateOf(false) }

    Surface(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            // --- Dark Mode Setting ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Enable Dark Mode",
                    style = MaterialTheme.typography.bodyLarge
                )
                Switch(
                    checked = settingsState.isDarkMode,
                    onCheckedChange = { settingsState.isDarkMode = it }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "Terminal Style", style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(8.dp))


            // --- Font Family Setting ---
            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                Text("Font Family", style = MaterialTheme.typography.bodyLarge)
                Box {
                    OutlinedButton(onClick = { fontMenuExpanded = true }) {
                        Text(terminalFonts.entries.find { it.value == settingsState.terminalStyle.fontFamily }?.key ?: "Monospace")
                    }
                    DropdownMenu(
                        expanded = fontMenuExpanded,
                        onDismissRequest = { fontMenuExpanded = false }
                    ) {
                        terminalFonts.forEach { (name, font) ->
                            DropdownMenuItem(
                                text = { Text(name) },
                                onClick = {
                                    settingsState.terminalStyle = settingsState.terminalStyle.copy(fontFamily = font)
                                    fontMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }


            // --- Font Color Setting ---
            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                Text("Font Color", style = MaterialTheme.typography.bodyLarge)
                Row(
                    Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    terminalColors.forEach { color ->
                        val isSelected = settingsState.terminalStyle.color == color
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (isSelected) 2.dp else 0.dp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    shape = CircleShape
                                )
                                .clickable {
                                    settingsState.terminalStyle = settingsState.terminalStyle.copy(color = color)
                                }
                        )
                    }
                }
            }


            // --- Font Size Setting ---
            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                Text(
                    text = "Font Size: ${settingsState.terminalStyle.fontSize} sp",
                    style = MaterialTheme.typography.bodyLarge
                )
                Slider(
                    value = settingsState.terminalStyle.fontSize.toFloat(),
                    onValueChange = {
                        settingsState.terminalStyle = settingsState.terminalStyle.copy(fontSize = it.toInt())
                    },
                    valueRange = 10f..20f,
                    steps = 9 // (20-10) / 1 = 10 steps, which is 9 steps in between
                )
            }
        }
    }
}