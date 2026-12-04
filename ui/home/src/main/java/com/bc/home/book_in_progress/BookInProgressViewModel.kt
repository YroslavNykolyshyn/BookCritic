package com.bc.home.book_in_progress

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bc.core.navigation.INavigation
import com.bc.core.utils.BookValidationError
import com.bc.core.utils.BookValidator
import com.bc.home.book_in_progress.add.BookInProgressItem
import com.bc.home.book_in_progress.add.BookInProgressState
import com.bc.model.repository.BookData
import com.bc.model.repository.BookGenre
import com.bc.model.repository.IBookRepository
import com.bc.model.repository.ReadingStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class BookInProgressViewModel @Inject constructor(
    private val navigation: INavigation,
    private val bookRepository: IBookRepository,
): ViewModel() {
    private val _uiState = MutableStateFlow(BookInProgressState())
    val uiState: StateFlow<BookInProgressState> = _uiState.asStateFlow()

    val genres: StateFlow<List<BookGenre>> = bookRepository.genres

    fun onAction(action: BookInProgressUIAction) {
        when(action) {
            BookInProgressUIAction.OnBackClicked -> {
                navigation.goBack()
            }
            is BookInProgressUIAction.OnCoverSelected -> {
                onCoverSelected(action.uri)
            }
            is BookInProgressUIAction.OnPageChanged -> {
                updateTotalPagesField(action.value)
            }
            BookInProgressUIAction.OnSaveClicked -> {
                saveBookInProgress()
            }
            is BookInProgressUIAction.OnTitleChanged -> {
                updateBookItem {
                    copy(name = action.value)
                }
                update {
                    copy(
                        validationErrors = validationErrors - BookValidationError.EmptyTitle
                    )
                }
            }
            is BookInProgressUIAction.OnAuthorChanged -> {
                updateBookItem {
                    copy(author = action.value)
                }
                update {
                    copy(
                        validationErrors = validationErrors - BookValidationError.EmptyAuthor
                    )
                }
            }

            is BookInProgressUIAction.OnAddCustomGenre -> {
                addCustomGenre(action.value)
            }
            is BookInProgressUIAction.OnGenreSelected -> {
               updateBookItem {
                   copy(genre = action.value)
               }
            }
        }
    }

    private fun saveBookInProgress() {
        val item = _uiState.value.bookInProgressItem

        val validation = BookValidator.validate(
            title = item.name,
            author = item.author,
            totalPages = item.totalPages.toLongOrNull() ?: 0,
        )

        if (!validation.isValid) {
            update {
                copy(validationErrors = validation.errors)
            }
            return
        }

        viewModelScope.launch {
            bookRepository.saveBook(
                book = BookData(
                    id = UUID.randomUUID().toString(),
                    title = item.name.trim(),
                    author = item.author.trim(),
                    status = ReadingStatus.READING,
                    totalPages = item.totalPages.toLongOrNull(),
                    currentPage = item.currentPage.toLong(),
                    genre = item.genre,
                    startedDate = System.currentTimeMillis()
                ),
                selectedCoverUri = item.selectedCoverUri?.let(Uri::parse),
            )
            navigation.goBack()
        }
    }

    fun addCustomGenre(name: String) {
        viewModelScope.launch {
            val newGenre = bookRepository.addCustomGenre(name)
            updateBookItem {
                copy(genre = newGenre)
            }
        }
    }

    private fun onCoverSelected(uri: Uri) {
        updateBookItem {
            copy(selectedCoverUri = uri.toString())
        }
    }

    private fun updateTotalPagesField(value: String) {
        updateBookItem {
            copy(totalPages = value)
        }
        update {
            copy(
                validationErrors = if (
                    value.toLongOrNull()?.let { it > 0 } == true
                ) {
                    validationErrors - BookValidationError.InvalidTotalPages
                } else {
                    validationErrors
                },
            )
        }
    }

    private inline fun update(
        transform: BookInProgressState.() -> BookInProgressState,
    ) {
        _uiState.update { current ->
            current.transform()
        }
    }

    private inline fun updateBookItem(
        transform: BookInProgressItem.() -> BookInProgressItem,
    ) {
        update{
            copy(bookInProgressItem = bookInProgressItem.transform())
        }
    }
}