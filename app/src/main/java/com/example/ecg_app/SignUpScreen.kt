package com.example.ecg_app


import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.ecgapp.ui.auth.AuthViewModel
import java.util.*

@Composable
fun SignUpScreen(navController: NavController, viewModel: AuthViewModel) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var dobText by remember { mutableStateOf("1990-01-01") } // quick input for demo: YYYY-MM-DD
    var gender by remember { mutableStateOf("Other") }
    var weight by remember { mutableStateOf("70") }
    var height by remember { mutableStateOf("170") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Create Account", style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full name") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = dobText, onValueChange = { dobText = it }, label = { Text("DOB (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = gender, onValueChange = { gender = it }, label = { Text("Gender") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = weight, onValueChange = { weight = it }, label = { Text("Weight (kg)") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = height, onValueChange = { height = it }, label = { Text("Height (cm)") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))

        Button(onClick = {
            // parse DOB to epoch ms
            val parts = dobText.split("-")
            val dobEpoch = try {
                val cal = Calendar.getInstance()
                cal.set(parts[0].toInt(), parts[1].toInt() - 1, parts[2].toInt(), 0, 0, 0)
                cal.timeInMillis
            } catch (e: Exception) {
                0L
            }
            viewModel.signUp(
                name = name.trim(),
                email = email.trim(),
                password = password,
                dobEpochMs = dobEpoch,
                gender = gender,
                weightKg = weight.toFloatOrNull() ?: 0f,
                heightCm = height.toFloatOrNull() ?: 0f
            ) {
                navController.navigate(Screen.Profile.route) {
                    popUpTo(Screen.SignUp.route) { inclusive = true }
                }
            }
        }, modifier = Modifier.fillMaxWidth()) {
            Text("Sign up")
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = viewModel.authError ?: "",
            color = MaterialTheme.colorScheme.error
        )

        Spacer(Modifier.height(8.dp))
        Button(onClick = { navController.popBackStack() }, modifier = Modifier.fillMaxWidth()) {
            Text("Back to Login")
        }
    }
}
