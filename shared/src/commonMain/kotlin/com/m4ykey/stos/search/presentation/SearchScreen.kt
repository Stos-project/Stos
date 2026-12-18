package com.m4ykey.stos.search.presentation

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.m4ykey.stos.core.ui.ActionButton
import com.m4ykey.stos.core.ui.AppScaffold
import com.m4ykey.stos.core.ui.ErrorItem
import com.m4ykey.stos.search.presentation.state.TagsState
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import stos.shared.generated.resources.Res
import stos.shared.generated.resources.all_tags
import stos.shared.generated.resources.back
import stos.shared.generated.resources.collapse_tags
import stos.shared.generated.resources.filter_tags
import stos.shared.generated.resources.ic_arrow_back
import stos.shared.generated.resources.ic_close
import stos.shared.generated.resources.ic_search
import stos.shared.generated.resources.no_tags
import stos.shared.generated.resources.search
import stos.shared.generated.resources.tags

private const val COLLAPSED_TAG_COUNT = 12

@Composable
fun SearchScreen(
    onBack : () -> Unit,
    onSearch : (String) -> Unit,
    onTagClick : (String) -> Unit,
    viewModel : SearchViewModel = koinViewModel()
) {
    var value by rememberSaveable { mutableStateOf("") }

    AppScaffold(
        title = stringResource(Res.string.search),
        navigation = {
            ActionButton(
                onClick = onBack,
                icon = Res.drawable.ic_arrow_back,
                text = Res.string.back
            )
        },
        content = {
            SearchScreenContent(
                value = value,
                onValueChange = { value = it },
                onSearch = {
                    if (value.isNotBlank()) onSearch(value.trim())
                },
                onTagClick = onTagClick,
                viewModel = viewModel
            )
        }
    )
}

@Composable
fun SearchScreenContent(
    value : String,
    onValueChange : (String) -> Unit,
    onSearch : () -> Unit,
    onTagClick : (String) -> Unit,
    viewModel : SearchViewModel
) {
    val tagsState by viewModel.tagsState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SearchText(
                value = value,
                onValueChange = onValueChange,
                onSearch = onSearch
            )
        }
        item {
            TagsSection(
                state = tagsState,
                onRetry = viewModel::retryTags,
                onTagClick = onTagClick
            )
        }
    }
}

@Composable
fun TagsSection(
    state : TagsState,
    onRetry : () -> Unit,
    onTagClick : (String) -> Unit,
    modifier : Modifier = Modifier
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    var filter by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(Res.string.tags),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium
            )
            if (state is TagsState.Success && state.tags.size > COLLAPSED_TAG_COUNT) {
                TextButton(onClick = {
                    expanded = !expanded
                    if (!expanded) filter = ""
                }) {
                    Text(
                        stringResource(
                            if (expanded) Res.string.collapse_tags
                            else Res.string.all_tags
                        )
                    )
                }
            }
        }

        when (state) {
            is TagsState.Loading -> {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                )
            }

            is TagsState.Error -> {
                ErrorItem(
                    message = state.message,
                    onRetry = onRetry
                )
            }

            is TagsState.Success -> {
                if (expanded) {
                    OutlinedTextField(
                        value = filter,
                        onValueChange = { filter = it },
                        singleLine = true,
                        shape = RoundedCornerShape(28.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent
                        ),
                        placeholder = { Text(stringResource(Res.string.filter_tags)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    )
                }

                val visible = when {
                    !expanded -> state.tags.take(COLLAPSED_TAG_COUNT)
                    filter.isBlank() -> state.tags
                    else -> state.tags.filter { it.name.contains(filter.trim(), ignoreCase = true) }
                }

                if (visible.isEmpty()) {
                    Text(
                        text = stringResource(Res.string.no_tags),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        visible.forEach { tag ->
                            AssistChip(
                                onClick = { onTagClick(tag.name) },
                                label = { Text(tag.name) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SearchText(
    modifier : Modifier = Modifier,
    onSearch : () -> Unit,
    value : String,
    onValueChange : (String) -> Unit
) {
    val keyboardController = LocalSoftwareKeyboardController.current

    OutlinedTextField(
        modifier = modifier.fillMaxWidth(),
        value = value,
        onValueChange = onValueChange,
        shape = RoundedCornerShape(28.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            focusedBorderColor = MaterialTheme.colorScheme.onPrimary,
            unfocusedBorderColor = Color.Transparent,
            focusedLeadingIconColor = MaterialTheme.colorScheme.primary,
            unfocusedLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        leadingIcon = {
            Icon(
                contentDescription = null,
                painter = painterResource(Res.drawable.ic_search),
                modifier = Modifier.size(24.dp)
            )
        },
        singleLine = true,
        trailingIcon = {
            if (value.isNotEmpty()) {
                IconButton(onClick = { onValueChange("") }) {
                    Icon(
                        contentDescription = null,
                        painter = painterResource(Res.drawable.ic_close)
                    )
                }
            }
        },
        keyboardActions = KeyboardActions(
            onSearch = {
                keyboardController?.hide()
                onSearch()
            }
        ),
        keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Search),
        placeholder = { Text(stringResource(Res.string.search) + "...") }
    )
}
