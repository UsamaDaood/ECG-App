package com.example.ecg_app

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.ecgapp.ui.auth.AuthViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ProfileScreen(navController: NavController, viewModel: AuthViewModel) {
    val patient = viewModel.currentPatient
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text("Profile", style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(12.dp))
        if (patient == null) {
            Text("No user found. Please login.")
            Spacer(Modifier.height(12.dp))
            Button(onClick = { navController.navigate(Screen.Login.route) }) { Text("Go to Login") }
            return
        }

        Text("Name: ${patient.name}")
        Spacer(Modifier.height(4.dp))
        Text("Email: ${patient.email}")
        Spacer(Modifier.height(4.dp))
        Text("DOB: ${sdf.format(Date(patient.dobEpochMs))}")
        Spacer(Modifier.height(4.dp))
        Text("Gender: ${patient.gender}")
        Spacer(Modifier.height(4.dp))
        Text("Weight (kg): ${patient.weightKg}")
        Spacer(Modifier.height(4.dp))
        Text("Height (cm): ${patient.heightCm}")

        Spacer(Modifier.height(16.dp))
        Button(onClick = { navController.navigate(Screen.ECG.route) }, modifier = Modifier.fillMaxWidth()) {
            Text("Open ECG")
        }

        Spacer(Modifier.height(8.dp))
        Button(onClick = {
            viewModel.logout()
            navController.navigate(Screen.Login.route) {
                popUpTo(Screen.Profile.route) { inclusive = true }
            }
        }, modifier = Modifier.fillMaxWidth()) {
            Text("Logout")
        }
    }
}
