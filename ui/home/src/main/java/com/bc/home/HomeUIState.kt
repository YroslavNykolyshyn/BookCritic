package com.bc.home

import com.bc.model.repository.BookData

data class HomeUIState(
    val isLoading: Boolean = false,
    val bookInProgress: BookData? = null,
    val booksToRead: List<BookData> = emptyList(),
    val error: String? = null,
    val isShelfPickerVisible: Boolean = false,
    val isStartingBook: Boolean = false,
)