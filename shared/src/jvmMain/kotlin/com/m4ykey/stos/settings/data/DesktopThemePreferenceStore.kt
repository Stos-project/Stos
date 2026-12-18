package com.m4ykey.stos.settings.data

import com.m4ykey.stos.settings.domain.model.ThemeMode
import java.util.prefs.Preferences

class DesktopThemePreferenceStore : ThemePreferenceStore {

    private val prefs = Preferences.userRoot().node("com/m4ykey/stos/settings")

    override fun getThemeMode() : ThemeMode {
        val raw = runCatching { prefs.get(KEY, ThemeMode.SYSTEM.name) }
            .getOrDefault(ThemeMode.SYSTEM.name)
        return runCatching { ThemeMode.valueOf(raw) }.getOrDefault(ThemeMode.SYSTEM)
    }

    override fun setThemeMode(mode : ThemeMode) {
        try {
            prefs.put(KEY, mode.name)
        } catch (_ : Exception) {
            // brak dostępu do preferencji nie może wywalić aplikacji
        }
    }

    private companion object {
        const val KEY = "theme_mode"
    }
}
