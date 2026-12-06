package com.example.nole

import androidx.compose.ui.res.painterResource
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "NOLE",
        icon = painterResource("nole_icon.png"),
    ) {
        App()
    }
}