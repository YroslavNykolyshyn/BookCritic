package com.bc.core.widgets

import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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

enum class SwipeItemType {
    Favorite,
    Delete,
}
@Composable
fun SwipeableBookItem(
    modifier: Modifier = Modifier,
    bookId: String,
    isFavorite: Boolean = false,
    type: SwipeItemType,
    onAction: () -> Unit,
    content: @Composable (Modifier) -> Unit,
) {
    val actionWidth = 80.dp
    val density = LocalDensity.current
    val actionWidthPx = with(density) { actionWidth.toPx() }

    var dragOffset by remember(bookId) {
        mutableFloatStateOf(0f)
    }

    val animatedOffset by animateDpAsState(
        targetValue = with(density) { dragOffset.toDp() },
        animationSpec = spring(),
        label = "bookSwipeOffset",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)),
    ) {
        Box(modifier = Modifier.matchParentSize()) {
            if (dragOffset > 0f) {
                SwipeActionButton(
                    type = type,
                    isFavorite = isFavorite,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .width(actionWidth)
                        .fillMaxHeight(),
                    onClick = {
                        onAction()
                        dragOffset = 0f
                    },
                )
            }
        }

        content(
            Modifier
                .fillMaxWidth()
                .zIndex(1f)
                .offset {
                    IntOffset(
                        x = animatedOffset.roundToPx(),
                        y = 0,
                    )
                }
                .pointerInput(bookId, actionWidthPx) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { change, dragAmount ->
                            dragOffset = (dragOffset + dragAmount)
                                .coerceIn(0f, actionWidthPx)

                            change.consume()
                        },
                        onDragEnd = {
                            dragOffset = if (dragOffset > actionWidthPx / 2) {
                                actionWidthPx
                            } else {
                                0f
                            }
                        },
                        onDragCancel = {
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
    }

    val contentColor = when (type) {
        SwipeItemType.Favorite -> {
            if (isFavorite) Color(0xFFAD3659)
            else Color.White
        }

        SwipeItemType.Delete -> Color.White
    }

    val backgroundColor = when (type) {
        SwipeItemType.Favorite -> {
            if (isFavorite) colors.surface
            else colors.primary
        }

        SwipeItemType.Delete -> Color(0xFFBA1A1A)
    }

    val contentDescription = when (type) {
        SwipeItemType.Favorite -> {
            if (isFavorite) "Unpin book" else "Pin book"
        }

        SwipeItemType.Delete -> "Delete book"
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