package com.subleq.vm

import android.content.Intent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat.startActivity
import android.net.Uri
import androidx.compose.ui.platform.LocalContext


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
                    style = MaterialTheme.typography.headlineLarge,
                )
                Text(
                    text = "Version 1.0.0",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
                )
                Text( // TODO: Make HTTP links clickable
                    text = stringResource(R.string.about),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                )
            }
            /*val context = LocalContext.current
            Button( onClick = {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.amazon.com/SUBLEQ-EFORTH-Forth-Metacompilation-Machine/dp/B0B5KV548D"))
                context.startActivity(intent)
                } ) {
                Text("Take me to the book!")
            }*/
        }
    }
}

