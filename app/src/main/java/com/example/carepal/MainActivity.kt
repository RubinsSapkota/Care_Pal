package com.example.carepal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.example.carepal.data.preferences.AccessibilityPreferences
import com.example.carepal.navigation.MainNavigation
import com.example.carepal.ui.util.TextToSpeechHelper
import com.example.carepal.ui.viewmodel.AppointmentViewModel
import com.example.carepal.ui.viewmodel.ChatViewModel
import com.example.carepal.ui.viewmodel.AppointmentViewModelFactory
import com.example.carepal.ui.viewmodel.AuthViewModel
import com.example.carepal.ui.viewmodel.MedicationViewModel
import com.example.carepal.ui.viewmodel.MedicationViewModelFactory
import com.example.carepal.ui.viewmodel.MedicalCentresViewModel
import com.example.carepal.ui.viewmodel.NewsViewModel
import com.example.carepal.ui.viewmodel.WaterTrackerViewModel

/**
 * This is the main entry point of my app. Everything starts here.
 * I only have one Activity – MainActivity – and it creates all the stuff the rest of the app needs
 * (like login state, medicine list, AI chat, etc.) and then draws the screen.
 */
class MainActivity : ComponentActivity() {

    // I save these here so I can shut down TTS when the app closes (otherwise it keeps running in the background).
    private lateinit var accessibilityPrefs: AccessibilityPreferences
    private lateinit var ttsHelper: TextToSpeechHelper

    /**
     * Android calls this when my app first opens. Here I:
     * 1. Turn on edge-to-edge so the app can use the full screen.
     * 2. Create my settings helper (accessibility prefs) and the “read aloud” helper (TTS).
     * 3. Create all the ViewModels – they hold the data and logic for each part of the app.
     * 4. Tell Compose to draw the UI using MainNavigation (which shows either login or the main app).
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Where I keep user choices like “read aloud on/off” and “big text”.
        accessibilityPrefs = AccessibilityPreferences(application)
        // This one makes the phone speak text out loud when I want it to.
        ttsHelper = TextToSpeechHelper(application)

        // ViewModels: each one is responsible for one part of the app (auth, meds, appointments, AI chat, etc.).
        val authViewModel = AuthViewModel(application)
        val newsViewModel = NewsViewModel()
        val medicationViewModel = ViewModelProvider(
            this,
            MedicationViewModelFactory(application, authViewModel)
        ).get(MedicationViewModel::class.java)
        val appointmentViewModel = ViewModelProvider(
            this,
            AppointmentViewModelFactory(application, authViewModel)
        ).get(AppointmentViewModel::class.java)
        val waterTrackerViewModel = WaterTrackerViewModel(application)
        val medicalCentresViewModel = MedicalCentresViewModel(application)
        // Chat needs access to medication and appointment ViewModels so the AI can add meds/appointments for the user.
        val chatViewModel = ChatViewModel(application, medicationViewModel, appointmentViewModel)

        // This is where the actual UI gets drawn. I pass everything the screens need.
        setContent {
            MainNavigation(
                authViewModel = authViewModel,
                newsViewModel = newsViewModel,
                medicationViewModel = medicationViewModel,
                appointmentViewModel = appointmentViewModel,
                waterTrackerViewModel = waterTrackerViewModel,
                medicalCentresViewModel = medicalCentresViewModel,
                chatViewModel = chatViewModel,
                accessibilityPrefs = accessibilityPrefs,
                ttsHelper = ttsHelper,
                modifier = Modifier.fillMaxSize()
            )
        }
    }

    /**
     * Android calls this when the user leaves the app or closes it. I shut down the TTS engine here
     * so it doesn’t keep using battery or memory. I check isInitialized in case the app crashed
     * before everything was set up.
     */
    override fun onDestroy() {
        if (::ttsHelper.isInitialized) ttsHelper.shutdown()
        super.onDestroy()
    }
}
