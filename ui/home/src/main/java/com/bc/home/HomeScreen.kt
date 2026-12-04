package com.bc.home

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.bc.core.theme.AppTheme
import com.bc.core.theme.AppTheme.colors
import com.bc.core.theme.DMSerifDisplay
import com.bc.core.widgets.AppActionButton
import com.bc.core.widgets.AppAddBookCard
import com.bc.core.widgets.AppCircularLoadingIndicator
import com.bc.core.widgets.ButtonStyle
import com.bc.core.widgets.SwipeItemType
import com.bc.core.widgets.SwipeableBookItem
import com.bc.core.widgets.displayName
import com.bc.model.repository.BookData
import java.io.File
import kotlin.math.roundToInt


@Composable
fun HomeScreen(
    uiState: HomeUIState,
    onAction: (HomeUIAction) -> Unit,
) {
    if (uiState.isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            AppCircularLoadingIndicator()
        }
    } else {

        if (uiState.isShelfPickerVisible) {
            ShelfPickerSheet(
                books = uiState.booksToRead,
                isStarting = uiState.isStartingBook,
                onAction = onAction,
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize(),
            contentPadding = PaddingValues(
                start = AppTheme.dimensions.paddingBig,
                end = AppTheme.dimensions.paddingBig,
                top = AppTheme.dimensions.paddingBig,
                bottom = 120.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Your current chapter",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = DMSerifDisplay,
                        )
                    )
                }
            }
            item {
                if (uiState.bookInProgress == null) {
                    AppAddBookCard(
                        onClick = {
                            onAction(HomeUIAction.OnAddBookInProgress)
                        },
                        icon = Icons.Default.AutoStories,
                        label = "Your next chapter starts here.",
                        description = "Add what you’re reading now.",
                        buttonText = "Add your first book",
                        secondButtonText = if (uiState.booksToRead.isEmpty()) null else "Add a book from shelf",
                        secondOnClick = {
                            onAction(HomeUIAction.OnPickFromShelf)
                        }
                    )
                } else {
                    SwipeableBookItem(
                        bookId = uiState.bookInProgress.id,
                        startAction = SwipeItemType.Move,
                        onStartAction = {
                            onAction(HomeUIAction.OnMoveToShelf(uiState.bookInProgress))
                        }
                    ) { itemModifier ->
                        BookInProgressItem(
                            modifier = itemModifier,
                            book = uiState.bookInProgress,
                            onUpdateProgress = {
                                onAction(HomeUIAction.OnCurrentPageChanged(it))
                            },
                            onFinishBook = {
                                onAction(HomeUIAction.OnFinishBookInProgress(uiState.bookInProgress.id))
                            }
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.Top,
                    ) {
                        Text(
                            text = "Your to-read shelf",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = DMSerifDisplay,
                            )
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        if (uiState.booksToRead.isNotEmpty()) {
                            Text(
                                text = uiState.booksToRead.size.toString(),
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.secondary,
                            )
                        }
                    }

                    if (uiState.booksToRead.isNotEmpty()) {
                        Spacer(modifier = Modifier.weight(1f))

                        TextButton(
                            onClick = {
                                onAction(HomeUIAction.OnViewAllBooks)
                            },
                            contentPadding = PaddingValues(0.dp),
                        ) {
                            Text(
                                text = "View all",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.primary,
                            )

                            Spacer(modifier = Modifier.width(4.dp))

                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "View all books",
                                tint = colors.primary,
                            )
                        }
                    }
                }
            }

            if (uiState.booksToRead.isEmpty()) {
                item {
                    AppAddBookCard(
                        onClick = {
                            onAction(HomeUIAction.OnAddBookToRead)
                        },
                        icon = Icons.AutoMirrored.Default.MenuBook,
                        label = "Add a future book.",
                        description = "Find your next chapter.",
                        buttonText = "Add book to read"
                    )
                }
            } else {
                items(
                    items = uiState.booksToRead.take(3),
                    key = { it.id },
                ) { book ->
                    SwipeableBookItem(
                        bookId = book.id,
                        startAction = SwipeItemType.Delete,
                        onStartAction = {
                            onAction(HomeUIAction.OnDeleteBookToRead(book))
                        }
                    ) { cardModifier ->
                        BookToReadUIItem(
                            modifier = cardModifier,
                            book = book,
                            onClick = {
                                // No action needed
                            },
                        )
                    }
                }

                item {
                    AppActionButton(
                        modifier = Modifier.fillMaxWidth(),
                        text = "Add a future book",
                        icon = Icons.Default.Add,
                        onClick = {
                            onAction(HomeUIAction.OnAddBookToRead)
                        },
                        style = ButtonStyle.White,
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "A few pages. A little more room for yourself.",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.secondary,
                    )
                }
            }
        }
    }
}


