package com.m4ykey.stos.question.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import stos.shared.generated.resources.ic_comment
import stos.shared.generated.resources.no_comments
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.m4ykey.stos.core.paging.PagingAppendState
import com.m4ykey.stos.core.ui.ActionButton
import com.m4ykey.stos.core.ui.AppScaffold
import com.m4ykey.stos.core.ui.ErrorItem
import com.m4ykey.stos.core.ui.FloatingActionArrowUp
import com.m4ykey.stos.core.ui.LoadingItem
import com.m4ykey.stos.question.presentation.components.CommentItem
import org.koin.compose.viewmodel.koinViewModel
import stos.shared.generated.resources.Res
import stos.shared.generated.resources.back
import stos.shared.generated.resources.ic_arrow_back
import androidx.compose.material3.Surface

@Composable
fun QuestionCommentsScreen(
    modifier: Modifier = Modifier,
    onBack : () -> Unit,
    questionId : Int,
    viewModel: QuestionViewModel = koinViewModel (),
    onOwnerClick : (Int) -> Unit,
){
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val showScrollByPosition by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 20
        }
    }
    AppScaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        scrollBehavior = scrollBehavior,
        content = {
            QuestionCommentsContent(
                viewModel = viewModel,
                questionId = questionId,
                listState = listState,
                onOwnerClick = onOwnerClick
            )
        },
        navigation = {
            ActionButton(
                icon = Res.drawable.ic_arrow_back,
                text = Res.string.back,
                onClick = onBack
            )
        },
        floatingActionButton = {
            AnimatedVisibility(
                visible = showScrollByPosition,
                enter = slideInHorizontally { it },
                exit = slideOutHorizontally { it }
            ){
                FloatingActionArrowUp(
                    coroutineScope = coroutineScope,
                    listState = listState
                )
            }
        }
    )
}
@Composable
fun QuestionCommentsContent(
    modifier : Modifier = Modifier,
    viewModel : QuestionViewModel,
    onOwnerClick : (Int) -> Unit,
    listState : LazyListState,
    questionId: Int
){
    LaunchedEffect(questionId){
        viewModel.setQuestionCommentsId(questionId)
    }

    val items = viewModel.getQuestionComments().collectAsLazyPagingItems()

    when (val loadState = items.loadState.refresh){
        is LoadState.Loading -> LoadingItem()
        is LoadState.Error ->{
            ErrorItem(
                message = loadState.error.message ?: "Loading error",
                onRetry = {items.retry()}
            )
        }
        is LoadState.NotLoading ->{
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 10.dp),
                state = listState,
                verticalArrangement = Arrangement.spacedBy(15.dp)
            ){
                items(
                    count = items.itemCount,
                    key = items.itemKey { it.commentId }
                ){ index ->
                    val comment = items[index]

                    comment?.let { item ->
                        CommentItem(
                            onOwnerClick = onOwnerClick,
                            userId = item.owner.userId,
                            userProfile = item.owner.profileImage,
                            displayName = item.owner.displayName,
                            reputation = item.owner.reputation,
                            badgeCounts = item.owner.badgeCounts,
                            text = item.bodyMarkdown,
                            date = item.creationDate.toLong()
                        )
                    }

                }
                item{
                    PagingAppendState(items = items)
                }
            }
        }
    }
}

@Composable
private fun NoCommentCard(modifier : Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            Icon(
                contentDescription = null,
                painter = painterResource(Res.drawable.ic_comment)
            )
            Text(
                text = stringResource(Res.string.no_comments),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )
        }
    }
}