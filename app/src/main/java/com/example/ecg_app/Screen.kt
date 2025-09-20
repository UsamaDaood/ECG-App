package com.example.ecg_app

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object SignUp : Screen("signup")
    object Profile : Screen("profile")
    object ECG : Screen("ecg")
}