@Composable
private fun BookInProgressItem(
    book: BookData,
    modifier: Modifier = Modifier,
    onUpdateProgress: (Long) -> Unit,
    onFinishBook: () -> Unit,
) {
    val currentPage = book.currentPage ?: 0L
    val totalPages = book.totalPages ?: 0L

    val sliderState = rememberSliderState(
        value = currentPage.toFloat(),
        trackRange = 0f..totalPages.toFloat().coerceAtLeast(1f),
    )

    LaunchedEffect(book.id, currentPage) {
        sliderState.value = currentPage.toFloat()
    }

    val progress = if (totalPages > 0) {
        (sliderState.value / totalPages).coerceIn(0f, 1f)
    } else {
        0f
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(colors.surfaceVariant)
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            )
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (book.coverPath.isNullOrEmpty()) {
                Icon(
                    modifier = Modifier.size(
                        width = 116.dp,
                        height = 164.dp,
                    ), imageVector = Icons.Default.Book, contentDescription = null
                )
            } else {
                BookCover(
                    book = book,
                    modifier = Modifier.size(
                        width = 116.dp,
                        height = 164.dp,
                    ),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = stringResource(R.string.reading_now).uppercase(),
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.primary,
                    fontWeight = FontWeight.SemiBold,
                )

                Text(
                    text = book.title,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = FontFamily.Serif,
                    ),
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                Text(
                    text = book.author,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Text(
                    text = book.genre?.displayName() ?: "",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(
                        R.string.reading_progress_pages,
                        sliderState.value.roundToInt(),
                        totalPages,
                    ),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary,
                )

                Text(
                    text = "${(progress * 100).roundToInt()}%",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold,
                )
            }

            Slider(
                state = sliderState,
                enabled = totalPages > 0,
                onValueChange = { value ->
                    sliderState.value = value
                },
                onValueChangeFinished = {
                    onUpdateProgress(sliderState.value.roundToInt().toLong())
                },
                colors = SliderDefaults.colors(
                    thumbColor = colors.primary,
                    activeTrackColor = colors.primary,
                    inactiveTrackColor = colors.border,
                    activeTickColor = colors.surface,
                    inactiveTickColor = colors.border,
                ),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
        ) {
            AppActionButton(
                text = stringResource(R.string.finish_book),
                icon = Icons.Default.Check,
                onClick = { onFinishBook() },
                modifier = Modifier.weight(1f),
                style = ButtonStyle.Surface,
            )
        }
    }
}

@Composable
fun BookToReadUIItem(
    book: BookData,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable {
                onClick()
            }
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (book.coverPath.isNullOrEmpty()) {
            Icon(
                modifier = Modifier.size(
                    width = 64.dp,
                    height = 98.dp,
                ), imageVector = Icons.Default.Book, contentDescription = null
            )
        } else {
            BookCover(
                book = book,
                modifier = Modifier.size(
                    width = 64.dp,
                    height = 98.dp,
                ),
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text(
                text = book.title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Clip,
            )

            Text(
                text = book.author,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Clip,
            )

            if (book.genre != null) {
                Text(
                    text = book.genre?.displayName() ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Clip,
                )
            }
        }

        Text(
            text = "${book.totalPages.toString()} pages",
            style = MaterialTheme.typography.bodyLarge,
            color = colors.textPrimary,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Clip,
        )
    }
}

@Composable
private fun BookCover(
    book: BookData,
    modifier: Modifier = Modifier,
) {
    AsyncImage(
        model = book.coverPath?.takeIf { it.isNotBlank() },
        contentDescription = "${book.coverPath} cover",
        modifier = modifier
            .clip(RoundedCornerShape(5.dp)),
        contentScale = ContentScale.Crop,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShelfPickerSheet(
    books: List<BookData>,
    isStarting: Boolean,
    onAction: (HomeUIAction) -> Unit,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )

    ModalBottomSheet(
        onDismissRequest = { onAction(HomeUIAction.OnDismissShelfPicker) },
        sheetState = sheetState,
        containerColor = colors.surface
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                Text(
                    text = "What are you starting?",
                    style = MaterialTheme.typography.headlineSmall.copy(fontFamily = DMSerifDisplay),
                )
            }
            if (isStarting) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }

            if (books.isEmpty()) {
                item { Text("Your shelf is empty.") }
            } else {
                items(books, key = { it.id }) { book ->
                    ShelfBookRow(
                        book = book,
                        enabled = !isStarting,
                        onClick = { onAction(HomeUIAction.OnStartBookFromShelf(book.id)) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ShelfBookRow(book: BookData, enabled: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AsyncImage(
            model = book.coverPath?.let { File(it) },
            contentDescription = book.title,
            modifier = Modifier
                .size(width = 56.dp, height = 84.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentScale = ContentScale.Crop,
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                book.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                book.author,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.secondary
            )
            book.totalPages?.takeIf { it > 0 }?.let {
                Text("$it pages", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Preview
@Composable
fun ReadingActionButtonPreview() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AppActionButton(
            text = stringResource(R.string.update_progress),
            icon = Icons.AutoMirrored.Outlined.MenuBook,
            onClick = { },
            modifier = Modifier.weight(1f),
            style = ButtonStyle.Primary,
        )

        AppActionButton(
            text = stringResource(R.string.finish_book),
            icon = Icons.Default.Check,
            onClick = { },
            modifier = Modifier.weight(1f),
            style = ButtonStyle.Primary,
        )

    }
}