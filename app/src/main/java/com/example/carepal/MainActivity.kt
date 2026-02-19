package com.example.carepal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.example.carepal.navigation.MainNavigation
import com.example.carepal.ui.theme.CarePalTheme
import com.example.carepal.ui.viewmodel.AppointmentViewModel
import com.example.carepal.ui.viewmodel.MedicationViewModel
import com.example.carepal.ui.viewmodel.NewsViewModel
import com.example.carepal.ui.viewmodel.AuthViewModel
import com.example.carepal.ui.viewmodel.MedicalCentresViewModel
import com.example.carepal.ui.viewmodel.WaterTrackerViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val newsViewModel = NewsViewModel()
        val medicationViewModel = MedicationViewModel(application)
        val appointmentViewModel = AppointmentViewModel(application)
        val waterTrackerViewModel = WaterTrackerViewModel(application)
        val medicalCentresViewModel = MedicalCentresViewModel(application)
        val authViewModel = AuthViewModel(application)
        setContent {
            CarePalTheme {
                MainNavigation(
                    authViewModel = authViewModel,
                    newsViewModel = newsViewModel,
                    medicationViewModel = medicationViewModel,
                    appointmentViewModel = appointmentViewModel,
                    waterTrackerViewModel = waterTrackerViewModel,
                    medicalCentresViewModel = medicalCentresViewModel,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
