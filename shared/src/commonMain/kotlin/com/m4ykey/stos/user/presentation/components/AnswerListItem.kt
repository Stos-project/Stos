package com.m4ykey.stos.user.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.m4ykey.stos.core.formats.formatCreationDate
import com.m4ykey.stos.core.formats.formatReputation
import com.m4ykey.stos.user.domain.model.AnswerItem
import com.m4ykey.text_markdown.TextMarkdown

@Composable
fun AnswerListItem(
    modifier : Modifier = Modifier,
    item : AnswerItem,
    onQuestionClick : (Int) -> Unit
) {
    ElevatedCard(
        shape = MaterialTheme.shapes.extraLarge,
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp),
        onClick = { onQuestionClick(item.questionId) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                UserCard(profileImage = item.owner.profileImage, size = 42.dp)
                Spacer(modifier = modifier.width(12.dp))
                Column(modifier = Modifier.fillMaxWidth()) {
                    TextMarkdown(
                        text = item.owner.displayName,
                        fontSize = 14.sp,
                        alignment = Alignment.TopStart
                    )
                    Text(
                        text = formatReputation(item.owner.reputation),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
            TextMarkdown(
                alignment = Alignment.TopStart,
                text = item.title,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = formatCreationDate(item.creationDate.toLong()),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}
