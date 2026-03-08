package com.example.carepal.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.carepal.R
import com.example.carepal.data.model.UserProfile
import com.example.carepal.ui.theme.SoftGreen
import com.example.carepal.ui.theme.minimumTouchTarget

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignupScreen(
    onSignUpSuccess: () -> Unit,
    onBack: () -> Unit,
    viewModel: com.example.carepal.ui.viewmodel.AuthViewModel,
    modifier: Modifier = Modifier
) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var dateOfBirth by remember { mutableStateOf("") }
    var bloodType by remember { mutableStateOf("") }
    var allergies by remember { mutableStateOf("") }
    var chronicConditions by remember { mutableStateOf("") }
    var currentMedications by remember { mutableStateOf("") }
    var emergencyContactName by remember { mutableStateOf("") }
    var emergencyContactPhone by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF2D3A5F),
                        Color(0xFF1E2D47),
                        Color(0xFF162238)
                    )
                )
            )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar with back (over gradient)
            TopAppBar(
                title = { Text("Create account", fontWeight = FontWeight.SemiBold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.minimumTouchTarget()) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = Color.White
                )
            )
            // Hero section with app logo
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.app_logo),
                    contentDescription = "CarePal logo",
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .heightIn(max = 140.dp),
                    contentScale = ContentScale.Fit
                )
            }

            // White card with form
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp)
                        .padding(bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Image(
                            painter = painterResource(R.drawable.app_logo),
                            contentDescription = "CarePal logo",
                            modifier = Modifier.size(40.dp),
                            contentScale = ContentScale.Fit
                        )
                        Text("Account", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedTextField(value = fullName, onValueChange = { fullName = it; error = null }, label = { Text("Full name") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp))
                    OutlinedTextField(value = email, onValueChange = { email = it; error = null }, label = { Text("Email") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
                    OutlinedTextField(value = password, onValueChange = { password = it; error = null }, label = { Text("Password") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password))
                    OutlinedTextField(value = confirmPassword, onValueChange = { confirmPassword = it; error = null }, label = { Text("Confirm password") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password))

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Medical details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                    OutlinedTextField(value = dateOfBirth, onValueChange = { dateOfBirth = it }, label = { Text("Date of birth (e.g. 1990-01-15)") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp))
                    OutlinedTextField(value = bloodType, onValueChange = { bloodType = it }, label = { Text("Blood type") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), placeholder = { Text("e.g. O+, A-") })
                    OutlinedTextField(value = allergies, onValueChange = { allergies = it }, label = { Text("Allergies") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), minLines = 2, placeholder = { Text("List any allergies (e.g. Penicillin, nuts)") })
                    OutlinedTextField(value = chronicConditions, onValueChange = { chronicConditions = it }, label = { Text("Chronic conditions") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), minLines = 2, placeholder = { Text("e.g. Diabetes, hypertension") })
                    OutlinedTextField(value = currentMedications, onValueChange = { currentMedications = it }, label = { Text("Current medications") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), minLines = 2, placeholder = { Text("Medications you take regularly") })
                    OutlinedTextField(value = emergencyContactName, onValueChange = { emergencyContactName = it }, label = { Text("Emergency contact name") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp))
                    OutlinedTextField(value = emergencyContactPhone, onValueChange = { emergencyContactPhone = it }, label = { Text("Emergency contact phone") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
                    OutlinedTextField(value = height, onValueChange = { height = it }, label = { Text("Height (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), placeholder = { Text("e.g. 170 cm") })
                    OutlinedTextField(value = weight, onValueChange = { weight = it }, label = { Text("Weight (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), placeholder = { Text("e.g. 70 kg") })

                    if (error != null) {
                        Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        onClick = {
                            error = null
                            when {
                                fullName.isBlank() -> error = "Please enter your name"
                                email.isBlank() -> error = "Please enter your email"
                                password.isBlank() -> error = "Please enter a password"
                                password.length < 4 -> error = "Password must be at least 4 characters"
                                password != confirmPassword -> error = "Passwords do not match"
                                else -> {
                                    isLoading = true
                                    val profile = UserProfile(
                                        email = email.trim(),
                                        passwordHash = "",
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
                                    viewModel.signUp(profile, password) { result ->
                                        isLoading = false
                                        result.onSuccess { onSignUpSuccess() }
                                            .onFailure { e ->
                                                error = if (e.message == "NO_INTERNET")
                                                    "No internet connection. Please turn on Wi‑Fi or mobile data and try again."
                                                else
                                                    (e.message ?: "Sign up failed")
                                            }
                                    }
                                }
                            }
                        },
                        enabled = !isLoading,
                        colors = ButtonDefaults.buttonColors(containerColor = SoftGreen)
                    ) {
                        if (isLoading) CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                        else Text("Sign Up")
                    }
                }
            }
        }
    }
}
