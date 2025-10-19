package com.example.subleqvm

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield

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

    private val subleq = Subleq(
        // Callback for VM output
        onOutput = { value ->
            scope.launch(Dispatchers.Main) { // Ensure UI update is on the Main thread
                val lastLine = outputLines.lastOrNull()
                if (lastLine == "Terminal ready." || lastLine?.endsWith('\n') == true) {
                    outputLines.add(value.toInt().toChar().toString())
                } else {
                    // Check for potential uncontrolled growth
                    if (outputLines.lastIndex >= 0 && outputLines[outputLines.lastIndex].length > 4096) {
                        outputLines.add(value.toInt().toChar().toString()) // Start a new line to prevent OOM
                    } else {
                        outputLines[outputLines.lastIndex] = lastLine + value.toInt().toChar()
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