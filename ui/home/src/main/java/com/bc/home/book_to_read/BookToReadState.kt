package com.bc.home.book_to_read

import com.bc.core.utils.BookValidationError
import com.bc.model.repository.BookGenre
import com.bc.model.repository.ReadingStatus

data class BookToReadState(
    val bookToReadItem: BookToReadItem = BookToReadItem(),
    val isSaving: Boolean = false,
    val validationErrors: Set<BookValidationError> = emptySet(),
    )

data class BookToReadItem(
    val coverPath: String? = "",
    val name: String = "",
    val author: String = "",
    val totalPages: String = "",
    val bookStatus: ReadingStatus = ReadingStatus.TO_READ,
    val selectedCoverUri: String? = null,
    val genre: BookGenre? = null,
)