package com.m4ykey.stos.question.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.m4ykey.stos.core.formats.formatCreationDate
import com.m4ykey.stos.core.formats.formatReputation
import com.m4ykey.stos.core.network.openBrowser
import com.m4ykey.stos.core.paging.PagingAppendState
import com.m4ykey.stos.core.ui.ActionButton
import com.m4ykey.stos.core.ui.AppScaffold
import com.m4ykey.stos.core.ui.ErrorItem
import com.m4ykey.stos.core.ui.FloatingActionArrowUp
import com.m4ykey.stos.core.ui.LoadingItem
import com.m4ykey.stos.question.domain.model.BadgeCounts
import com.m4ykey.stos.question.domain.model.QuestionAnswer
import com.m4ykey.stos.question.domain.model.QuestionDetail
import com.m4ykey.stos.question.presentation.components.AnswerItem
import com.m4ykey.stos.question.presentation.components.QuestionInfoRow
import com.m4ykey.stos.question.presentation.components.TagListWrap
import com.m4ykey.stos.question.presentation.state.QuestionDetailState
import com.m4ykey.stos.user.presentation.components.BadgeCountsRow
import com.m4ykey.stos.user.presentation.components.UserCard
import com.m4ykey.text_markdown.TextMarkdown
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import stos.shared.generated.resources.Res
import stos.shared.generated.resources.answers
import stos.shared.generated.resources.asked
import stos.shared.generated.resources.back
import stos.shared.generated.resources.comments
import stos.shared.generated.resources.ic_arrow_back
import stos.shared.generated.resources.ic_category
import stos.shared.generated.resources.ic_comment
import stos.shared.generated.resources.ic_link
import stos.shared.generated.resources.last_editor
import stos.shared.generated.resources.link
import stos.shared.generated.resources.no_answers
import stos.shared.generated.resources.question
import stos.shared.generated.resources.related_questions

private val WIDE_LAYOUT_BREAKPOINT = 880.dp
private val DESKTOP_MAX_WIDTH = 1400.dp

@Composable
fun QuestionDetailScreen(
    modifier : Modifier = Modifier,
    onBack : () -> Unit,
    onRelatedQuestionsClick : (Int) -> Unit,
    questionId : Int,
    viewModel: QuestionViewModel = koinViewModel(),
    onUserClick: (Int) -> Unit,
    onTagClick : (String) -> Unit,
    onCommentsClick : (Int) -> Unit
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    val state by viewModel.questionDetailState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val answers = viewModel.getQuestionAnswers().collectAsLazyPagingItems()

    val showScrollByPosition by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 3
        }
    }

    LaunchedEffect(questionId) {
        viewModel.getQuestionDetail(questionId)
        viewModel.setAnswersQuestionId(questionId)
    }

    AppScaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        scrollBehavior = scrollBehavior,
        title = stringResource(Res.string.question),
        content = {
            QuestionDetailContent(
                listState = listState,
                state = state,
                answers = answers,
                onRetry = { viewModel.onRetryDetailState(questionId) },
                onUserClick = onUserClick,
                onTagClick = onTagClick
            )
        },
        navigation = {
            ActionButton(
                icon = Res.drawable.ic_arrow_back,
                text = Res.string.back,
                onClick = onBack
            )
        },
        actions = {
            ActionButton(
                icon = Res.drawable.ic_category,
                text = Res.string.related_questions,
                onClick = {
                    state.item?.let { question ->
                        onRelatedQuestionsClick(question.questionId)
                    }
                }
            )
            ActionButton(
                icon = Res.drawable.ic_link,
                text = Res.string.link,
                onClick = {
                    state.item?.let { url ->
                        openBrowser(url.link)
                    }
                }
            )
            ActionButton(
                icon = Res.drawable.ic_comment,
                text = Res.string.comments,
                onClick = {
                    state.item?.let { question ->
                        onCommentsClick(question.questionId)
                    }
                }
            )
        },
        floatingActionButton = {
            AnimatedVisibility(
                visible = showScrollByPosition,
                enter = slideInHorizontally { it },
                exit = slideOutHorizontally { it }
            ) {
                FloatingActionArrowUp(
                    listState = listState,
                    coroutineScope = coroutineScope
                )
            }
        }
    )
}

