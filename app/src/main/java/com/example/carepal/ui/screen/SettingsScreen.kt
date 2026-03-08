package com.example.carepal.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.Mic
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

/**
 * Accessibility settings screen. Shows toggles and options for:
 * - Read aloud (TTS): when on, the app can speak reminders and summaries.
 * - High contrast: when on, the app uses high-contrast colors.
 * - Text size: Small / Medium / Large / Extra large (radio buttons).
 * - Voice commands: when on, user can say "Add medicine", "Next appointment", etc.; "Try voice command" starts the mic.
 *
 * Reached from Profile via the settings (gear) icon. Each change is saved immediately via
 * accessibilityPrefs setters, and the app theme (CarePalTheme) and TTS/voice logic react because
 * they collect the same preferences.
 *
 * @param accessibilityPrefs Used to read current values (collectAsState) and save new ones (setTtsEnabled, etc.).
 * @param onBack Called when the user taps the back arrow; typically pops the navigation stack.
 * @param onEditProfile Called when the user taps "Edit profile"; navigates to the edit profile screen.
 * @param onVoiceCommand Called when a voice command is recognized (e.g. AddMedicine); the navigation layer uses it to navigate to the right screen.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    accessibilityPrefs: AccessibilityPreferences,
    onBack: () -> Unit,
    onEditProfile: () -> Unit,
    onVoiceCommand: (VoiceCommand) -> Unit,
    modifier: Modifier = Modifier
) {
    // Collect current values so the UI updates when user toggles something
    val ttsEnabled by accessibilityPrefs.ttsEnabled.collectAsState()
    val highContrast by accessibilityPrefs.highContrast.collectAsState()
    val fontScale by accessibilityPrefs.fontScale.collectAsState()
    val voiceCommandsEnabled by accessibilityPrefs.voiceCommandsEnabled.collectAsState()

    // Local state: are we currently listening for voice? any error message to show?
    var listening by remember { mutableStateOf(false) }
    var voiceError by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    // Voice command helper: when user says "add medicine" etc., onCommand is called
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
    // When we leave this screen, stop the speech recognizer so we don't leak it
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

            // --- Read aloud: app can speak reminders, appointments, emergency info ---
            SettingsSwitchRow(
                icon = Icons.Default.VolumeUp,
                title = "Read aloud (Text-to-Speech)",
                subtitle = "App can read medication reminders, appointments, emergency info, and news.",
                checked = ttsEnabled,
                onCheckedChange = { accessibilityPrefs.setTtsEnabled(it) }
            )
            Spacer(Modifier.height(16.dp))

            // --- High contrast: stronger colors and borders for easier viewing ---
            SettingsSwitchRow(
                icon = Icons.Default.Contrast,
                title = "High contrast",
                subtitle = "Stronger contrast and clearer borders for easier viewing.",
                checked = highContrast,
                onCheckedChange = { accessibilityPrefs.setHighContrast(it) }
            )
            Spacer(Modifier.height(16.dp))

            // --- Text size: Small / Medium / Large / Extra large (saved and applied app-wide) ---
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

            // --- Voice commands: say "Add medicine", "Next appointment", etc. ---
            SettingsSwitchRow(
                icon = Icons.Default.Mic,
                title = "Voice commands",
                subtitle = "Say \"Add medicine\", \"Next appointment\", \"Call emergency\", or \"Find hospital\".",
                checked = voiceCommandsEnabled,
                onCheckedChange = { accessibilityPrefs.setVoiceCommandsEnabled(it) }
            )
            if (voiceCommandsEnabled) {
                Spacer(Modifier.height(8.dp))
                // Tap to start microphone; when user speaks, we parse and navigate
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
            // Navigate to Edit Profile (name, emergency contact, etc.)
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

/**
 * A single row for a toggle setting: icon on the left, title and subtitle in the middle, Switch on the right.
 * Used for "Read aloud", "High contrast", and "Voice commands" so we don't repeat the same layout code.
 *
 * @param icon The icon shown on the left (e.g. VolumeUp for TTS).
 * @param title Main label (e.g. "Read aloud (Text-to-Speech)").
 * @param subtitle Explanation shown below the title in smaller text.
 * @param checked Current state of the switch (true = on).
 * @param onCheckedChange Called when the user toggles the switch; the caller should save the new value and update state.
 */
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
