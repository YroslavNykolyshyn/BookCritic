package com.bc.home.book_to_read.list

sealed interface BookToReadListUIAction {
    data object OnBackClicked : BookToReadListUIAction
    data object OnAddBookToRead : BookToReadListUIAction
}
