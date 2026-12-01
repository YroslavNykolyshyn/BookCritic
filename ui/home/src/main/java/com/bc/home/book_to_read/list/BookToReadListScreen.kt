package com.bc.home.book_to_read.list

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bc.core.theme.AppTheme
import com.bc.core.widgets.AppTopBar
import com.bc.core.widgets.SwipeItemType
import com.bc.core.widgets.SwipeableBookItem
import com.bc.home.BookToReadUIItem
import com.bc.home.ReadingActionButton

@Composable
fun BookToReadListScreen(
    state: BookToReadListUiState,
    onAction: (BookToReadListUIAction) -> Unit,
) {
    Scaffold(
        topBar = {
            AppTopBar(
                title = "Your to read shelf",
                onAction = {
                    onAction(BookToReadListUIAction.OnBackClicked)
                }
            )
        }
    ) { innerPadding ->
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
                    bookId = book.id,
                    type = SwipeItemType.Delete,
                    onAction = {
                        onAction(BookToReadListUIAction.OnDeleteBookToRead(book))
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
        }
    }
}