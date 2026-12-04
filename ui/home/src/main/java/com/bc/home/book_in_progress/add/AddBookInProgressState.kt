package com.bc.home.book_in_progress.add

import com.bc.core.utils.BookValidationError
import com.bc.model.repository.BookGenre
import com.bc.model.repository.ReadingStatus

data class BookInProgressState(
    val bookInProgressItem: BookInProgressItem = BookInProgressItem(),
    val isSaving: Boolean = false,
    val validationErrors: Set<BookValidationError> = emptySet(),
    )

data class BookInProgressItem(
    val coverPath: String? = "",
    val name: String = "",
    val author: String = "",
    val currentPage: Int = 0,
    val totalPages: String = "",
    val bookStatus: ReadingStatus = ReadingStatus.READING,
    val selectedCoverUri: String? = null,
    val genre: BookGenre? = null,
)