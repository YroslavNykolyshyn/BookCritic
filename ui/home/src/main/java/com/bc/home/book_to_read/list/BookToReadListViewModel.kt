package com.bc.home.book_to_read.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bc.core.navigation.AddBookToRead
import com.bc.core.navigation.INavigation
import com.bc.model.repository.BookData
import com.bc.model.repository.IBookRepository
import com.bc.model.repository.ReadingStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


@HiltViewModel
class BookToReadListViewModel @Inject constructor(
    private val navigation: INavigation,
    private val bookRepository: IBookRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(BookToReadListUiState())
    val uiState: StateFlow<BookToReadListUiState> = _uiState.asStateFlow()

    init {
        loadBooks()
    }

    fun onAction(action: BookToReadListUIAction) {
        when (action) {
            BookToReadListUIAction.OnBackClicked -> {
                navigation.goBack()
            }

            BookToReadListUIAction.OnAddBookToRead -> {
                navigation.goTo(AddBookToRead)
            }

            is BookToReadListUIAction.OnDeleteBookToRead -> {
                deleteBook(action.book)
            }
        }
    }

    fun loadBooks() {
        viewModelScope.launch {
            bookRepository.observeBooks(ReadingStatus.TO_READ).collect { books ->
                _uiState.update {
                    it.copy(
                        books = books
                    )
                }
            }
        }
    }

    private fun deleteBook(book: BookData) {
        viewModelScope.launch {
            bookRepository.deleteBook(book = book)
        }
    }
}