package com.example.carepal.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Person
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.ui.Alignment
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import com.example.carepal.ui.components.AiFab
import com.example.carepal.ui.components.EmergencyFab
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.carepal.ui.screen.AddAppointmentScreen
import com.example.carepal.ui.screen.ChatScreen
import com.example.carepal.ui.screen.AddMedicationScreen
import com.example.carepal.ui.screen.AppointmentsScreen
import com.example.carepal.ui.screen.HomeScreen
import com.example.carepal.ui.screen.MedicationsScreen
import com.example.carepal.ui.screen.NewsScreen
import com.example.carepal.ui.screen.EditProfileScreen
import com.example.carepal.ui.screen.LoginScreen
import com.example.carepal.ui.screen.MedicalCentresMapScreen
import com.example.carepal.ui.screen.ProfileScreen
import com.example.carepal.ui.screen.SettingsScreen
import com.example.carepal.ui.screen.SignupScreen
import com.example.carepal.ui.viewmodel.AppointmentViewModel
import com.example.carepal.ui.viewmodel.ChatViewModel
import com.example.carepal.ui.viewmodel.AuthViewModel
import com.example.carepal.ui.theme.CarePalTheme
import com.example.carepal.ui.viewmodel.MedicalCentresViewModel
import com.example.carepal.ui.viewmodel.MedicationViewModel
import com.example.carepal.ui.viewmodel.NewsViewModel
import com.example.carepal.ui.util.VoiceCommand
import com.example.carepal.ui.viewmodel.WaterTrackerViewModel

/**
 * I use this to define every screen in my app. Each screen has:
 * - route: the “address” we use when navigating (e.g. "home", "chat").
 * - title: what to show in the bottom bar.
 * - icon: the little picture next to the title.
 */
sealed class Screen(val route: String, val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    object Login : Screen("login", "Login", Icons.Default.Person)
    object SignUp : Screen("signup", "Sign up", Icons.Default.Person)
    object EditProfile : Screen("edit_profile", "Edit profile", Icons.Default.Person)
    object Home : Screen("home", "Home", Icons.Default.Home)
    object News : Screen("news", "Medical News", Icons.Default.Newspaper)
    object Medicine : Screen("medicine", "Medicine", Icons.Default.LocalPharmacy)
    object AddMedicine : Screen("add_medicine", "Add medicine", Icons.Default.LocalPharmacy)
    object Appointments : Screen("appointments", "Appointments", Icons.Default.CalendarToday)
    object AddAppointment : Screen("add_appointment", "Add appointment", Icons.Default.CalendarToday)
    object Profile : Screen("profile", "Profile", Icons.Default.Person)
    object MedicalCentres : Screen("medical_centres", "Medical Centres", Icons.Default.LocationOn)
    object Settings : Screen("settings", "Accessibility", Icons.Default.Person)
    object Chat : Screen("chat", "Ask AI", Icons.Default.Chat)
}

/**
 * This is the root of my navigation. It decides: are you logged in or not?
 * - If not logged in: I show the login/signup screens.
 * - If logged in: I show the main app (home, medicine, appointments, etc.) with the bottom bar.
 * I wrap everything in CarePalTheme so the colours and text size follow the user’s accessibility settings.
 */
@Composable
fun MainNavigation(
    authViewModel: AuthViewModel,
    newsViewModel: NewsViewModel,
    medicationViewModel: MedicationViewModel,
    appointmentViewModel: AppointmentViewModel,
    waterTrackerViewModel: WaterTrackerViewModel,
    medicalCentresViewModel: MedicalCentresViewModel,
    chatViewModel: ChatViewModel,
    accessibilityPrefs: com.example.carepal.data.preferences.AccessibilityPreferences,
    ttsHelper: com.example.carepal.ui.util.TextToSpeechHelper,
    modifier: Modifier = Modifier
) {
    // I read the user’s theme choices so the whole app can use them.
    val highContrast by accessibilityPrefs.highContrast.collectAsState()
    val fontScale by accessibilityPrefs.fontScale.collectAsState()
    val currentUser by authViewModel.currentUser.collectAsState()
    val darkTheme = androidx.compose.foundation.isSystemInDarkTheme()

    CarePalTheme(
        darkTheme = darkTheme,
        highContrast = highContrast,
        fontScale = fontScale.scale
    ) {
    // Logged in? Show the main app. Not logged in? Show login/signup.
    if (currentUser != null) {
        val navController = rememberNavController()
        ScaffoldWithBottomBar(
            navController = navController,
            authViewModel = authViewModel,
            newsViewModel = newsViewModel,
            medicationViewModel = medicationViewModel,
            appointmentViewModel = appointmentViewModel,
            waterTrackerViewModel = waterTrackerViewModel,
            medicalCentresViewModel = medicalCentresViewModel,
            chatViewModel = chatViewModel,
            accessibilityPrefs = accessibilityPrefs,
            ttsHelper = ttsHelper,
            modifier = modifier
        )
    } else {
        // No user yet – show login and signup only.
        val authNavController = rememberNavController()
        NavHost(
            navController = authNavController,
            startDestination = Screen.Login.route,
            modifier = modifier
        ) {
            composable(Screen.Login.route) {
                LoginScreen(
                    onLoginSuccess = { /* state update will show main app */ },
                    onNavigateToSignUp = { authNavController.navigate(Screen.SignUp.route) },
                    viewModel = authViewModel
                )
            }
            composable(Screen.SignUp.route) {
                SignupScreen(
                    onSignUpSuccess = { /* state update will show main app */ },
                    onBack = { authNavController.popBackStack() },
                    viewModel = authViewModel
                )
            }
        }
    }
    }
}

