package com.example.faceit.navigation

sealed class Screen(val route: String) {

    data object Home : Screen("home")

    data object Capture : Screen("capture")

    data object Processing : Screen("processing")

    data object Result : Screen("result")

    data object Details : Screen("details")
}