package com.bc.home

sealed interface HomeUIAction {
    data object OnAddBookInProgress : HomeUIAction
    data object OnAddBookToRead : HomeUIAction
    data class OnFinishBookInProgress(val id: String) : HomeUIAction
    data class OnCurrentPageChanged(val value: Long) : HomeUIAction
    data object OnViewAllBooks : HomeUIAction
}