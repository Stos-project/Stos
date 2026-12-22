package com.m4ykey.stos.question.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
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
import stos.shared.generated.resources.ic_menu
import stos.shared.generated.resources.ic_search
import stos.shared.generated.resources.ic_settings
import stos.shared.generated.resources.ic_site
import stos.shared.generated.resources.menu
import stos.shared.generated.resources.questions
import stos.shared.generated.resources.search
import stos.shared.generated.resources.settings
import stos.shared.generated.resources.site
import androidx.compose.material3.toShape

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
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = MaterialTheme.shapes.extraLarge,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp)) {
                        Text(
                            text = stringResource(Res.string.questions),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = siteName,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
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

    Box(modifier = modifier.fillMaxSize()) {
        QuestionBackground(modifier = Modifier.fillMaxSize())

        Column(modifier = Modifier.fillMaxSize()) {
            ChipList(
                modifier = Modifier.fillMaxWidth(),
                availableSorts = QuestionSort.entries,
                selectedChip = sort,
                onChipSelected = { selectedSort ->
                    shouldScrollAfterRefresh = true
                    viewModel.updateSort(selectedSort)
                }
            )

            Spacer(modifier = Modifier.height(4.dp))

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
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        state = listState,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            count = items.itemCount,
                            key = items.itemKey { it.questionId }
                        ) { index ->
                            val question = items[index]

                            question?.let { item ->
                                AnimatedVisibility(
                                    visible = true,
                                    enter = fadeIn(animationSpec = tween(260)) +
                                        scaleIn(initialScale = 0.96f, animationSpec = tween(320))
                                ) {
                                    QuestionListItem(
                                        onOwnerClick = onOwnerClick,
                                        onQuestionClick = onQuestionClick,
                                        item = item
                                    )
                                }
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
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun QuestionBackground(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme

    Box(modifier = modifier) {
        FloatingQuestionShape(
            shape = MaterialShapes.Flower.toShape(),
            color = colors.primaryContainer,
            alpha = 0.34f,
            size = 190.dp,
            rotationMillis = 58_000,
            breathMillis = 10_000,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 64.dp, y = (-48).dp)
        )

        FloatingQuestionShape(
            shape = MaterialShapes.Clover4Leaf.toShape(),
            color = colors.tertiaryContainer,
            alpha = 0.3f,
            size = 210.dp,
            rotationMillis = 70_000,
            breathMillis = 12_000,
            clockwise = false,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = (-80).dp, y = 56.dp)
        )

        FloatingQuestionShape(
            shape = MaterialShapes.Sunny.toShape(),
            color = colors.secondary,
            alpha = 0.12f,
            size = 68.dp,
            rotationMillis = 40_000,
            breathMillis = 8_000,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = 28.dp, y = (-120).dp)
        )
    }
}

@Composable
private fun FloatingQuestionShape(
    shape: Shape,
    color: Color,
    alpha: Float,
    size: androidx.compose.ui.unit.Dp,
    rotationMillis: Int,
    breathMillis: Int,
    modifier: Modifier = Modifier,
    clockwise: Boolean = true
) {
    val transition = rememberInfiniteTransition(label = "question-background-shape")
    val rotation = transition.animateFloat(
        initialValue = 0f,
        targetValue = if (clockwise) 360f else -360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = rotationMillis, easing = LinearEasing)
        ),
        label = "question-shape-rotation"
    )
    val scale = transition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = breathMillis, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "question-shape-breath"
    )

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                rotationZ = rotation.value
                scaleX = scale.value
                scaleY = scale.value
            }
            .background(color = color.copy(alpha = alpha), shape = shape)
    )
}
