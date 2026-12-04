package com.bc.home.book_to_read

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bc.core.navigation.INavigation
import com.bc.core.utils.BookValidationError
import com.bc.core.utils.BookValidator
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
class BookToReadViewModel @Inject constructor(
    private val navigation: INavigation,
    private val bookRepository: IBookRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(BookToReadState())
    val uiState: StateFlow<BookToReadState> = _uiState.asStateFlow()

    val genres: StateFlow<List<BookGenre>> = bookRepository.genres

    fun onAction(action: BookToReadUIAction) {
        when (action) {
            BookToReadUIAction.OnBackClicked -> {
                navigation.goBack()
            }

            is BookToReadUIAction.OnCoverSelected -> {
                onCoverSelected(action.uri)
            }

            is BookToReadUIAction.OnPageChanged -> {
                updateTotalPagesField(action.value)
            }

            BookToReadUIAction.OnSaveClicked -> {
                saveBookInProgress()
            }

            is BookToReadUIAction.OnTitleChanged -> {
                updateBookItem {
                    copy(name = action.value)
                }
                update {
                    copy(
                        validationErrors = validationErrors - BookValidationError.EmptyTitle
                    )
                }
            }

            is BookToReadUIAction.OnAuthorChanged -> {
                updateBookItem {
                    copy(author = action.value)
                }
                update {
                    copy(
                        validationErrors = validationErrors - BookValidationError.EmptyAuthor
                    )
                }
            }

            is BookToReadUIAction.OnAddCustomGenre -> {
                addCustomGenre(action.value)
            }

            is BookToReadUIAction.OnGenreSelected -> {
                updateBookItem {
                    copy(genre = action.value)
                }
            }
        }
    }

    private fun saveBookInProgress() {
        val item = _uiState.value.bookToReadItem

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
                    status = ReadingStatus.TO_READ,
                    totalPages = item.totalPages.toLongOrNull(),
                    genre = item.genre,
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

    private fun onCoverSelected(uri: Uri) {
        updateBookItem {
            copy(selectedCoverUri = uri.toString())
        }
    }

    private inline fun update(
        transform: BookToReadState.() -> BookToReadState,
    ) {
        _uiState.update { current ->
            current.transform()
        }
    }

    private inline fun updateBookItem(
        transform: BookToReadItem.() -> BookToReadItem,
    ) {
        update {
            copy(bookToReadItem = bookToReadItem.transform())
        }
    }
}