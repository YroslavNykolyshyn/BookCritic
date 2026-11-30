package com.bc.home.book_to_read.list

import com.bc.model.repository.BookData

data class BookToReadListUiState(
    val books: List<BookData> = emptyList(),
)