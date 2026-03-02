package com.example.carepal.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.carepal.ui.theme.minimumTouchTarget
import com.example.carepal.data.model.UserProfile
import androidx.compose.foundation.shape.RoundedCornerShape

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    viewModel: com.example.carepal.ui.viewmodel.AuthViewModel,
    onBack: () -> Unit,
    onLoggedOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentUser by viewModel.currentUser.collectAsState()
    if (currentUser == null) {
        CircularProgressIndicator(Modifier.padding(32.dp))
        return
    }
    val user = currentUser!!

    var fullName by remember(user) { mutableStateOf(user.fullName) }
    var dateOfBirth by remember(user) { mutableStateOf(user.dateOfBirth ?: "") }
    var bloodType by remember(user) { mutableStateOf(user.bloodType ?: "") }
    var allergies by remember(user) { mutableStateOf(user.allergies ?: "") }
    var chronicConditions by remember(user) { mutableStateOf(user.chronicConditions ?: "") }
    var currentMedications by remember(user) { mutableStateOf(user.currentMedications ?: "") }
    var emergencyContactName by remember(user) { mutableStateOf(user.emergencyContactName ?: "") }
    var emergencyContactPhone by remember(user) { mutableStateOf(user.emergencyContactPhone ?: "") }
    var height by remember(user) { mutableStateOf(user.height ?: "") }
    var weight by remember(user) { mutableStateOf(user.weight ?: "") }
    var error by remember { mutableStateOf<String?>(null) }
    var saved by remember { mutableStateOf(false) }

    LaunchedEffect(saved) {
        if (saved) onBack()
    }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Edit profile", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.minimumTouchTarget()) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onSurface)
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
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Account", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it; error = null },
                label = { Text("Full name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )
            OutlinedTextField(
                value = user.email,
                onValueChange = { },
                label = { Text("Email") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                enabled = false
            )

            Spacer(modifier = Modifier.height(8.dp))
            Text("Medical details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            OutlinedTextField(value = dateOfBirth, onValueChange = { dateOfBirth = it }, label = { Text("Date of birth") }, singleLine = true, modifier = Modifier.fillMaxWidth(), placeholder = { Text("e.g. 1990-01-15") })
            OutlinedTextField(value = bloodType, onValueChange = { bloodType = it }, label = { Text("Blood type") }, singleLine = true, modifier = Modifier.fillMaxWidth(), placeholder = { Text("e.g. O+, A-") })
            OutlinedTextField(value = allergies, onValueChange = { allergies = it }, label = { Text("Allergies") }, modifier = Modifier.fillMaxWidth(), minLines = 2, placeholder = { Text("e.g. Penicillin, nuts") })
            OutlinedTextField(value = chronicConditions, onValueChange = { chronicConditions = it }, label = { Text("Chronic conditions") }, modifier = Modifier.fillMaxWidth(), minLines = 2, placeholder = { Text("e.g. Diabetes, hypertension") })
            OutlinedTextField(value = currentMedications, onValueChange = { currentMedications = it }, label = { Text("Current medications") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
            OutlinedTextField(value = emergencyContactName, onValueChange = { emergencyContactName = it }, label = { Text("Emergency contact name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = emergencyContactPhone, onValueChange = { emergencyContactPhone = it }, label = { Text("Emergency contact phone") }, singleLine = true, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
            OutlinedTextField(value = height, onValueChange = { height = it }, label = { Text("Height") }, singleLine = true, modifier = Modifier.fillMaxWidth(), placeholder = { Text("e.g. 170 cm") })
            OutlinedTextField(value = weight, onValueChange = { weight = it }, label = { Text("Weight") }, singleLine = true, modifier = Modifier.fillMaxWidth(), placeholder = { Text("e.g. 70 kg") })

            if (error != null) {
                Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp),
                onClick = {
                    if (fullName.isBlank()) {
                        error = "Please enter your name"
                        return@Button
                    }
                    error = null
                    val updated = UserProfile(
                        email = user.email,
                        passwordHash = user.passwordHash,
                        uid = user.uid,
                        fullName = fullName.trim(),
                        dateOfBirth = dateOfBirth.takeIf { it.isNotBlank() },
                        bloodType = bloodType.takeIf { it.isNotBlank() },
                        allergies = allergies.takeIf { it.isNotBlank() },
                        chronicConditions = chronicConditions.takeIf { it.isNotBlank() },
                        currentMedications = currentMedications.takeIf { it.isNotBlank() },
                        emergencyContactName = emergencyContactName.takeIf { it.isNotBlank() },
                        emergencyContactPhone = emergencyContactPhone.takeIf { it.isNotBlank() },
                        height = height.takeIf { it.isNotBlank() },
                        weight = weight.takeIf { it.isNotBlank() }
                    )
                    viewModel.updateProfile(updated)
                    saved = true
                }
            ) {
                Text("Save changes")
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = { viewModel.logout(); onLoggedOut() },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Log out")
            }
        }
    }
}
