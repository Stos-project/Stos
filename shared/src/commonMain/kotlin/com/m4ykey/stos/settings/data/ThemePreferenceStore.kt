package com.m4ykey.stos.settings.data

import com.m4ykey.stos.settings.domain.model.ThemeMode

interface ThemePreferenceStore {

    fun getThemeMode() : ThemeMode
    fun setThemeMode(mode : ThemeMode)

}
