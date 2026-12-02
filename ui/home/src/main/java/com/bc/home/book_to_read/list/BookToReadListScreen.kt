package com.bc.home.book_to_read.list

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.bc.core.theme.AppTheme
import com.bc.core.theme.DMSerifDisplay
import com.bc.core.widgets.AppTopBar
import com.bc.core.widgets.SwipeItemType
import com.bc.core.widgets.SwipeableBookItem
import com.bc.home.BookToReadUIItem
import com.bc.home.ReadingActionButton
import com.bc.model.repository.RecommendedBook

@Composable
fun BookToReadListScreen(
    state: BookToReadListUiState,
    onAction: (BookToReadListUIAction) -> Unit,
) {
    Scaffold(
        topBar = {
            AppTopBar(
                title = "Your to read shelf", onAction = {
                    onAction(BookToReadListUIAction.OnBackClicked)
                })
        }) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = AppTheme.dimensions.paddingBig)
        ) {
            items(
                items = state.books,
                key = { it.id },
            ) { book ->
                SwipeableBookItem(
                    bookId = book.id, type = SwipeItemType.Delete, onAction = {
                        onAction(BookToReadListUIAction.OnDeleteBookToRead(book))
                    }) { cardModifier ->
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
                Spacer(modifier = Modifier.height(4.dp))

                ReadingActionButton(
                    modifier = Modifier.fillMaxWidth(),
                    text = "Add a future book",
                    icon = Icons.Default.Add,
                    onClick = {
                        onAction(BookToReadListUIAction.OnAddBookToRead)
                    },
                    primary = true,
                )
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))

                ReadingActionButton(
                    modifier = Modifier.fillMaxWidth(),
                    text = "Add a recommendation future book",
                    icon = Icons.Default.Add,
                    onClick = {
                        onAction(BookToReadListUIAction.OnAddRecommendationBook)
                    },
                    primary = true,
                )
            }

            item {
                if (state.recommendation.isVisible) {
                    RecommendationSheet(state = state.recommendation, onAction = onAction)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecommendationSheet(
    state: RecommendationUIState,
    onAction: (BookToReadListUIAction) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val canAddMore = state.selectedGenres.size < MAX_GENRES

    ModalBottomSheet(
        onDismissRequest = { onAction(BookToReadListUIAction.OnDismissRecommendations) },
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "What do you feel like reading?",
                style = MaterialTheme.typography.headlineSmall.copy(fontFamily = DMSerifDisplay),
            )

            OutlinedTextField(
                value = state.genreInput,
                onValueChange = { onAction(BookToReadListUIAction.OnGenreInputChanged(it)) },
                modifier = Modifier.fillMaxWidth(),
                enabled = canAddMore,
                singleLine = true,
                label = { Text("Genre") },
                supportingText = {
                    Text(
                        if (canAddMore) "Add up to $MAX_GENRES genres, e.g. fantasy"
                        else "Maximum of $MAX_GENRES genres reached"
                    )
                },
                trailingIcon = {
                    IconButton(
                        onClick = { onAction(BookToReadListUIAction.OnAddGenre) },
                        enabled = canAddMore && state.genreInput.isNotBlank(),
                    ) { Icon(Icons.Default.Add, contentDescription = "Add genre") }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onAction(BookToReadListUIAction.OnAddGenre) }),
            )

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                state.selectedGenres.forEach { genre ->
                    InputChip(
                        selected = true,
                        onClick = { onAction(BookToReadListUIAction.OnRemoveGenre(genre)) },
                        label = { Text(genre) },
                        trailingIcon = {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Remove $genre",
                                modifier = Modifier.size(InputChipDefaults.IconSize),
                            )
                        },
                    )
                }
            }

            Button(
                onClick = { onAction(BookToReadListUIAction.OnSearchRecommendations) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.isLoading && (state.selectedGenres.isNotEmpty() || state.genreInput.isNotBlank()),
            ) { Text("Find books") }

            when {
                state.isLoading -> Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(24.dp), Alignment.Center
                ) {
                    CircularProgressIndicator()
                }

                state.error != null -> Text(state.error, color = MaterialTheme.colorScheme.error)
                state.hasSearched && state.books.isEmpty() -> Text(
                    "No books found. Try different or broader genres."
                )

                else -> LazyColumn(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                ) {
                    items(state.books, key = { it.id }) { book ->
                        RecommendedBookRow(
                            book = book,
                            onClick = { onAction(BookToReadListUIAction.OnRecommendedBookPicked(book)) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecommendedBookRow(book: RecommendedBook, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AsyncImage(
            model = book.coverUrl,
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
                color = AppTheme.colors.secondary
            )
            Text("${book.pageCount} pages", style = MaterialTheme.typography.labelMedium)
        }
    }
}

private const val MAX_GENRES = 3