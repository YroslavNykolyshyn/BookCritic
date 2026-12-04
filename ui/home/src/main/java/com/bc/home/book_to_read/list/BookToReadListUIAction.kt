package com.bc.home.book_to_read.list

import com.bc.model.repository.BookData
import com.bc.model.repository.BookGenre
import com.bc.model.repository.RecommendedBook

sealed interface BookToReadListUIAction {
    data object OnBackClicked : BookToReadListUIAction
    data object OnAddBookToRead : BookToReadListUIAction

    data object OnAddRecommendationBook : BookToReadListUIAction
    data class OnDeleteBookToRead(val book: BookData) : BookToReadListUIAction
    data object OnDismissRecommendations : BookToReadListUIAction
    data object OnSearchRecommendations : BookToReadListUIAction
    data class OnRecommendedBookPicked(val book: RecommendedBook) : BookToReadListUIAction
    data class OnGenreToggled(val genre: BookGenre) : BookToReadListUIAction
    data object OnAddCustomGenreClicked : BookToReadListUIAction
    data class OnCustomGenreInputChanged(val value: String) : BookToReadListUIAction
    data object OnConfirmCustomGenre : BookToReadListUIAction
    data object OnCancelCustomGenre : BookToReadListUIAction
    data object OnDismissOfflineDialog : BookToReadListUIAction
}
