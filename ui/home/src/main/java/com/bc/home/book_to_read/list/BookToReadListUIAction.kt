package com.bc.home.book_to_read.list

import com.bc.model.repository.BookData

sealed interface BookToReadListUIAction {
    data object OnBackClicked : BookToReadListUIAction
    data object OnAddBookToRead : BookToReadListUIAction
    data class OnDeleteBookToRead(val book: BookData) : BookToReadListUIAction
}
