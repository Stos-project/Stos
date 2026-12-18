package com.m4ykey.stos.di

import com.m4ykey.stos.network.networkModule
import com.m4ykey.stos.question.di.questionModule
import com.m4ykey.stos.search.di.searchModule
import com.m4ykey.stos.settings.di.settingsModule
import com.m4ykey.stos.sites.di.sitesModule
import com.m4ykey.stos.user.di.userModule
import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration

val modules = listOf(
    networkModule,
    questionModule,
    searchModule,
    userModule,
    sitesModule,
    settingsModule
)

fun initModule(config : KoinAppDeclaration? = null) {
    startKoin {
        config?.invoke(this)
        modules(platformModule, *modules.toTypedArray())
    }
}