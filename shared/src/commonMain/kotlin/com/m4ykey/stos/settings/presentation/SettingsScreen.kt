package com.m4ykey.stos.settings.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.m4ykey.stos.core.network.openBrowser
import com.m4ykey.stos.core.ui.ActionButton
import com.m4ykey.stos.core.ui.AppScaffold
import com.m4ykey.stos.settings.domain.ThemeManager
import com.m4ykey.stos.settings.domain.model.ThemeMode
import com.m4ykey.stos.settings.presentation.components.SettingsItem
import com.m4ykey.stos.shared.BuildKonfig
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import stos.shared.generated.resources.Res
import stos.shared.generated.resources.back
import stos.shared.generated.resources.github
import stos.shared.generated.resources.ic_arrow_back
import stos.shared.generated.resources.ic_link
import stos.shared.generated.resources.ic_settings
import stos.shared.generated.resources.ic_site
import stos.shared.generated.resources.settings
import stos.shared.generated.resources.settings_about_subtitle
import stos.shared.generated.resources.settings_appearance
import stos.shared.generated.resources.settings_data_source
import stos.shared.generated.resources.settings_data_source_desc
import stos.shared.generated.resources.settings_disclaimer
import stos.shared.generated.resources.settings_github
import stos.shared.generated.resources.settings_github_subtitle
import stos.shared.generated.resources.settings_information
import stos.shared.generated.resources.settings_license
import stos.shared.generated.resources.settings_license_subtitle
import stos.shared.generated.resources.settings_theme
import stos.shared.generated.resources.settings_theme_dark
import stos.shared.generated.resources.settings_theme_light
import stos.shared.generated.resources.settings_theme_system
import stos.shared.generated.resources.settings_version

@Composable
fun SettingsScreen(
    onBack : () -> Unit,
    modifier : Modifier = Modifier,
    themeManager : ThemeManager = koinInject()
) {
    val themeMode by themeManager.themeMode.collectAsStateWithLifecycle()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    AppScaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        title = stringResource(Res.string.settings),
        scrollBehavior = scrollBehavior,
        navigation = {
            ActionButton(
                icon = Res.drawable.ic_arrow_back,
                text = Res.string.back,
                onClick = onBack
            )
        },
        content = {
            SettingsContent(
                themeMode = themeMode,
                onThemeModeChange = themeManager::setThemeMode
            )
        }
    )
}

@Composable
fun SettingsContent(
    themeMode : ThemeMode,
    onThemeModeChange : (ThemeMode) -> Unit,
    modifier : Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "header") {
                SettingsHeader()
            }
            item(key = "appearance_title") {
                SettingsSectionTitle(stringResource(Res.string.settings_appearance))
            }
            item(key = "theme") {
                ThemeModeCard(
                    themeMode = themeMode,
                    onThemeModeChange = onThemeModeChange
                )
            }
            item(key = "information_title") {
                SettingsSectionTitle(stringResource(Res.string.settings_information))
            }
            item(key = "github") {
                SettingsItem(
                    icon = Res.drawable.github,
                    title = stringResource(Res.string.settings_github),
                    subtitle = stringResource(Res.string.settings_github_subtitle),
                    onClick = { openBrowser("https://github.com/Stos-project/Stos") }
                )
            }
            item(key = "data_source") {
                SettingsItem(
                    icon = Res.drawable.ic_site,
                    title = stringResource(Res.string.settings_data_source),
                    subtitle = stringResource(Res.string.settings_data_source_desc),
                    onClick = { openBrowser("https://stackoverflow.com/help/licensing") }
                )
            }
            item(key = "license") {
                SettingsItem(
                    icon = Res.drawable.ic_link,
                    title = stringResource(Res.string.settings_license),
                    subtitle = stringResource(Res.string.settings_license_subtitle),
                    onClick = { openBrowser("https://creativecommons.org/licenses/by-sa/4.0/") }
                )
            }
            item(key = "disclaimer") {
                Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    text = stringResource(Res.string.settings_disclaimer),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SettingsHeader(modifier : Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.primaryContainer
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(
                        color = MaterialTheme.colorScheme.primary,
                        shape = MaterialShapes.Cookie9Sided.toShape()
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_settings),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Stos",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = stringResource(Res.string.settings_about_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = stringResource(Res.string.settings_version, BuildKonfig.VERSION),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                )
            }
        }
    }
}

@Composable
private fun SettingsSectionTitle(
    text : String,
    modifier : Modifier = Modifier
) {
    Text(
        text = text,
        modifier = modifier.padding(start = 4.dp, top = 4.dp),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
private fun ThemeModeCard(
    themeMode : ThemeMode,
    onThemeModeChange : (ThemeMode) -> Unit,
    modifier : Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(Res.string.settings_theme),
                style = MaterialTheme.typography.titleMedium
            )
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                val modes = ThemeMode.entries
                modes.forEachIndexed { index, mode ->
                    SegmentedButton(
                        selected = themeMode == mode,
                        onClick = { onThemeModeChange(mode) },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = modes.size),
                        label = { Text(stringResource(mode.labelRes)) }
                    )
                }
            }
        }
    }
}

private val ThemeMode.labelRes : StringResource
    get() = when (this) {
        ThemeMode.SYSTEM -> Res.string.settings_theme_system
        ThemeMode.LIGHT -> Res.string.settings_theme_light
        ThemeMode.DARK -> Res.string.settings_theme_dark
    }
