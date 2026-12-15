package com.m4ykey.stos.question.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.m4ykey.stos.core.formats.formatCreationDate
import com.m4ykey.stos.core.formats.formatReputation
import com.m4ykey.stos.question.domain.model.QuestionItem
import com.m4ykey.stos.user.presentation.components.UserCard
import com.m4ykey.text_markdown.TextMarkdown
import org.jetbrains.compose.resources.painterResource
import stos.shared.generated.resources.Res
import stos.shared.generated.resources.ic_arrow_down
import stos.shared.generated.resources.ic_arrow_up
import stos.shared.generated.resources.ic_comment
import stos.shared.generated.resources.ic_view

@Composable
fun QuestionListItem(
    modifier: Modifier = Modifier,
    item: QuestionItem,
    onQuestionClick: (Int) -> Unit,
    onOwnerClick: (Int) -> Unit = {}
) {
    ElevatedCard(
        onClick = { onQuestionClick(item.questionId) },
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOwnerClick(item.owner.userId) },
                verticalAlignment = Alignment.CenterVertically
            ) {
                UserCard(size = 42.dp, profileImage = item.owner.profileImage)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    TextMarkdown(
                        text = item.owner.displayName,
                        fontSize = 14.sp,
                        alignment = Alignment.TopStart
                    )
                    Text(
                        text = formatReputation(item.owner.reputation),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            TextMarkdown(
                alignment = Alignment.TopStart,
                text = item.title,
                fontSize = 18.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
            )

            QuestionInfoRow(
                downVoteCount = item.downVoteCount,
                upVoteCount = item.upVoteCount,
                answerCount = item.answerCount,
                viewCount = item.viewCount
            )

            Text(
                text = formatCreationDate(item.creationDate.toLong()),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun QuestionInfoRow(
    modifier: Modifier = Modifier,
    downVoteCount: Int,
    upVoteCount: Int,
    answerCount: Int,
    viewCount: Int
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        QuestionInfoItem(
            text = getVoteCount(downVoteCount > 1, downVoteCount, upVoteCount).toInt(),
            icon = getArrowPosition(downVoteCount > 1)
        )
        QuestionInfoItem(
            text = answerCount,
            icon = painterResource(Res.drawable.ic_comment)
        )
        QuestionInfoItem(
            text = viewCount,
            icon = painterResource(Res.drawable.ic_view)
        )
    }
}

fun getVoteCount(isDownVote: Boolean, downVoteCount: Int, upVoteCount: Int): String {
    return if (isDownVote) "-$downVoteCount" else "$upVoteCount"
}

@Composable
fun getArrowPosition(isDownVote: Boolean): Painter {
    return if (isDownVote) {
        painterResource(Res.drawable.ic_arrow_down)
    } else {
        painterResource(Res.drawable.ic_arrow_up)
    }
}

@Composable
fun QuestionInfoItem(
    icon: Painter,
    text: Int
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = icon,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                colorFilter = ColorFilter.tint(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    blendMode = BlendMode.SrcIn
                )
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = text.toString(),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