@Composable
fun QuestionDetailContent(
    state : QuestionDetailState,
    onRetry : () -> Unit,
    listState : LazyListState,
    answers : LazyPagingItems<QuestionAnswer>,
    onUserClick: (Int) -> Unit,
    onTagClick : (String) -> Unit
) {
    val question = state.item

    when {
        state.isLoading && question == null -> {
            LoadingItem()
        }
        state.error != null && question == null -> {
            ErrorItem(message = state.error, onRetry = onRetry)
        }
        question == null -> {
            LoadingItem()
        }
        else -> {
            BoxWithConstraints(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                val isWide = maxWidth >= WIDE_LAYOUT_BREAKPOINT
                val horizontalPadding = if (isWide) 32.dp else 16.dp
                val verticalPadding = if (isWide) 24.dp else 12.dp

                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = DESKTOP_MAX_WIDTH)
                        .fillMaxSize(),
                    state = listState,
                    contentPadding = PaddingValues(
                        horizontal = horizontalPadding,
                        vertical = verticalPadding
                    ),
                    verticalArrangement = Arrangement.spacedBy(if (isWide) 16.dp else 12.dp)
                ) {
                    item(key = "question") {
                        QuestionSection(
                            question = question,
                            onUserClick = onUserClick,
                            onTagClick = onTagClick,
                            titleFontSize = if (isWide) 26.sp else 22.sp
                        )
                    }
                    item(key = "divider") {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                        )
                    }
                    item(key = "answers_header") {
                        AnswersHeader(answerCount = question.answerCount)
                    }
                    answersItems(
                        answers = answers,
                        onUserClick = onUserClick
                    )
                }
            }
        }
    }
}

private fun LazyListScope.answersItems(
    answers : LazyPagingItems<QuestionAnswer>,
    onUserClick : (Int) -> Unit
) {
    when (val refresh = answers.loadState.refresh) {
        is LoadState.Loading -> {
            if (answers.itemCount == 0) {
                item(key = "answers_loading") {
                    AnswersLoading()
                }
            }
        }
        is LoadState.Error -> {
            if (answers.itemCount == 0) {
                item(key = "answers_error") {
                    ErrorItem(
                        onRetry = { answers.retry() },
                        message = refresh.error.message ?: "Loading error"
                    )
                }
            }
        }
        is LoadState.NotLoading -> {
            if (answers.itemCount == 0) {
                item(key = "answers_empty") {
                    NoAnswersCard()
                }
            }
        }
    }

    items(
        count = answers.itemCount,
        key = answers.itemKey { it.answerId }
    ) { index ->
        val answer = answers[index]

        answer?.let { item ->
            AnswerItem(
                answer = item,
                onUserClick = onUserClick
            )
        }
    }

    item(key = "answers_append") {
        PagingAppendState(items = answers)
    }
}

@Composable
private fun QuestionSection(
    question : QuestionDetail,
    onUserClick : (Int) -> Unit,
    onTagClick : (String) -> Unit,
    modifier : Modifier = Modifier,
    titleFontSize : TextUnit = 22.sp
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        TextMarkdown(
            text = question.title,
            alignment = Alignment.TopStart,
            fontSize = titleFontSize,
            fontWeight = FontWeight.SemiBold
        )

        Text(
            text = stringResource(Res.string.asked) + ": " +
                formatCreationDate(question.creationDate.toLong()),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        TextMarkdown(
            alignment = Alignment.TopStart,
            text = question.bodyMarkdown
        )

        if (question.tags.isNotEmpty()) {
            TagListWrap(
                tags = question.tags,
                onTagClick = onTagClick
            )
        }

        QuestionInfoRow(
            downVoteCount = question.downVoteCount,
            upVoteCount = question.upVoteCount,
            answerCount = question.answerCount,
            viewCount = question.viewCount
        )

        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
        )

        DisplayUser(
            profileImage = question.owner.profileImage,
            displayName = question.owner.displayName,
            reputation = question.owner.reputation,
            badgeCounts = question.owner.badgeCounts,
            userId = question.owner.userId,
            onUserClick = onUserClick
        )

        question.lastEditor?.let { editor ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onUserClick(editor.userId) }
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = stringResource(Res.string.last_editor),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = editor.displayName,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun AnswersHeader(
    answerCount : Int,
    modifier : Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(Res.string.answers),
            style = MaterialTheme.typography.titleLarge
        )
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.secondaryContainer
        ) {
            Text(
                text = answerCount.toString(),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AnswersLoading(modifier : Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        ContainedLoadingIndicator()
    }
}

@Composable
private fun NoAnswersCard(modifier : Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_comment),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(28.dp)
            )
            Text(
                text = stringResource(Res.string.no_answers),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun DisplayUser(
    profileImage : String,
    displayName : String,
    reputation : Int,
    badgeCounts: BadgeCounts,
    onUserClick: (Int) -> Unit,
    userId : Int,
    modifier : Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onUserClick(userId) },
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        UserCard(size = 42.dp, profileImage = profileImage)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            TextMarkdown(
                text = displayName,
                alignment = Alignment.TopStart,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = formatReputation(reputation),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                BadgeCountsRow(badgeCounts = badgeCounts)
            }
        }
    }
}
