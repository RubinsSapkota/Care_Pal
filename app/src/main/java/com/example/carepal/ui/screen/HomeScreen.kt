package com.example.carepal.ui.screen

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.carepal.ui.theme.SoftAmber
import com.example.carepal.ui.theme.accessibilityHeading
import com.example.carepal.ui.theme.minimumTouchTarget
import com.example.carepal.ui.theme.SoftBlue
import com.example.carepal.ui.theme.SoftCoral
import com.example.carepal.ui.theme.SoftGreen
import com.example.carepal.ui.theme.SoftLavender
import com.example.carepal.ui.theme.SoftMint
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import coil.compose.rememberAsyncImagePainter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import coil.request.ImageRequest
import com.example.carepal.data.model.Appointment
import com.example.carepal.data.model.Medication
import com.example.carepal.data.model.NewsArticle
import com.example.carepal.data.preferences.AccessibilityPreferences
import com.example.carepal.ui.util.TextToSpeechHelper
import com.example.carepal.ui.viewmodel.AppointmentViewModel
import com.example.carepal.ui.viewmodel.MedicationViewModel
import com.example.carepal.ui.viewmodel.NewsViewModel
import com.example.carepal.ui.viewmodel.WaterTrackerViewModel

private val CardRadius = 20.dp
private val SectionPadding = 20.dp

/** Small circular icon I use next to section titles (e.g. medicine, calendar). */
@Composable
private fun SectionIcon(icon: ImageVector, tint: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.size(40.dp),
        shape = CircleShape,
        color = tint.copy(alpha = 0.2f)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(22.dp), tint = tint)
        }
    }
}

/** A row with a section title and icon on the left, and an action (e.g. “View all”) on the right. */
@Composable
private fun SectionHeader(title: String, icon: ImageVector, iconTint: androidx.compose.ui.graphics.Color, action: @Composable () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionIcon(icon = icon, tint = iconTint)
            Text(text = title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold, modifier = Modifier.accessibilityHeading())
        }
        action()
    }
}

