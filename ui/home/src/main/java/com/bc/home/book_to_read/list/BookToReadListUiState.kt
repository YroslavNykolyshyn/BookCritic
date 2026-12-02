package com.bc.home.book_to_read.list

import com.bc.model.repository.BookData
import com.bc.model.repository.RecommendedBook

data class BookToReadListUiState(
    val books: List<BookData> = emptyList(),
    val recommendation: RecommendationUIState = RecommendationUIState(),
)

data class RecommendationUIState(
    val isVisible: Boolean = false,
    val genreInput: String = "",
    val selectedGenres: List<String> = emptyList(),
    val isLoading: Boolean = false,
    val books: List<RecommendedBook> = emptyList(),
    val hasSearched: Boolean = false,
    val error: String? = null,
    val isSaving: Boolean = false,
)