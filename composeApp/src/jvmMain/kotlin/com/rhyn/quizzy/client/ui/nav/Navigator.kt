package com.rhyn.quizzy.client.ui.nav

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

class Navigator(initial: Screen = Screen.Login) {

    var currentScreen by mutableStateOf(initial)
        private set

    fun navigateTo(screen: Screen) {
        currentScreen = screen
    }
}