/**
 * This is the main Home screen. I show a welcome card, an “Ask CarePal AI” card, then sections for
 * upcoming medicine, appointments, water intake, and medical news. If “Read aloud” is on in Settings,
 * I speak a short summary (hi, upcoming meds, next appointment) when the screen loads. Everything
 * that’s tappable uses minimumTouchTarget() so it’s easy to tap for users with disabilities.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    newsViewModel: NewsViewModel,
    medicationViewModel: MedicationViewModel,
    appointmentViewModel: AppointmentViewModel,
    waterTrackerViewModel: WaterTrackerViewModel,
    userName: String? = null,
    userAllergies: String? = null,
    accessibilityPrefs: AccessibilityPreferences,
    ttsHelper: TextToSpeechHelper,
    onNavigateToNews: () -> Unit,
    onNavigateToMedicine: () -> Unit,
    onNavigateToAppointments: () -> Unit,
    onNavigateToChat: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by newsViewModel.uiState.collectAsState()
    val medicationUiState by medicationViewModel.uiState.collectAsState()
    val appointmentUiState by appointmentViewModel.uiState.collectAsState()
    val waterGlassCount by waterTrackerViewModel.glassCount.collectAsState()
    val ttsEnabled by accessibilityPrefs.ttsEnabled.collectAsState()
    LaunchedEffect(Unit) { waterTrackerViewModel.refreshIfNewDay() }

    /**
     * When "Read aloud" (TTS) is enabled, speak a short home summary once after the screen loads.
     * LaunchedEffect runs when any of its keys change (ttsEnabled, upcoming meds, appointments).
     * Steps: (1) If TTS off, exit. (2) Wait 600ms so the screen is visible. (3) Build a sentence:
     * "Hi [name]. Upcoming medicine: [up to 3 meds with name, dosage, first time]. Next appointment: [doctor] on [date]."
     * (4) Only speak if we have more than just "Hi name" (i.e. at least one med or appointment).
     */
    // If “Read aloud” is on, I wait a moment then speak: “Hi [name]. Upcoming medicine: … Next appointment: …”
    LaunchedEffect(ttsEnabled, medicationUiState.upcomingMedications, appointmentUiState.appointments) {
        if (!ttsEnabled) return@LaunchedEffect
        delay(600)
        val name = userName?.takeIf { it.isNotBlank() } ?: "User"
        val parts = mutableListOf<String>()
        parts.add("Hi $name. ")
        if (medicationUiState.upcomingMedications.isNotEmpty()) {
            val meds = medicationUiState.upcomingMedications.take(3).joinToString(". ") { m ->
                "${m.name} ${m.dosage} at ${m.times.firstOrNull() ?: ""}"
            }
            parts.add("Upcoming medicine: $meds. ")
        }
        val nextAppointment = appointmentUiState.appointments
            .filter { it.dateTimeMillis > System.currentTimeMillis() }
            .minByOrNull { it.dateTimeMillis }
        if (nextAppointment != null) {
            val dateStr = java.text.SimpleDateFormat("EEEE, MMM d 'at' h a", Locale.getDefault()).format(java.util.Date(nextAppointment.dateTimeMillis))
            parts.add("Next appointment: ${nextAppointment.doctorName} on $dateStr. ")
        }
        if (parts.size > 1) ttsHelper.speak(parts.joinToString(""))
    }
    
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "CarePal",
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.titleLarge
                    )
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
                .padding(20.dp)
        ) {
            // Top card: “Hi, [name]!” and a short line (allergies reminder or “Stay informed”).
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(CardRadius),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier.padding(SectionPadding),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    SectionIcon(icon = Icons.Default.Favorite, tint = SoftCoral)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (!userName.isNullOrBlank()) "Hi, $userName!" else "Welcome to CarePal",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = when {
                                !userAllergies.isNullOrBlank() -> "Remember your allergies: $userAllergies"
                                !userName.isNullOrBlank() -> "Stay informed with health updates"
                                else -> "Stay informed with the latest medical news"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            // Tapping this card opens the AI chat.
            Card(
                modifier = Modifier.fillMaxWidth().clickable(onClick = onNavigateToChat),
                colors = CardDefaults.cardColors(containerColor = SoftBlue.copy(alpha = 0.12f)),
                shape = RoundedCornerShape(CardRadius),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier.padding(SectionPadding),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    SectionIcon(icon = Icons.Default.Chat, tint = SoftBlue)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ask CarePal AI",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Get answers about your meds, appointments & health tips",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(28.dp))
            // Section: upcoming medicine (or “My medicine” if none upcoming) with “View all” / “Manage”.
            SectionHeader(
                title = if (medicationUiState.upcomingMedications.isNotEmpty()) "Upcoming medicine" else "My medicine",
                icon = Icons.Default.LocalPharmacy,
                iconTint = SoftGreen
            ) {
                TextButton(onClick = onNavigateToMedicine) {
                    Text(if (medicationUiState.upcomingMedications.isNotEmpty()) "View all" else "Manage")
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            if (medicationUiState.upcomingMedications.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SoftGreen.copy(alpha = 0.08f)),
                    shape = RoundedCornerShape(CardRadius)
                ) {
                    Column(modifier = Modifier.padding(SectionPadding)) {
                        medicationUiState.upcomingMedications.take(2).forEach { med ->
                            UpcomingMedicineRow(medication = med)
                            if (med != medicationUiState.upcomingMedications.take(2).last()) {
                                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                            }
                        }
                    }
                }
            } else if (medicationUiState.medications.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onNavigateToMedicine),
                    shape = RoundedCornerShape(CardRadius),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Text(
                        text = "No medicine added. Tap to add.",
                        modifier = Modifier.padding(SectionPadding),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(CardRadius)
                ) {
                    Text(
                        text = "No upcoming medicine in the next 12 hours.",
                        modifier = Modifier.padding(SectionPadding),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            Spacer(modifier = Modifier.height(28.dp))
            // Upcoming appointments
            SectionHeader(
                title = if (appointmentUiState.upcomingAppointments.isNotEmpty()) "Upcoming appointments" else "My appointments",
                icon = Icons.Default.CalendarToday,
                iconTint = SoftBlue
            ) {
                TextButton(onClick = onNavigateToAppointments) {
                    Text(if (appointmentUiState.upcomingAppointments.isNotEmpty()) "View all" else "Manage")
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            if (appointmentUiState.upcomingAppointments.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SoftBlue.copy(alpha = 0.08f)),
                    shape = RoundedCornerShape(CardRadius)
                ) {
                    Column(modifier = Modifier.padding(SectionPadding)) {
                        appointmentUiState.upcomingAppointments.take(2).forEach { apt ->
                            UpcomingAppointmentRow(appointment = apt)
                            if (apt != appointmentUiState.upcomingAppointments.take(2).last()) {
                                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                            }
                        }
                    }
                }
            } else if (appointmentUiState.appointments.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onNavigateToAppointments),
                    shape = RoundedCornerShape(CardRadius),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Text(
                        text = "No appointments. Tap to add.",
                        modifier = Modifier.padding(SectionPadding),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(CardRadius)
                ) {
                    Text(
                        text = "No upcoming appointments in the next 48 hours.",
                        modifier = Modifier.padding(SectionPadding),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            Spacer(modifier = Modifier.height(28.dp))
            // Medical News
            SectionHeader(
                title = "Latest Medical News",
                icon = Icons.Default.Newspaper,
                iconTint = SoftCoral
            ) {
                TextButton(onClick = onNavigateToNews) { Text("See All") }
            }
            Spacer(modifier = Modifier.height(12.dp))
            
            // News Snapshot List
            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                
                uiState.error != null -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Text(
                            text = "Unable to load news. ${uiState.error}",
                            modifier = Modifier.padding(16.dp),
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
                
                uiState.articles.isEmpty() -> {
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No news articles available",
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
                
                else -> {
                    // Show first 5 articles in horizontal scroll
                    val snapshotArticles = uiState.articles.take(5)
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(snapshotArticles) { article ->
                            NewsSnapshotCard(article = article)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(28.dp))
            SectionHeader(
                title = "Daily water intake",
                icon = Icons.Default.Favorite,
                iconTint = SoftMint
            ) { }
            Spacer(modifier = Modifier.height(12.dp))
            WaterIntakeCard(
                currentGlasses = waterGlassCount,
                goalGlasses = WaterTrackerViewModel.DAILY_GOAL,
                onAddGlass = { waterTrackerViewModel.addGlass() },
                onRemoveGlass = { waterTrackerViewModel.removeGlass() }
            )
            Spacer(modifier = Modifier.height(28.dp))
            SectionHeader(
                title = "Healthy tips",
                icon = Icons.Default.Favorite,
                iconTint = SoftAmber
            ) { }
            Spacer(modifier = Modifier.height(12.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SoftAmber.copy(alpha = 0.1f)),
                shape = RoundedCornerShape(CardRadius)
            ) {
                Column(modifier = Modifier.padding(SectionPadding)) {
                    Text(
                        text = "• Get 7–8 hours of sleep each night.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "• Move for at least 30 minutes most days.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "• Eat more vegetables and whole foods.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "• Take short breaks to reduce stress.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "• Don’t skip meals; eat at regular times.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun NewsSnapshotCard(article: NewsArticle) {
    val context = LocalContext.current
    
    Card(
        modifier = Modifier
            .width(280.dp)
            .height(320.dp)
            .clickable {
                article.url?.takeIf { it.isNotBlank() }?.let { url ->
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                }
            },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(CardRadius)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Image
            article.urlToImage?.let { imageUrl ->
                Image(
                    painter = rememberAsyncImagePainter(
                        ImageRequest.Builder(LocalContext.current)
                            .data(imageUrl)
                            .crossfade(true)
                            .build()
                    ),
                    contentDescription = article.displayTitle(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)),
                    contentScale = ContentScale.Crop
                )
            } ?: run {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No Image",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            // Content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
            ) {
                // Title
                Text(
                    text = article.displayTitle(),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Source and Date
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = article.source?.displayName() ?: "Unknown",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                    
                    article.publishedAt?.let { publishedAt ->
                        Text(
                            text = formatDateShort(publishedAt),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

fun formatDateShort(dateString: String): String {
    return try {
        val inputFormat = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", java.util.Locale.getDefault())
        val outputFormat = java.text.SimpleDateFormat("MMM dd", java.util.Locale.getDefault())
        val date = inputFormat.parse(dateString)
        date?.let { outputFormat.format(it) } ?: dateString
    } catch (e: Exception) {
        dateString
    }
}

@Composable
fun UpcomingMedicineRow(medication: Medication) {
    val nextMs = medication.getNextReminderTimeMillis()
    val timeStr = if (nextMs != null) {
        val c = java.util.Calendar.getInstance().apply { timeInMillis = nextMs }
        String.format("%02d:%02d", c.get(java.util.Calendar.HOUR_OF_DAY), c.get(java.util.Calendar.MINUTE))
    } else medication.times.firstOrNull() ?: ""
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = medication.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${medication.dosage} at $timeStr",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = timeStr,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
fun UpcomingAppointmentRow(appointment: Appointment) {
    val dateStr = SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date(appointment.dateTimeMillis))
    val timeStr = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(appointment.dateTimeMillis))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = appointment.doctorName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "$dateStr at $timeStr",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = timeStr,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
fun WaterIntakeCard(
    currentGlasses: Int,
    goalGlasses: Int,
    onAddGlass: () -> Unit,
    onRemoveGlass: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isGoalReached = currentGlasses >= goalGlasses
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isGoalReached)
                SoftMint.copy(alpha = 0.2f)
            else
                SoftBlue.copy(alpha = 0.1f)
        ),
        shape = RoundedCornerShape(CardRadius)
    ) {
        Column(modifier = Modifier.padding(SectionPadding)) {
            if (isGoalReached) {
                Text(
                    text = "Hurray! You did it! 🎉",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "You've had all $goalGlasses glasses today. Resets at midnight.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    text = "Goal: $goalGlasses glasses (~2 L) per day",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$currentGlasses / $goalGlasses glasses",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilledIconButton(
                        onClick = onRemoveGlass,
                        enabled = currentGlasses > 0,
                        modifier = Modifier.minimumTouchTarget()
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Remove one glass of water")
                    }
                    Spacer(Modifier.width(8.dp))
                    FilledIconButton(
                        onClick = onAddGlass,
                        enabled = currentGlasses < goalGlasses,
                        modifier = Modifier.minimumTouchTarget()
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add one glass of water")
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                repeat(goalGlasses) { index ->
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(
                                if (index < currentGlasses)
                                    MaterialTheme.colorScheme.primary
                                else
                                    MaterialTheme.colorScheme.surfaceVariant
                            )
                            .then(
                                if (index >= currentGlasses)
                                    Modifier.border(2.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), CircleShape)
                                else Modifier
                            )
                    )
                }
            }
        }
    }
}
