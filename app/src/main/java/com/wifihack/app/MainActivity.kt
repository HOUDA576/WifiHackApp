package com.wifihack.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            App()
        }
    }
}

@Composable
fun App() {
    var output by remember { mutableStateOf("Ready") }
    val scope = rememberCoroutineScope()
    val executor = remember { CommandExecutor() }

    MaterialTheme {
        Scaffold {
            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("WiFi Hacking Suite", style = MaterialTheme.typography.headlineMedium)
                Button(
                    onClick = {
                        scope.launch {
                            output = "Running..."
                            output = executor.execute("nexutil -m2")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Enable Monitor Mode")
                }
                Button(
                    onClick = {
                        scope.launch {
                            output = executor.execute("airmon-ng start wlan0")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Start Airmon")
                }
                Text(output)
            }
        }
    }
}

class CommandExecutor(private val useChroot: Boolean = true) {
    suspend fun execute(command: String): String = withContext(Dispatchers.IO) {
        val fullCommand = if (useChroot) {
            "chroot /data/local/nhsystem/kali-arm64 /bin/bash -c '$command'"
        } else {
            command
        }
        try {
            val process = Runtime.getRuntime().exec(arrayOf("su", "-c", fullCommand))
            val output = process.inputStream.bufferedReader().readText()
            val error = process.errorStream.bufferedReader().readText()
            process.waitFor()
            if (error.isNotBlank()) "ERROR: $error\n$output" else output
        } catch (e: Exception) {
            "Exception: ${e.message}"
        }
    }
}
