package com.bc.home.book_to_read.list

import com.bc.model.repository.BookData
import com.bc.model.repository.RecommendedBook

sealed interface BookToReadListUIAction {
    data object OnBackClicked : BookToReadListUIAction
    data object OnAddBookToRead : BookToReadListUIAction

    data object OnAddRecommendationBook : BookToReadListUIAction
    data class OnDeleteBookToRead(val book: BookData) : BookToReadListUIAction

    data object OnDismissRecommendations : BookToReadListUIAction
    data class OnGenreInputChanged(val value: String) : BookToReadListUIAction
    data object OnAddGenre : BookToReadListUIAction
    data class OnRemoveGenre(val genre: String) : BookToReadListUIAction
    data object OnSearchRecommendations : BookToReadListUIAction
    data class OnRecommendedBookPicked(val book: RecommendedBook) : BookToReadListUIAction
}
