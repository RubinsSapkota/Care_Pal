package com.example.carepal.ui.theme

import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics

/**
 * I use this on buttons and icons so the tappable area is at least 48dp x 48dp. That way people with
 * limited dexterity or vision can tap them easily. I put it on IconButtons, FABs, and any small
 * clickable thing. Example: IconButton(onClick = { ... }, modifier = Modifier.minimumTouchTarget())
 */
fun Modifier.minimumTouchTarget(): Modifier =
    this.minimumInteractiveComponentSize()

/**
 * I use this on section titles (like “Upcoming medicine” or “Water intake”). It tells the screen reader
 * that this text is a heading, so users can jump from heading to heading instead of listening to
 * the whole page. Makes the app much easier to use with TalkBack.
 */
fun Modifier.accessibilityHeading(): Modifier = this.semantics { heading() }
