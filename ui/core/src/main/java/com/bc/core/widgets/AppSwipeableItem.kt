package com.bc.core.widgets

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoveDown
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.bc.core.theme.AppTheme.colors
import kotlin.math.roundToInt

enum class SwipeItemType {
    Favorite,
    Delete,
    Move
}
@Composable
fun SwipeableBookItem(
    modifier: Modifier = Modifier,
    bookId: String,
    isFavorite: Boolean = false,
    startAction: SwipeItemType? = null,
    endAction: SwipeItemType? = null,
    onStartAction: () -> Unit = {},
    onEndAction: () -> Unit = {},
    content: @Composable (Modifier) -> Unit,
) {
    val actionWidth = 80.dp
    val actionWidthPx = with(LocalDensity.current) { actionWidth.toPx() }

    val minOffset = if (endAction != null) -actionWidthPx else 0f
    val maxOffset = if (startAction != null) actionWidthPx else 0f

    var dragOffset by remember(bookId) { mutableFloatStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }

    val animatedOffset by animateFloatAsState(
        targetValue = dragOffset,
        animationSpec = if (isDragging) snap() else spring(),
        label = "bookSwipeOffset",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)),
    ) {
        Box(modifier = Modifier.matchParentSize()) {
            if (startAction != null && animatedOffset > 0.5f) {
                SwipeActionButton(
                    type = startAction,
                    isFavorite = isFavorite,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .width(actionWidth)
                        .fillMaxHeight(),
                    onClick = {
                        onStartAction()
                        dragOffset = 0f
                    },
                )
            }
            if (endAction != null && animatedOffset < -0.5f) {
                SwipeActionButton(
                    type = endAction,
                    isFavorite = isFavorite,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .width(actionWidth)
                        .fillMaxHeight(),
                    onClick = {
                        onEndAction()
                        dragOffset = 0f
                    },
                )
            }
        }

        content(
            Modifier
                .fillMaxWidth()
                .zIndex(1f)
                .offset { IntOffset(x = animatedOffset.roundToInt(), y = 0) }
                .pointerInput(bookId, minOffset, maxOffset) {
                    detectHorizontalDragGestures(
                        onDragStart = { isDragging = true },
                        onHorizontalDrag = { change, dragAmount ->
                            dragOffset = (dragOffset + dragAmount).coerceIn(minOffset, maxOffset)
                            change.consume()
                        },
                        onDragEnd = {
                            isDragging = false
                            dragOffset = when {
                                dragOffset > actionWidthPx / 2 -> maxOffset    // snap open to the start action
                                dragOffset < -actionWidthPx / 2 -> minOffset   // snap open to the end action
                                else -> 0f                                     // snap closed
                            }
                        },
                        onDragCancel = {
                            isDragging = false
                            dragOffset = 0f
                        },
                    )
                },
        )
    }
}

@Composable
private fun SwipeActionButton(
    modifier: Modifier = Modifier,
    type: SwipeItemType,
    isFavorite: Boolean = false,
    onClick: () -> Unit,
) {
    val icon = when (type) {
        SwipeItemType.Favorite -> {
            if (isFavorite) Icons.Filled.Favorite
            else Icons.Outlined.FavoriteBorder
        }

        SwipeItemType.Delete -> Icons.Default.Delete
        SwipeItemType.Move -> Icons.Default.MoveDown
    }

    val contentColor = when (type) {
        SwipeItemType.Favorite -> {
            if (isFavorite) Color(0xFFAD3659)
            else Color.White
        }

        SwipeItemType.Delete -> Color.White
        SwipeItemType.Move -> Color.White
    }

    val backgroundColor = when (type) {
        SwipeItemType.Favorite -> {
            if (isFavorite) colors.surface
            else colors.primary
        }

        SwipeItemType.Delete -> Color(0xFFBA1A1A)
        SwipeItemType.Move -> colors.primary
    }

    val contentDescription = when (type) {
        SwipeItemType.Favorite -> {
            if (isFavorite) "Unpin book" else "Pin book"
        }

        SwipeItemType.Delete -> "Delete book"
        SwipeItemType.Move -> "Move book to shelf"
    }

    Surface(
        modifier = modifier.clickable(onClick = onClick),
        color = backgroundColor,
        contentColor = contentColor,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}