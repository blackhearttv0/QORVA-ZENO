package com.qorva.zeno.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.qorva.zeno.ui.components.GlassCard
import com.qorva.zeno.ui.components.ZenOrb
import com.qorva.zeno.ui.theme.NavyBackground
import com.qorva.zeno.ui.theme.TextPrimary
import com.qorva.zeno.ui.theme.TextSecondary
import com.qorva.zeno.voice.VoiceState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceScreen(
    onBack: () -> Unit,
    viewModel: VoiceViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.onPermissionResult(granted)
    }

    DisposableEffect(Unit) {
        viewModel.refreshPermission(context)
        onDispose { }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Voice Assistant", color = TextPrimary) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = NavyBackground)
            )
        },
        containerColor = NavyBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            ZenOrb(sizeDp = 200.dp, animated = uiState.state == VoiceState.Listening || uiState.state == VoiceState.Speaking)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = when (uiState.state) {
                    VoiceState.Idle -> "Ready"
                    VoiceState.Listening -> "Listening..."
                    VoiceState.Processing -> "Processing..."
                    VoiceState.Speaking -> "Speaking..."
                    VoiceState.Error -> "Attention needed"
                },
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(16.dp))

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text(text = "Recognized speech", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = uiState.lastRecognizedText.ifBlank { "No speech captured yet." },
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (!uiState.hasRecordAudioPermission) {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        Text(text = "Microphone permission is required for voice input.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(onClick = { permissionLauncher.launch(Manifest.permission.RECORD_AUDIO) }) {
                            Text("Grant Microphone Permission")
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            if (uiState.errorMessage != null) {
                Text(text = uiState.errorMessage ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(8.dp))
            }

            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    if (uiState.state == VoiceState.Listening) viewModel.stopListening() else viewModel.startListening()
                },
                enabled = uiState.hasRecordAudioPermission
            ) {
                Icon(
                    imageVector = if (uiState.state == VoiceState.Listening) Icons.Default.Stop else Icons.Default.Mic,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.height(0.dp))
                Text(if (uiState.state == VoiceState.Listening) "Stop Listening" else "Start Listening")
            }
            Spacer(modifier = Modifier.height(10.dp))
            FilledTonalButton(
                onClick = {
                    val text = uiState.lastRecognizedText.ifBlank { "Hello, I am ZENO. Voice output is ready." }
                    viewModel.speak(text)
                },
                enabled = uiState.state != VoiceState.Speaking
            ) {
                Text("Speak Last Result")
            }
        }
    }
}
