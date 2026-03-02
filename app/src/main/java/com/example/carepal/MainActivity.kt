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
import com.example.carepal.ui.viewmodel.AppointmentViewModelFactory
import com.example.carepal.ui.viewmodel.AuthViewModel
import com.example.carepal.ui.viewmodel.MedicationViewModel
import com.example.carepal.ui.viewmodel.MedicationViewModelFactory
import com.example.carepal.ui.viewmodel.MedicalCentresViewModel
import com.example.carepal.ui.viewmodel.NewsViewModel
import com.example.carepal.ui.viewmodel.WaterTrackerViewModel

class MainActivity : ComponentActivity() {
    private lateinit var accessibilityPrefs: AccessibilityPreferences
    private lateinit var ttsHelper: TextToSpeechHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        accessibilityPrefs = AccessibilityPreferences(application)
        ttsHelper = TextToSpeechHelper(application)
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
        setContent {
            MainNavigation(
                authViewModel = authViewModel,
                newsViewModel = newsViewModel,
                medicationViewModel = medicationViewModel,
                appointmentViewModel = appointmentViewModel,
                waterTrackerViewModel = waterTrackerViewModel,
                medicalCentresViewModel = medicalCentresViewModel,
                accessibilityPrefs = accessibilityPrefs,
                ttsHelper = ttsHelper,
                modifier = Modifier.fillMaxSize()
            )
        }
    }

    override fun onDestroy() {
        if (::ttsHelper.isInitialized) ttsHelper.shutdown()
        super.onDestroy()
    }
}
