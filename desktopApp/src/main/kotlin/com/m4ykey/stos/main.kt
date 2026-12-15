package com.m4ykey.stos

import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.m4ykey.stos.di.initModule
import com.skydoves.compose.hotswan.interpreter.runtime.InternalHotSwanApi
import com.skydoves.compose.hotswan.interpreter.runtime.installInterpreterBaselineDesktop

@OptIn(InternalHotSwanApi::class)
fun main() = application {
    // Wiąże port reloadu od razu przy starcie, dzięki czemu okno desktop pojawia się
    // w tool window HotSwan natychmiast (docs: Desktop Target Missing).
    installInterpreterBaselineDesktop()

    initModule()

    val windowState = rememberWindowState(
        width = 1200.dp,
        height = 800.dp,
        position = WindowPosition.Aligned(Alignment.Center)
    )

    Window(
        onCloseRequest = ::exitApplication,
        title = "Stos",
        resizable = true,
        state = windowState
    ) {
        App()
    }
}