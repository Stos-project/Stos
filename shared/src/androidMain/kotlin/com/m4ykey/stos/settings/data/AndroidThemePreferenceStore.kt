package com.m4ykey.stos.settings.data

import android.content.Context
import com.m4ykey.stos.AndroidContext
import com.m4ykey.stos.settings.domain.model.ThemeMode

class AndroidThemePreferenceStore : ThemePreferenceStore {

    private val prefs by lazy {
        AndroidContext.appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    override fun getThemeMode() : ThemeMode {
        val raw = runCatching { prefs.getString(KEY, ThemeMode.SYSTEM.name) }
            .getOrNull() ?: ThemeMode.SYSTEM.name
        return runCatching { ThemeMode.valueOf(raw) }.getOrDefault(ThemeMode.SYSTEM)
    }

    override fun setThemeMode(mode : ThemeMode) {
        try {
            prefs.edit().putString(KEY, mode.name).apply()
        } catch (_ : Exception) {
            // brak dostępu do preferencji nie może wywalić aplikacji
        }
    }

    private companion object {
        const val PREFS_NAME = "stos_settings"
        const val KEY = "theme_mode"
    }
}
