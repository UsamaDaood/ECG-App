package com.example.ecgapp.ui.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecg_app.data.Patient
import com.example.ecg_app.repository.PatientRepository
import kotlinx.coroutines.launch

class AuthViewModel(private val repo: PatientRepository) : ViewModel() {

    var currentPatient by mutableStateOf<Patient?>(null)
        private set

    var authError by mutableStateOf<String?>(null)
        private set

    fun signUp(
        name: String,
        email: String,
        password: String,
        dobEpochMs: Long,
        gender: String,
        weightKg: Float,
        heightCm: Float,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val existing = repo.getByEmail(email)
            if (existing != null) {
                authError = "Email already registered"
                return@launch
            }
            val insertedId = repo.insert(
                Patient(
                    name = name,
                    email = email,
                    password = password,
                    dobEpochMs = dobEpochMs,
                    gender = gender,
                    weightKg = weightKg,
                    heightCm = heightCm
                )
            )
            val newPatient = repo.getById(insertedId.toInt())
            currentPatient = newPatient
            authError = null
            onSuccess()
        }
    }

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val p = repo.login(email, password)
            if (p == null) {
                authError = "Invalid email or password"
            } else {
                currentPatient = p
                authError = null
                onSuccess()
            }
        }
    }

    fun logout() {
        currentPatient = null
    }

    fun clearError() {
        authError = null
    }
}
