package com.m4ykey.stos.settings.di

import com.m4ykey.stos.settings.domain.ThemeManager
import org.koin.dsl.module

val settingsModule = module {
    single { ThemeManager(get()) }
}
