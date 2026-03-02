package com.example.carepal.ui.theme

import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics

/**
 * Minimum touch target size for accessibility (motor, low vision).
 * Use on IconButton, FAB, and other tappable elements.
 * Material3 reserves at least 48.dp (via LocalMinimumInteractiveComponentSize).
 */
fun Modifier.minimumTouchTarget(): Modifier =
    this.minimumInteractiveComponentSize()

/**
 * Mark composables as headings for screen reader navigation (e.g. "Upcoming medicine", "Welcome").
 */
fun Modifier.accessibilityHeading(): Modifier = this.semantics { heading() }
