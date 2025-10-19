package com.example.subleqvm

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
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp


@Composable
fun VMScreen(modifier: Modifier = Modifier, state: SubleqState) {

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
