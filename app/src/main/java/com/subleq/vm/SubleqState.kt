package com.subleq.vm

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
    var isWaitingForInput by mutableStateOf(false)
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
                isWaitingForInput = false
                inputBuffer[inputCursor++].code
            } else {
                isWaitingForInput = true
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

        // If the VM has already processed all previous input, we can safely replace the buffer.
        // Otherwise, we append to preserve any unread characters.
        if (inputCursor >= inputBuffer.length) {
            inputBuffer = code + "\n" // Replace the old buffer
            inputCursor = 0            // Reset the cursor to the beginning
        } else {
            inputBuffer += code + "\n" // Append if there's still unread data
        }

        code = "" // Clear the input field

        isWaitingForInput = false

        vmJob = scope.launch(Dispatchers.Default) {
            isRunning = true
            while (isActive) {
                val error = subleq.step()
                if (isWaitingForInput) break
                if (error != Subleq.Error.Ok) break
            }
            withContext(Dispatchers.Main) {
                isRunning = false
            }
        }
    }

    fun stepProgram() {
        if (isRunning) return
        scope.launch(Dispatchers.Default) {
            // Apply the same logic for stepping
            if (inputCursor >= inputBuffer.length) {
                inputBuffer = code + "\n"
                inputCursor = 0
                // We need to clear the code on the UI thread after it's used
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