package com.example.subleqvm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import com.example.subleqvm.ui.theme.SubleqVMTheme
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield
import kotlin.coroutines.resume

class SubleqState(private val scope: CoroutineScope) {
    // --- UI State (triggers recomposition) ---
    var code by mutableStateOf("")
    val outputLines = mutableStateListOf("Terminal ready.")
    var isRunning by mutableStateOf(false)
        private set

    // --- Internal Logic State (does NOT trigger recomposition) ---
    private var inputBuffer by mutableStateOf("")
    private var inputCursor = 0
    private var vmJob: Job? = null
    // This continuation is no longer needed for the onInput lambda
    // private var inputContinuation: CancellableContinuation<Int>? = null

    private val subleq = Subleq(
        // Callback for VM output
        onOutput = { value ->
            scope.launch(Dispatchers.Main) { // Ensure UI update is on the Main thread
                val lastLine = outputLines.lastOrNull()
                if (lastLine == "Terminal ready." || lastLine?.endsWith('\n') == true) {
                    outputLines.add(value.toChar().toString())
                } else {
                    // Check for potential uncontrolled growth
                    if (outputLines.lastIndex >= 0 && outputLines[outputLines.lastIndex].length > 4096) {
                        outputLines.add(value.toChar().toString()) // Start a new line to prevent OOM
                    } else {
                        outputLines[outputLines.lastIndex] = lastLine + value.toChar()
                    }
                }
            }
            0 // Return success
        },
        onInput = {
            if (inputCursor < inputBuffer.length) {
                inputBuffer[inputCursor++].code
            } else {
                -1 // Signal that the buffer is empty
            }
        }
    )

    // This function is no longer needed as a suspend function, but we keep the logic
    private fun getNextInputChar(): Int {
        if (inputCursor < inputBuffer.length) {
            return inputBuffer[inputCursor++].code
        }
        return -1
    }

    fun runProgram() {
        if (isRunning) return
        // Pre-fill the input buffer from the text field
        inputBuffer += code + "\n" // Append content from the code field to the buffer
        inputCursor = 0
        code = "" // Clear the input field

        vmJob = scope.launch(Dispatchers.Default) { // Run VM on a background thread
            isRunning = true
            while (isActive) { // Loop until cancelled
                val error = subleq.step()

                if (error == Subleq.Error.IO) {
                    // The VM needs input. Since our onInput now returns -1 when empty,
                    // the VM will re-try the same instruction. We can simply yield
                    // to allow other processes (like UI updates) to run.
                    // The loop will continue, and the next call to step() will try again.
                    yield()
                } else if (error != Subleq.Error.Ok) {
                    break // Halt or other error
                }
            }
            // After loop finishes, update state on Main thread
            withContext(Dispatchers.Main) {
                isRunning = false
            }
        }
    }

    fun stepProgram() {
        if (isRunning) return
        scope.launch(Dispatchers.Default) {
            // If the buffer is empty, get input from the text field for stepping
            if (inputBuffer.isEmpty() || inputCursor >= inputBuffer.length) {
                inputBuffer += code + "\n"
                inputCursor = 0
                withContext(Dispatchers.Main) { code = "" }
            }
            subleq.step()
        }
    }

    fun stopProgram() {
        vmJob?.cancel() // Cancel the running coroutine
        vmJob = null
        isRunning = false
    }

    fun reset() {
        stopProgram()
        subleq.reset()
        outputLines.clear()
        outputLines.add("Terminal ready.")
        code = ""
        inputBuffer = ""
        inputCursor = 0
    }
}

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
            AppDestinations.VM -> VMScreen()
            AppDestinations.SETTINGS -> SettingsScreen()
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

@Composable
fun VMScreen(modifier: Modifier = Modifier) {
    // Get a coroutine scope tied to the composable's lifecycle
    val scope = rememberCoroutineScope()
    // Create and remember the state holder, passing the scope
    val state = remember { SubleqState(scope) }

    val listState = rememberLazyListState()

    // Coroutine to scroll to the bottom when a new line is added
    LaunchedEffect(state.outputLines.size, state.outputLines.lastOrNull()) {
        if (state.outputLines.isNotEmpty()) {
            listState.animateScrollToItem(state.outputLines.size - 1)
        }
    }

    Surface(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Subleq Virtual Machine",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            // Code input field
            OutlinedTextField(
                value = state.code,
                onValueChange = { state.code = it },
                label = { Text(stringResource(R.string.enter_input_to_subleq_vm)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.5f) // Takes up 50% of the vertical space
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Terminal Output Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.5f) // Takes up the other 50%
                    .background(Color.Black)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                LazyColumn(state = listState) {
                    items(state.outputLines) { line ->
                        Text(
                            text = line,
                            color = Color.Green,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            // Control buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(onClick = { state.runProgram() }, enabled = !state.isRunning ) {
                    Text(stringResource(R.string.run))
                }
                Button(onClick = { state.stepProgram() }, enabled = !state.isRunning ) {
                    Text(stringResource(R.string.step))
                }
                Button(onClick = {
                    state.reset()
                }) {
                    Text(stringResource(R.string.reset))
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(modifier: Modifier = Modifier) {
    var isDarkMode by remember { mutableStateOf(false) }
    var executionSpeed by remember { mutableFloatStateOf(50f) }

    Surface(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = 24.dp)
            )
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
                    checked = isDarkMode,
                    onCheckedChange = { isDarkMode = it }
                )
            }
            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                Text(
                    text = "Execution Speed",
                    style = MaterialTheme.typography.bodyLarge
                )
                Slider(
                    value = executionSpeed,
                    onValueChange = { executionSpeed = it },
                    valueRange = 0f..100f
                )
            }
        }
    }
}

@Composable
fun AboutScreen(modifier: Modifier = Modifier) {
    Surface(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier.padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "SubleqVM",
                    style = MaterialTheme.typography.headlineLarge
                )
                Text(
                    text = "Version 1.0.0",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                )
                Text(
                    text = stringResource(R.string.about),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}