package com.bc.home.book_to_read.list

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bc.core.navigation.AddBookToRead
import com.bc.core.navigation.INavigation
import com.bc.model.repository.BookData
import com.bc.model.repository.IBookRepository
import com.bc.model.repository.ReadingStatus
import com.bc.model.repository.RecommendedBook
import com.bc.model.repository.recommendation.IRecommendationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import toBookData
import kotlin.coroutines.cancellation.CancellationException


@HiltViewModel
class BookToReadListViewModel @Inject constructor(
    private val navigation: INavigation,
    private val bookRepository: IBookRepository,
    private val recommendationRepository: IRecommendationRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(BookToReadListUiState())
    val uiState: StateFlow<BookToReadListUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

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

            BookToReadListUIAction.OnAddGenre -> updateRecommendation { withPendingGenre() }
            BookToReadListUIAction.OnDismissRecommendations -> closeRecommendations()
            is BookToReadListUIAction.OnGenreInputChanged -> updateRecommendation { copy(genreInput = action.value) }
            is BookToReadListUIAction.OnRecommendedBookPicked -> pickBook(action.book)
            is BookToReadListUIAction.OnRemoveGenre -> updateRecommendation {
                copy(selectedGenres = selectedGenres - action.genre)
            }

            BookToReadListUIAction.OnSearchRecommendations -> searchRecommendations()
            BookToReadListUIAction.OnAddRecommendationBook -> openRecommendations()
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

    private fun searchRecommendations() {
        // Commit text the user typed but did not add yet, so "Find books" just works.
        updateRecommendation { withPendingGenre() }
        val genres = _uiState.value.recommendation.selectedGenres
        if (genres.isEmpty()) return

        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            updateRecommendation { copy(isLoading = true, error = null) }
            recommendationRepository.getRecommendations(genres)
                .onSuccess { books ->
                    updateRecommendation { copy(isLoading = false, hasSearched = true, books = books) }
                    Log.d("Recs", "ui books=${books.size}")
                }
                .onFailure {
                    updateRecommendation {
                        copy(
                            isLoading = false,
                            hasSearched = true,
                            books = emptyList(),
                            error = "Couldn't load recommendations. Check your connection and try again.",
                        )
                    }
                }
        }
    }


    private fun openRecommendations() {
        updateRecommendation { RecommendationUIState(isVisible = true) }
    }

    private fun updateRecommendation(block: RecommendationUIState.() -> RecommendationUIState) {
        _uiState.update { it.copy(recommendation = it.recommendation.block()) }
    }

    private fun pickBook(recommended: RecommendedBook) {
        val state = _uiState.value.recommendation
        if (state.isSaving) return

        viewModelScope.launch {
            updateRecommendation { copy(isSaving = true, error = null) }
            try {
                bookRepository.addRecommendedBook(
                    book = recommended.toBookData(
                        status = ReadingStatus.TO_READ,
                        searchedGenres = state.selectedGenres,
                    ),
                    remoteCoverUrl = recommended.coverUrl,
                )
                closeRecommendations()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                updateRecommendation {
                    copy(isSaving = false, error = "Couldn't save the book. Please try again. Message: {${e.message}}")
                }
            }
        }
    }

    private fun RecommendationUIState.withPendingGenre(): RecommendationUIState {
        val genre = genreInput.trim().lowercase()
        return when {
            genre.isEmpty() -> copy(genreInput = "")
            genre in selectedGenres -> copy(genreInput = "")
            selectedGenres.size >= MAX_GENRES -> this
            else -> copy(selectedGenres = selectedGenres + genre, genreInput = "")
        }
    }

    private fun closeRecommendations() {
        searchJob?.cancel()
        updateRecommendation { RecommendationUIState() }
    }

    companion object {
        private const val MAX_GENRES = 3
    }
}