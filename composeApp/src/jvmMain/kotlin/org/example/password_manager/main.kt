package org.example.password_manager

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Генератор и анализатор паролей - Лабораторная работа №1",
        state = rememberWindowState(width = 800.dp, height = 900.dp)
    ) {
        App()
    }
}