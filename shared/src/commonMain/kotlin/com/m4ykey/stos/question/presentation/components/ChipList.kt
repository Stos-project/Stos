package com.m4ykey.stos.question.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.m4ykey.stos.core.model.SortOption
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import stos.shared.generated.resources.Res
import stos.shared.generated.resources.ic_check

@Composable
fun ChipItem(
    title : String,
    selected : Boolean,
    onSelect : (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    FilterChip(
        leadingIcon = {
            AnimatedVisibility(
                visible = selected,
                enter = expandHorizontally(
                    expandFrom = Alignment.Start,
                    animationSpec = tween(220, easing = FastOutSlowInEasing)
                ) + slideInHorizontally(
                    initialOffsetX = { -it },
                    animationSpec = tween(220, easing = FastOutSlowInEasing)
                ),
                exit = shrinkHorizontally(
                    shrinkTowards = Alignment.Start,
                    animationSpec = tween(180, easing = FastOutSlowInEasing)
                ) + slideOutHorizontally(
                    targetOffsetX = { -it },
                    animationSpec = tween(180, easing = FastOutSlowInEasing)
                )
            ) {
                Icon(
                    modifier = Modifier.size(16.dp),
                    contentDescription = null,
                    painter = painterResource(Res.drawable.ic_check)
                )
            }
        },
        modifier = modifier.wrapContentWidth(),
        selected = selected,
        onClick = { onSelect(!selected) },
        label = {
            Text(
                text = title,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            )
        }
    )
}

@Composable
fun <T: SortOption> ChipList(
    modifier : Modifier = Modifier,
    selectedChip : T,
    onChipSelected : (T) -> Unit,
    availableSorts : List<T>
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(availableSorts) { key ->
            ChipItem(
                title = stringResource(key.labelRes),
                selected = selectedChip == key,
                onSelect = { onChipSelected(key) },
                modifier = Modifier
            )
        }
    }
}
