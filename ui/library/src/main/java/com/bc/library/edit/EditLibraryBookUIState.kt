package com.bc.library.edit

import com.bc.core.utils.BookValidationError
import com.bc.model.repository.BookGenre

data class EditLibraryBookUIState(
    val isLoading: Boolean = false,
    val bookItem: EditLibraryBookItem = EditLibraryBookItem(),
    val isEditing: Boolean = false,
    val validationErrors: Set<BookValidationError> = emptySet(),
    )

data class EditLibraryBookItem(
    val title: String = "",
    val author: String = "",
    val genre: BookGenre? = null,
    val rating: Float = 0f,
    val startedDate: Long? = null,
    val finishedDate: Long? = null,
    val totalPages: String = "",
    val summary: String = "",
    val note: String = "",
    val selectedCoverUri: String? = null,
    val bookCover: String? = null,
    val isFavorite: Boolean = false,
)