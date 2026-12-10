package com.m4ykey.stos.question.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.m4ykey.stos.core.network.openBrowser
import com.m4ykey.stos.core.paging.PagingAppendState
import com.m4ykey.stos.core.ui.ActionButton
import com.m4ykey.stos.core.ui.AppScaffold
import com.m4ykey.stos.core.ui.ErrorItem
import com.m4ykey.stos.core.ui.FloatingActionArrowUp
import com.m4ykey.stos.core.ui.LoadingItem
import com.m4ykey.stos.question.domain.model.DrawerItem
import com.m4ykey.stos.question.domain.model.QuestionSort
import com.m4ykey.stos.question.presentation.components.ChipList
import com.m4ykey.stos.question.presentation.components.QuestionListItem
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import stos.shared.generated.resources.Res
import stos.shared.generated.resources.cancel
import stos.shared.generated.resources.ic_account
import stos.shared.generated.resources.ic_menu
import stos.shared.generated.resources.ic_search
import stos.shared.generated.resources.ic_settings
import stos.shared.generated.resources.ic_site
import stos.shared.generated.resources.login_to_account
import stos.shared.generated.resources.menu
import stos.shared.generated.resources.next
import stos.shared.generated.resources.search
import stos.shared.generated.resources.settings
import stos.shared.generated.resources.site

@Composable
fun QuestionHomeScreen(
    modifier : Modifier = Modifier,
    onSearchClick : () -> Unit,
    viewModel: QuestionViewModel = koinViewModel(),
    onQuestionClick: (Int) -> Unit,
    onOwnerClick: (Int) -> Unit,
    onSiteClick : () -> Unit,
    onSettingsClick : () -> Unit
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    val siteName by viewModel.siteName.collectAsStateWithLifecycle()

    val showScrollByPosition by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 20
        }
    }

    var isDialogVisible by remember { mutableStateOf(false) }

    val items = listOf(
        DrawerItem(
            onClick = { onSiteClick() },
            title = Res.string.site,
            icon = Res.drawable.ic_site
        ),
        DrawerItem(
            onClick = { onSettingsClick() },
            title = Res.string.settings,
            icon = Res.drawable.ic_settings
        )
    )

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    var selectedItemIndex by rememberSaveable { mutableIntStateOf(-1) }

    ModalNavigationDrawer(
        drawerContent = {
            ModalDrawerSheet(modifier = Modifier.width(300.dp)) {
                Spacer(modifier = Modifier.height(16.dp))
                items.forEachIndexed { index, item ->
                    NavigationDrawerItem(
                        label = { Text(text = stringResource(item.title)) },
                        selected = index == selectedItemIndex,
                        onClick = {
                            coroutineScope.launch {
                                drawerState.close()
                                selectedItemIndex = -1
                            }
                            item.onClick()
                        },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
                        icon = {
                            Icon(
                                painter = painterResource(item.icon),
                                contentDescription = stringResource(item.title)
                            )
                        }
                    )
                }
            }
        },
        drawerState = drawerState
    ) {
        AppScaffold(
            modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            scrollBehavior = scrollBehavior,
            floatingActionButton = {
                AnimatedVisibility(
                    visible = showScrollByPosition,
                    enter = slideInHorizontally { it },
                    exit = slideOutHorizontally { it }
                ) {
                    FloatingActionArrowUp(
                        coroutineScope = coroutineScope,
                        listState = listState
                    )
                }
            },
            actions = {
                ActionButton(
                    onClick = onSearchClick,
                    icon = Res.drawable.ic_search,
                    text = Res.string.search
                )
                ActionButton(
                    onClick = { isDialogVisible = !isDialogVisible },
                    text = Res.string.login_to_account,
                    icon = Res.drawable.ic_account
                )
            },
            content = {
                QuestionContent(
                    viewModel = viewModel,
                    onQuestionClick = onQuestionClick,
                    onOwnerClick = onOwnerClick,
                    listState = listState
                )
            },
            navigation = {
                ActionButton(
                    icon = Res.drawable.ic_menu,
                    text = Res.string.menu,
                    onClick = {
                        coroutineScope.launch {
                            drawerState.open()
                        }
                    }
                )
            },
            title = siteName
        )
    }

    InfoDialog(
        isVisible = isDialogVisible,
        link = "",
        onDismiss = { isDialogVisible = false },
        title = "",
        message = ""
    )
}

@Composable
fun InfoDialog(
    modifier : Modifier = Modifier,
    isVisible : Boolean,
    link : String,
    title : String,
    message : String,
    onDismiss : () -> Unit
) {
    Box(modifier = modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = isVisible,
            enter = fadeIn() + scaleIn(initialScale = 0.92f),
            exit = fadeOut() + scaleOut(targetScale = 0.92f),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Surface(
                tonalElevation = 6.dp,
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        style = MaterialTheme.typography.titleMedium,
                        text = title
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text(text = stringResource(Res.string.cancel))
                        }
                        TextButton(onClick = { openBrowser(link) }) {
                            Text(text = stringResource(Res.string.next))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuestionContent(
    modifier: Modifier = Modifier,
    viewModel: QuestionViewModel,
    onOwnerClick : (Int) -> Unit,
    onQuestionClick : (Int) -> Unit,
    listState : LazyListState
) {
    val items = viewModel.getQuestions().collectAsLazyPagingItems()
    val viewState by viewModel.questionState.collectAsStateWithLifecycle()
    val sort = viewState.sort

    var shouldScrollAfterRefresh by remember { mutableStateOf(false) }

    LaunchedEffect(items.loadState.refresh) {
        if (shouldScrollAfterRefresh && items.loadState.refresh is LoadState.NotLoading) {
            shouldScrollAfterRefresh = false
            listState.animateScrollToItem(0)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Row(modifier = Modifier.fillMaxWidth()) {
            ChipList(
                modifier = Modifier.fillMaxWidth(),
                availableSorts = QuestionSort.entries,
                selectedChip = sort,
                onChipSelected = { selectedSort ->
                    shouldScrollAfterRefresh = true
                    viewModel.updateSort(selectedSort)
                }
            )
        }
        Spacer(modifier = Modifier.height(10.dp))

        when (val loadState = items.loadState.refresh) {
            is LoadState.Loading -> LoadingItem()
            is LoadState.Error -> {
                ErrorItem(
                    message = loadState.error.message ?: "Loading error",
                    onRetry = { items.retry() }
                )
            }
            is LoadState.NotLoading -> {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    state = listState,
                    verticalArrangement = Arrangement.spacedBy(15.dp)
                ) {
                    items(
                        count = items.itemCount,
                        key = items.itemKey { it.questionId }
                    ) { index ->
                        val question = items[index]

                        question?.let { item ->
                            QuestionListItem(
                                onOwnerClick = onOwnerClick,
                                onQuestionClick = onQuestionClick,
                                item = item
                            )
                        }
                    }

                    item {
                        PagingAppendState(items = items)
                    }
                }
            }
        }
    }
}