package com.bc.home.book_to_read.list

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bc.core.navigation.AddBookToRead
import com.bc.core.navigation.INavigation
import com.bc.model.repository.BookData
import com.bc.model.repository.BookGenre
import com.bc.model.repository.BookGenres
import com.bc.model.repository.BookGenres.searchTerm
import com.bc.model.repository.IBookRepository
import com.bc.model.repository.ReadingStatus
import com.bc.model.repository.RecommendedBook
import com.bc.model.repository.recommendation.IRecommendationRepository
import com.bc.sharedapp.network.INetworkMonitor
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import toBookData
import kotlin.coroutines.cancellation.CancellationException


@HiltViewModel
class BookToReadListViewModel @Inject constructor(
    private val navigation: INavigation,
    private val bookRepository: IBookRepository,
    private val recommendationRepository: IRecommendationRepository,
    private val networkMonitor: INetworkMonitor,
) : ViewModel() {
    private val _uiState = MutableStateFlow(BookToReadListUiState())
    val uiState: StateFlow<BookToReadListUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        networkMonitor.isOnlineFlow
            .onEach { online ->
                _uiState.update {
                    it.copy(
                        isOnline = online,
                        isOfflineDialogVisible = it.isOfflineDialogVisible && !online,
                    )
                }
            }
            .launchIn(viewModelScope)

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

            is BookToReadListUIAction.OnRecommendedBookPicked -> pickBook(action.book)
            BookToReadListUIAction.OnSearchRecommendations -> searchRecommendations()
            BookToReadListUIAction.OnAddRecommendationBook -> {
                if (_uiState.value.isOnline) {
                    openRecommendations()
                } else {
                    _uiState.update { it.copy(isOfflineDialogVisible = true) }
                }
            }

            is BookToReadListUIAction.OnGenreToggled -> updateRecommendation { toggleGenre(action.genre) }
            BookToReadListUIAction.OnAddCustomGenreClicked -> updateRecommendation {
                copy(
                    isAddingCustomGenre = true
                )
            }

            is BookToReadListUIAction.OnCustomGenreInputChanged -> updateRecommendation {
                copy(
                    customGenreInput = action.value
                )
            }

            BookToReadListUIAction.OnConfirmCustomGenre -> updateRecommendation { addCustomGenre() }
            BookToReadListUIAction.OnCancelCustomGenre -> updateRecommendation {
                copy(isAddingCustomGenre = false, customGenreInput = "")
            }

            BookToReadListUIAction.OnDismissRecommendations -> closeRecommendations()
            BookToReadListUIAction.OnDismissOfflineDialog ->
                _uiState.update { it.copy(isOfflineDialogVisible = false) }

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
        updateRecommendation {
            if (isAddingCustomGenre && customGenreInput.isNotBlank()) addCustomGenre() else this
        }
        val genres = _uiState.value.recommendation.selectedGenres.map { it.searchTerm }
        if (genres.isEmpty()) return

        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            updateRecommendation { copy(isLoading = true, error = null) }
            recommendationRepository.getRecommendations(genres)
                .onSuccess { books ->
                    updateRecommendation {
                        copy(
                            isLoading = false,
                            hasSearched = true,
                            books = books
                        )
                    }
                    Log.d("Recs", "ui books=${books.size}")
                }
                .onFailure {
                    val offline = !networkMonitor.isOnline()
                    updateRecommendation {
                        copy(
                            isLoading = false,
                            hasSearched = true,
                            books = emptyList(),
                            error = if (offline) "You're offline. Connect to the internet to get recommendations."
                            else "Couldn't load recommendations. Please try again.",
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
                        selectedGenres = state.selectedGenres,
                    ),
                    remoteCoverUrl = recommended.coverUrl,
                )
                closeRecommendations()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.d("pickBook", "pickBook: ${e.message}, ${e.cause}")
                updateRecommendation {
                    copy(
                        isSaving = false,
                        error = "Couldn't save the book. Please try again. Message: {${e.message}}"
                    )
                }
            }
        }
    }

    private fun RecommendationUIState.toggleGenre(genre: BookGenre): RecommendationUIState = when {
        selectedGenres.any { it.id == genre.id } ->
            copy(selectedGenres = selectedGenres.filterNot { it.id == genre.id })

        selectedGenres.size >= MAX_GENRES -> this
        else -> copy(selectedGenres = selectedGenres + genre)
    }

    private fun RecommendationUIState.addCustomGenre(): RecommendationUIState {
        val label = customGenreInput.trim().replaceFirstChar { it.uppercase() }
        val id = label.lowercase().replace(Regex("[^\\p{L}\\p{N}]+"), "_").trim('_')
        val closed = copy(isAddingCustomGenre = false, customGenreInput = "")

        if (id.isEmpty()) return closed
        val genre = BookGenres.predefined.firstOrNull { it.id == id } ?: BookGenre(id, label)

        return when {
            closed.selectedGenres.any { it.id == genre.id } -> closed
            closed.selectedGenres.size >= MAX_GENRES -> closed
            else -> closed.copy(selectedGenres = closed.selectedGenres + genre)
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