package com.example.carepal.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.carepal.data.model.Appointment
import com.example.carepal.ui.theme.minimumTouchTarget
import com.example.carepal.ui.viewmodel.AppointmentViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAppointmentScreen(
    viewModel: AppointmentViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cal = remember { Calendar.getInstance().apply {
        add(Calendar.DAY_OF_YEAR, 1)
        set(Calendar.HOUR_OF_DAY, 10)
        set(Calendar.MINUTE, 0)
    } }
    val defaultDate = remember(cal) { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.time) }
    val defaultTime = remember(cal) { SimpleDateFormat("HH:mm", Locale.getDefault()).format(cal.time) }

    var doctorName by remember { mutableStateOf("") }
    var dateText by remember { mutableStateOf(defaultDate) }
    var timeText by remember { mutableStateOf(defaultTime) }
    var notes by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Add appointment", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.minimumTouchTarget()) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = doctorName,
                onValueChange = { doctorName = it },
                label = { Text("Doctor name *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = dateText,
                onValueChange = { dateText = it },
                label = { Text("Date (YYYY-MM-DD) *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                supportingText = { Text("e.g. 2025-02-25") }
            )
            OutlinedTextField(
                value = timeText,
                onValueChange = { timeText = it },
                label = { Text("Time (HH:MM) *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                supportingText = { Text("24h format, e.g. 14:30") }
            )
            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Location / clinic (optional)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (optional)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    if (doctorName.isNotBlank() && dateText.isNotBlank() && timeText.isNotBlank()) {
                        val dateParts = dateText.trim().split("-")
                        val timeParts = timeText.trim().split(":")
                        if (dateParts.size == 3 && timeParts.size >= 2) {
                            val y = dateParts[0].toIntOrNull() ?: return@Button
                            val m = (dateParts[1].toIntOrNull() ?: return@Button) - 1
                            val d = dateParts[2].toIntOrNull() ?: return@Button
                            val hour = timeParts[0].toIntOrNull() ?: return@Button
                            val min = timeParts[1].toIntOrNull() ?: return@Button
                            val c = Calendar.getInstance()
                            c.set(Calendar.YEAR, y)
                            c.set(Calendar.MONTH, m)
                            c.set(Calendar.DAY_OF_MONTH, d)
                            c.set(Calendar.HOUR_OF_DAY, hour)
                            c.set(Calendar.MINUTE, min)
                            c.set(Calendar.SECOND, 0)
                            c.set(Calendar.MILLISECOND, 0)
                            viewModel.addAppointment(
                                Appointment(
                                    doctorName = doctorName.trim(),
                                    dateTimeMillis = c.timeInMillis,
                                    notes = notes.trim().takeIf { it.isNotBlank() },
                                    location = location.trim().takeIf { it.isNotBlank() }
                                )
                            )
                            onBack()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save")
            }
        }
    }
}
