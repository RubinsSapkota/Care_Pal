package com.example.carepal.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ContactEmergency
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.carepal.ui.theme.SoftBlue
import com.example.carepal.ui.theme.SoftCoral
import com.example.carepal.ui.theme.SoftGreen
import com.example.carepal.ui.theme.SoftLavender
import com.example.carepal.ui.theme.minimumTouchTarget
import com.example.carepal.ui.theme.SoftMint
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.carepal.data.model.UserProfile

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: com.example.carepal.ui.viewmodel.AuthViewModel,
    onNavigateToSettings: () -> Unit,
    onLoggedOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentUser by viewModel.currentUser.collectAsState()

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Profile", fontWeight = FontWeight.SemiBold) },
                actions = {
                    IconButton(onClick = onNavigateToSettings, modifier = Modifier.minimumTouchTarget()) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings", tint = MaterialTheme.colorScheme.onSurface)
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
        ) {
            if (currentUser == null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(modifier = Modifier.padding(32.dp))
                }
                return@Scaffold
            }
            val user = currentUser!!

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
            Surface(
                modifier = Modifier.size(100.dp).clip(CircleShape),
                color = SoftBlue.copy(alpha = 0.2f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(52.dp), tint = SoftBlue)
                }
            }
            Text(user.fullName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
            Text(user.email, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(16.dp))
                MedicalDetailsCard(user)
            }
            OutlinedButton(
                onClick = { viewModel.logout(); onLoggedOut() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .minimumTouchTarget(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Log out")
            }
        }
    }
}

@Composable
private fun MedicalDetailsCard(user: UserProfile) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(shape = CircleShape, color = SoftLavender.copy(alpha = 0.2f), modifier = Modifier.size(36.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.LocalHospital, contentDescription = null, Modifier.size(20.dp), tint = SoftLavender)
                    }
                }
                Text("Medical details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            ProfileDetailRow(icon = Icons.Default.CalendarToday, iconTint = SoftBlue, label = "Date of birth", value = user.dateOfBirth)
            ProfileDetailRow(icon = Icons.Default.Favorite, iconTint = SoftCoral, label = "Blood type", value = user.bloodType)
            ProfileDetailRow(icon = Icons.Default.Medication, iconTint = SoftGreen, label = "Allergies", value = user.allergies)
            ProfileDetailRow(icon = Icons.Default.LocalHospital, iconTint = SoftLavender, label = "Chronic conditions", value = user.chronicConditions)
            ProfileDetailRow(icon = Icons.Default.Medication, iconTint = SoftMint, label = "Current medications", value = user.currentMedications)
            ProfileDetailRow(icon = Icons.Default.ContactEmergency, iconTint = SoftCoral, label = "Emergency contact", value = user.emergencyContactName?.let { "${user.emergencyContactName}${user.emergencyContactPhone?.let { " — $it" } ?: ""}" })
            ProfileDetailRow(icon = Icons.Default.Person, iconTint = SoftBlue, label = "Height", value = user.height)
            ProfileDetailRow(icon = Icons.Default.Person, iconTint = SoftGreen, label = "Weight", value = user.weight)
        }
    }
}

@Composable
private fun ProfileDetailRow(icon: ImageVector, iconTint: androidx.compose.ui.graphics.Color, label: String, value: String?) {
    if (value.isNullOrBlank()) return
    Row(
        modifier = Modifier.padding(vertical = 6.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(shape = CircleShape, color = iconTint.copy(alpha = 0.15f), modifier = Modifier.size(32.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, Modifier.size(18.dp), tint = iconTint)
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
fun ProfileMenuItem(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TextButton(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Text(text = title, modifier = Modifier.fillMaxWidth(), style = MaterialTheme.typography.bodyLarge)
    }
}
