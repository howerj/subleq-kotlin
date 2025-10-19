package com.subleq.vm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import com.subleq.vm.ui.theme.SubleqVMTheme


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SubleqVMTheme {
                SubleqVMApp()
            }
        }
    }
}

@PreviewScreenSizes
@Composable
fun SubleqVMApp() {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.VM) }
    val scope = rememberCoroutineScope()
    val subleqState = remember { SubleqState(scope) }
    val settingsState = remember { SettingsState() }

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            AppDestinations.entries.forEach {
                item(
                    icon = {
                        Icon(
                            it.icon,
                            contentDescription = it.label
                        )
                    },
                    label = { Text(it.label) },
                    selected = it == currentDestination,
                    onClick = { currentDestination = it }
                )
            }
        }
    ) {
        when (currentDestination) {
            AppDestinations.VM -> VMScreen(state = subleqState, settingsState = settingsState)
            AppDestinations.SETTINGS -> SettingsScreen(settingsState = settingsState)
            AppDestinations.ABOUT -> AboutScreen()
        }
    }
}

enum class AppDestinations(
    val label: String,
    val icon: ImageVector,
) {
    VM("VM", Icons.Default.Build),
    SETTINGS("Settings", Icons.Default.Settings),
    ABOUT("About", Icons.Default.Info),
}

