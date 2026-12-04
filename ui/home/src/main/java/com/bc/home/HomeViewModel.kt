package com.bc.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bc.core.navigation.AddBookInProgress
import com.bc.core.navigation.AddBookToRead
import com.bc.core.navigation.FinishBook
import com.bc.core.navigation.INavigation
import com.bc.core.navigation.ViewAllToReadBooks
import com.bc.model.repository.BookData
import com.bc.model.repository.BookRepository
import com.bc.model.repository.ReadingStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val bookRepository: BookRepository,
    private val navigation: INavigation,
) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUIState())
    val uiState: StateFlow<HomeUIState> = _uiState.asStateFlow()

    init {
        observeBookInProgress()
        observeBookToRead()
    }

    fun onAction(action: HomeUIAction) {
        when(action) {
            HomeUIAction.OnAddBookInProgress -> {
                navigation.goTo(AddBookInProgress)
            }

            is HomeUIAction.OnCurrentPageChanged -> {
                updateReadingProgress(action.value)
            }
            is HomeUIAction.OnFinishBookInProgress -> {
                navigation.goTo(FinishBook(action.id))
            }

            HomeUIAction.OnAddBookToRead -> {
                navigation.goTo(AddBookToRead)
            }

            HomeUIAction.OnViewAllBooks -> {
                navigation.goTo(ViewAllToReadBooks)
            }

            is HomeUIAction.OnDeleteBookToRead -> {
                deleteBook(action.book)
            }
            HomeUIAction.OnPickFromShelf -> _uiState.update { it.copy(isShelfPickerVisible = true) }
            HomeUIAction.OnDismissShelfPicker -> _uiState.update { it.copy(isShelfPickerVisible = false) }
            is HomeUIAction.OnStartBookFromShelf -> startBookFromShelf(action.bookId)
            is HomeUIAction.OnDeleteBookFromInProgress -> {
                deleteBookFromInProgress(action.book)
            }
        }
    }

    private fun observeBookInProgress() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true)
            }

            bookRepository.observeBooks(ReadingStatus.READING)
                .collect { book ->
                    _uiState.update {
                        it.copy(
                            bookInProgress = book.firstOrNull(),
                            isLoading = false,
                        )
                    }
                }
        }
    }

    private fun observeBookToRead() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true)
            }

            bookRepository.observeBooks(ReadingStatus.TO_READ)
                .collect { books ->
                    _uiState.update {
                        it.copy(
                            booksToRead = books,
                            isLoading = false,
                        )
                    }
                }
        }
    }
    private fun updateReadingProgress(currentPage: Long) {
        val book = _uiState.value.bookInProgress ?: return

        viewModelScope.launch {
            bookRepository.updateBook(
                book.copy(currentPage = currentPage)
            )
        }
    }

    private fun deleteBook(book: BookData) {
        viewModelScope.launch {
            bookRepository.deleteBook(book = book)
        }
    }

    private fun deleteBookFromInProgress(book: BookData) {
        viewModelScope.launch {
            bookRepository.moveToShelf(book.id)
        }
    }

    private fun startBookFromShelf(bookId: String) {
        val state = _uiState.value
        // Only one book can be in progress, and ignore double taps while saving.
        if (state.bookInProgress != null || state.isStartingBook) return

        viewModelScope.launch {
            _uiState.update { it.copy(isStartingBook = true) }
            try {
                bookRepository.startReading(bookId)
                _uiState.update { it.copy(isShelfPickerVisible = false, isStartingBook = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("HomeViewModel", "Failed to start book $bookId", e)
                _uiState.update {
                    it.copy(isStartingBook = false, error = "Couldn't start this book. Please try again.")
                }
            }
        }
    }
}