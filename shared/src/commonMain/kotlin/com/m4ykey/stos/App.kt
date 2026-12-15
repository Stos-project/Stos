package com.m4ykey.stos

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.m4ykey.stos.core.ui.theme.StosTheme
import com.m4ykey.stos.navigation.AppNavigation

@Composable
@Preview
fun App() {
    StosTheme {
        AppNavigation(
            modifier = Modifier.fillMaxSize()
        )
    }
}
