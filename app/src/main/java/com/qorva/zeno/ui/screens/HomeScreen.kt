package com.qorva.zeno.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.qorva.zeno.ui.components.GlassCard
import com.qorva.zeno.ui.components.ZenOrb
import com.qorva.zeno.ui.theme.NavyBackground
import com.qorva.zeno.ui.theme.TextPrimary
import com.qorva.zeno.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    onOpenChat: () -> Unit,
    onOpenVoice: () -> Unit,
    onOpenTasks: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenPermissions: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBackground)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Text(text = "QORVA ZENO", style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = "Your premium voice-first assistant", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Spacer(modifier = Modifier.height(20.dp))
        ZenOrb(sizeDp = 220.dp, animated = true)
        Spacer(modifier = Modifier.height(20.dp))

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column {
                Text(text = "Quick Actions", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(modifier = Modifier.height(12.dp))
                QuickActionRow(icon = Icons.Default.Chat, title = "AI Chat", subtitle = "Type and converse with ZENO", onClick = onOpenChat)
                Spacer(modifier = Modifier.height(10.dp))
                QuickActionRow(icon = Icons.Default.Mic, title = "Voice Assistant", subtitle = "Speak naturally with microphone controls", onClick = onOpenVoice)
                Spacer(modifier = Modifier.height(10.dp))
                QuickActionRow(icon = Icons.Default.TaskAlt, title = "Agent Tasks", subtitle = "Track assistant task progress", onClick = onOpenTasks)
                Spacer(modifier = Modifier.height(10.dp))
                QuickActionRow(icon = Icons.Default.Security, title = "Permissions Center", subtitle = "Review and manage access", onClick = onOpenPermissions)
                Spacer(modifier = Modifier.height(10.dp))
                QuickActionRow(icon = Icons.Default.Settings, title = "Settings", subtitle = "Configure ZENO preferences", onClick = onOpenSettings)
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun QuickActionRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(imageVector = icon, contentDescription = title, tint = com.qorva.zeno.ui.theme.ElectricBlue)
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }
    }
}
