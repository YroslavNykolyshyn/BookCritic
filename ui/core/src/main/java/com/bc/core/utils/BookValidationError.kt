package com.bc.core.utils

data class BookValidationResult(
    val errors: Set<BookValidationError>,
) {
    val isValid: Boolean
        get() = errors.isEmpty()
}

enum class BookValidationError {
    EmptyTitle,
    EmptyAuthor,
    InvalidTotalPages,
}

object BookValidator {

    fun validate(
        title: String,
        author: String,
        totalPages: Long,
    ): BookValidationResult {
        return BookValidationResult(
            errors = buildSet {
                if (title.isBlank()) {
                    add(BookValidationError.EmptyTitle)
                }

                if (author.isBlank()) {
                    add(BookValidationError.EmptyAuthor)
                }

                if (totalPages <= 0) {
                    add(BookValidationError.InvalidTotalPages)
                }
            }
        )
    }
}