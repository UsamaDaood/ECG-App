package com.example.ecg_app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.rememberNavController
import androidx.room.Room
import com.example.ecgapp.ui.auth.AuthViewModel
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.example.ecg_app.data.AppDatabase
import com.example.ecg_app.repository.PatientRepository

class MainActivity : ComponentActivity() {
    private lateinit var authViewModel: AuthViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // create DB and repo
        val db = Room.databaseBuilder(applicationContext, AppDatabase::class.java, "ecg-db")
            .fallbackToDestructiveMigration()
            .build()
        val repo = PatientRepository(db.patientDao())

        // create ViewModel using factory
        authViewModel = ViewModelProvider(this, AuthViewModelFactory(repo)).get(AuthViewModel::class.java)

        setContent {
            AppContent(authViewModel)
        }
    }
}

@Composable
fun AppContent(viewModel: AuthViewModel) {
    MaterialTheme {
        Surface {
            val navController = rememberNavController()
            NavHost(navController = navController, startDestination = Screen.Login.route) {
                composable(Screen.Login.route) { LoginScreen(navController = navController, viewModel = viewModel) }
                composable(Screen.SignUp.route) { SignUpScreen(navController = navController, viewModel = viewModel) }
                composable(Screen.Profile.route) { ProfileScreen(navController = navController, viewModel = viewModel) }
                composable(Screen.ECG.route) { ECGScreen() }
            }
        }
    }
}
