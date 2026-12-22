package com.m4ykey.stos.settings.domain

import com.m4ykey.stos.settings.data.ThemePreferenceStore
import com.m4ykey.stos.settings.domain.model.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ThemeManager(
    private val store : ThemePreferenceStore
) {

    private val _themeMode = MutableStateFlow(store.getThemeMode())
    val themeMode : StateFlow<ThemeMode> = _themeMode.asStateFlow()

    fun setThemeMode(mode : ThemeMode) {
        if (_themeMode.value == mode) return
        _themeMode.value = mode
        store.setThemeMode(mode)
    }

}
