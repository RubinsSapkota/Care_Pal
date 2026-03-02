package com.example.carepal.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.carepal.data.preferences.AccessibilityPreferences
import com.example.carepal.data.preferences.FontScale
import com.example.carepal.ui.theme.minimumTouchTarget
import com.example.carepal.ui.util.VoiceCommand
import com.example.carepal.ui.util.VoiceCommandHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    accessibilityPrefs: AccessibilityPreferences,
    onBack: () -> Unit,
    onEditProfile: () -> Unit,
    onVoiceCommand: (VoiceCommand) -> Unit,
    modifier: Modifier = Modifier
) {
    val ttsEnabled by accessibilityPrefs.ttsEnabled.collectAsState()
    val highContrast by accessibilityPrefs.highContrast.collectAsState()
    val fontScale by accessibilityPrefs.fontScale.collectAsState()
    val voiceCommandsEnabled by accessibilityPrefs.voiceCommandsEnabled.collectAsState()

    var listening by remember { mutableStateOf(false) }
    var voiceError by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    val voiceHelper = remember {
        VoiceCommandHelper(
            context = context,
            onCommand = { cmd ->
                listening = false
                if (cmd !is VoiceCommand.Unknown) onVoiceCommand(cmd)
            },
            onError = { msg ->
                listening = false
                voiceError = msg
            }
        )
    }
    DisposableEffect(Unit) { onDispose { voiceHelper.destroy() } }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Accessibility", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.minimumTouchTarget()) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Text(
                "These options help make CarePal easier to use for people with physical or cognitive needs.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(24.dp))

            // Text-to-Speech
            SettingsSwitchRow(
                icon = Icons.Default.VolumeUp,
                title = "Read aloud (Text-to-Speech)",
                subtitle = "App can read medication reminders, appointments, emergency info, and news.",
                checked = ttsEnabled,
                onCheckedChange = { accessibilityPrefs.setTtsEnabled(it) }
            )
            Spacer(Modifier.height(16.dp))

            // High contrast
            SettingsSwitchRow(
                icon = Icons.Default.Contrast,
                title = "High contrast",
                subtitle = "Stronger contrast and clearer borders for easier viewing.",
                checked = highContrast,
                onCheckedChange = { accessibilityPrefs.setHighContrast(it) }
            )
            Spacer(Modifier.height(16.dp))

            // Font size
            Text(
                "Text size",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(8.dp))
            FontScale.entries.forEach { scale ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumTouchTarget()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = fontScale == scale,
                        onClick = { accessibilityPrefs.setFontScale(scale) }
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(scale.label, style = MaterialTheme.typography.bodyLarge)
                }
            }
            Spacer(Modifier.height(24.dp))

            // Voice commands
            SettingsSwitchRow(
                icon = Icons.Default.Mic,
                title = "Voice commands",
                subtitle = "Say \"Add medicine\", \"Next appointment\", \"Call emergency\", or \"Find hospital\".",
                checked = voiceCommandsEnabled,
                onCheckedChange = { accessibilityPrefs.setVoiceCommandsEnabled(it) }
            )
            if (voiceCommandsEnabled) {
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        voiceError = null
                        listening = true
                        voiceHelper.startListening()
                    },
                    modifier = Modifier.minimumTouchTarget()
                ) {
                    Icon(Icons.Default.Mic, contentDescription = null, Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (listening) "Listening…" else "Try voice command")
                }
                voiceError?.let { msg ->
                    Spacer(Modifier.height(8.dp))
                    Text(
                        msg,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
            OutlinedButton(
                onClick = onEditProfile,
                modifier = Modifier.fillMaxWidth().minimumTouchTarget()
            ) {
                Text("Edit profile")
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
