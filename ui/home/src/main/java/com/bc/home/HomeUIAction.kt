package com.bc.home

import com.bc.model.repository.BookData

sealed interface HomeUIAction {
    data object OnAddBookInProgress : HomeUIAction
    data class OnFinishBookInProgress(val id: String) : HomeUIAction
    data class OnCurrentPageChanged(val value: Long) : HomeUIAction
    data object OnAddBookToRead : HomeUIAction
    data object OnViewAllBooks : HomeUIAction
    data class OnDeleteBookToRead(val book: BookData) : HomeUIAction
    data object OnPickFromShelf : HomeUIAction
    data object OnDismissShelfPicker : HomeUIAction
    data class OnStartBookFromShelf(val bookId: String) : HomeUIAction
    data class OnDeleteBookFromInProgress(val book: BookData) : HomeUIAction
}