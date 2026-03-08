package com.example.carepal.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.carepal.ui.theme.minimumTouchTarget
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.carepal.data.model.UserProfile
import com.example.carepal.data.preferences.AccessibilityPreferences
import com.example.carepal.ui.util.TextToSpeechHelper

// I made the button a bit bigger (64dp) so it’s easy to find and tap in a real emergency.
private val FabSize = 64.dp
private val FabMargin = 16.dp

/**
 * This is the big red emergency call button that floats on the left side of the screen. When you tap it,
 * I show a dialog: “Call 000” or “Call [your emergency contact]”. I don’t actually dial – I open the phone app
 * with the number filled in so the user can tap Call themselves. You can also drag the button to move it
 * so it doesn’t cover something important. If “Read aloud” is on in Settings, I speak the options when
 * the dialog opens.
 */
@Composable
fun EmergencyFab(
    currentUser: UserProfile?,
    containerWidth: Dp,
    containerHeight: Dp,
    accessibilityPrefs: AccessibilityPreferences,
    ttsHelper: TextToSpeechHelper,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    var showDialog by remember { mutableStateOf(false) }
    var offsetX by remember { mutableStateOf(FabMargin) }
    var offsetY by remember { mutableStateOf(-FabMargin) }

    /** I open the phone app with this number so the user can tap Call. I use ACTION_DIAL so we don’t call by accident. */
    fun dial(number: String) {
        val intent = Intent(Intent.ACTION_DIAL).apply { data = Uri.parse("tel:$number") }
        context.startActivity(intent)
    }

    // These are the limits for dragging – so the button can’t be dragged off the screen.
    val maxX = (containerWidth - FabSize - FabMargin).coerceAtLeast(0.dp)
    val minY = -(containerHeight - FabSize - FabMargin).coerceAtLeast(0.dp)

    FloatingActionButton(
        onClick = { showDialog = true },
        modifier = modifier
            .size(FabSize)
            .minimumTouchTarget()
            .semantics { contentDescription = "Emergency call. Double tap to open options. Drag to move." }
            .offset(offsetX, offsetY)
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    with(density) {
                        offsetX = (offsetX + dragAmount.x.toDp()).coerceIn(FabMargin, maxX)
                        offsetY = (offsetY + dragAmount.y.toDp()).coerceIn(minY, -FabMargin)
                    }
                }
            },
        containerColor = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        shape = CircleShape
    ) {
        Icon(Icons.Default.Call, contentDescription = null)
    }

    val ttsEnabled by accessibilityPrefs.ttsEnabled.collectAsState()
    if (showDialog) {
        // If “Read aloud” is on, I read the two options once when the dialog opens.
        LaunchedEffect(Unit) {
            if (ttsEnabled) {
                val contactName = currentUser?.emergencyContactName ?: "your contact"
                ttsHelper.speak(
                    "Emergency. Choose: Call emergency services 000, or call $contactName. "
                )
            }
        }
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Emergency call") },
            text = {
                Column {
                    Text(
                        "Choose who to call. Emergency services (000) or your saved emergency contact.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(20.dp))
                    OutlinedButton(
                        onClick = {
                            dial("000")
                            showDialog = false
                        },
                        modifier = Modifier.fillMaxWidth().minimumTouchTarget()
                    ) {
                        Text("Call emergency services (000)")
                    }
                    Spacer(Modifier.height(12.dp))
                    val contactPhone = currentUser?.emergencyContactPhone
                    val contactName = currentUser?.emergencyContactName ?: "Emergency contact"
                    if (!contactPhone.isNullOrBlank()) {
                        OutlinedButton(
                            onClick = {
                                dial(contactPhone)
                                showDialog = false
                            },
                            modifier = Modifier.fillMaxWidth().minimumTouchTarget()
                        ) {
                            Text("Call $contactName")
                        }
                    } else {
                        Text(
                            "No emergency contact set. Add one in Profile → Settings.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDialog = false }, modifier = Modifier.minimumTouchTarget()) {
                    Text("Cancel")
                }
            }
        )
    }
}
