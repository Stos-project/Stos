package com.m4ykey.stos

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.m4ykey.stos.core.ui.theme.StosTheme
import com.m4ykey.stos.navigation.AppNavigation
import com.m4ykey.stos.settings.domain.ThemeManager
import com.m4ykey.stos.settings.domain.model.ThemeMode
import org.koin.compose.koinInject

@Composable
@Preview
fun App() {
    val themeManager : ThemeManager = koinInject()
    val themeMode by themeManager.themeMode.collectAsStateWithLifecycle()

    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    StosTheme(darkTheme = darkTheme) {
        AppNavigation(
            modifier = Modifier.fillMaxSize()
        )
    }
}