/**
 * This is the main layout after you’re logged in. I draw:
 * - A bottom bar with tabs: Home, News, Medicine, Appointments, Medical Centres, Profile.
 * - The big area in the middle where one screen at a time is shown (NavHost).
 * - The emergency call FAB on the left (always visible).
 * - The “Ask AI” FAB on the right, but only on the Home screen.
 */
@Composable
fun ScaffoldWithBottomBar(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    newsViewModel: NewsViewModel,
    medicationViewModel: MedicationViewModel,
    appointmentViewModel: AppointmentViewModel,
    waterTrackerViewModel: WaterTrackerViewModel,
    medicalCentresViewModel: MedicalCentresViewModel,
    chatViewModel: ChatViewModel,
    accessibilityPrefs: com.example.carepal.data.preferences.AccessibilityPreferences,
    ttsHelper: com.example.carepal.ui.util.TextToSpeechHelper,
    modifier: Modifier = Modifier
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    // I need to know which screen we’re on so I can show the AI FAB only on Home.
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Scaffold(
        modifier = modifier,
        bottomBar = {
            NavigationBar {
                val screens = listOf(Screen.Home, Screen.News, Screen.Medicine, Screen.Appointments, Screen.MedicalCentres, Screen.Profile)
                screens.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                        label = { Text(screen.title) },
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { paddingValues ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // NavHost: this is where I swap in the right screen based on the route.
            NavHost(
                navController = navController,
                startDestination = Screen.Home.route,
                modifier = Modifier.fillMaxSize()
            ) {
            composable(Screen.Home.route) {
                // Home gets the user’s name and allergies so we can show a nice welcome and pass them to the AI if needed.
                HomeScreen(
                    newsViewModel = newsViewModel,
                    medicationViewModel = medicationViewModel,
                    appointmentViewModel = appointmentViewModel,
                    waterTrackerViewModel = waterTrackerViewModel,
                    userName = currentUser?.fullName,
                    userAllergies = currentUser?.allergies,
                    accessibilityPrefs = accessibilityPrefs,
                    ttsHelper = ttsHelper,
                    onNavigateToNews = {
                        navController.navigate(Screen.News.route) {
                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onNavigateToMedicine = {
                        navController.navigate(Screen.Medicine.route) {
                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onNavigateToAppointments = {
                        navController.navigate(Screen.Appointments.route) {
                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onNavigateToChat = {
                        navController.navigate(Screen.Chat.route)
                    }
                )
            }
            composable(Screen.Chat.route) {
                ChatScreen(
                    viewModel = chatViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.News.route) {
                NewsScreen(viewModel = newsViewModel)
            }
            composable(Screen.Medicine.route) {
                MedicationsScreen(
                    viewModel = medicationViewModel,
                    onAddMedication = { navController.navigate(Screen.AddMedicine.route) }
                )
            }
            composable(Screen.AddMedicine.route) {
                AddMedicationScreen(
                    viewModel = medicationViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.Appointments.route) {
                AppointmentsScreen(
                    viewModel = appointmentViewModel,
                    onAddAppointment = { navController.navigate(Screen.AddAppointment.route) }
                )
            }
            composable(Screen.AddAppointment.route) {
                AddAppointmentScreen(
                    viewModel = appointmentViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.MedicalCentres.route) {
                MedicalCentresMapScreen(viewModel = medicalCentresViewModel)
            }
            composable(Screen.Profile.route) {
                ProfileScreen(
                    viewModel = authViewModel,
                    onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                    onLoggedOut = { authViewModel.logout() }
                )
            }
            composable(Screen.Settings.route) {
                // When the user says “add medicine” or “next appointment” from Settings, we navigate to the right screen.
                SettingsScreen(
                    accessibilityPrefs = accessibilityPrefs,
                    onBack = { navController.popBackStack() },
                    onEditProfile = { navController.navigate(Screen.EditProfile.route) },
                    onVoiceCommand = { cmd ->
                        when (cmd) {
                            is VoiceCommand.AddMedicine -> navController.navigate(Screen.AddMedicine.route) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                            }
                            is VoiceCommand.NextAppointment -> navController.navigate(Screen.Appointments.route) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                            }
                            is VoiceCommand.CallEmergency -> { /* Emergency FAB is already on screen; user can tap it */ }
                            is VoiceCommand.FindHospital -> navController.navigate(Screen.MedicalCentres.route) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                            }
                            else -> {}
                        }
                    }
                )
            }
            composable(Screen.EditProfile.route) {
                EditProfileScreen(
                    viewModel = authViewModel,
                    onBack = { navController.popBackStack() },
                    onLoggedOut = { authViewModel.logout() }
                )
            }
            }
            // Big red emergency call button – bottom left, on every main screen.
            EmergencyFab(
                currentUser = currentUser,
                containerWidth = maxWidth,
                containerHeight = maxHeight,
                accessibilityPrefs = accessibilityPrefs,
                ttsHelper = ttsHelper,
                modifier = Modifier.align(Alignment.BottomStart)
            )
            // “Ask AI” button – bottom right, only on the Home screen so it doesn’t clutter other tabs.
            if (currentDestination?.route == Screen.Home.route) {
                AiFab(
                    onClick = { navController.navigate(Screen.Chat.route) },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp)
                )
            }
        }
    }
}
