package com.bc.home.book_to_read

import android.net.Uri
import com.bc.model.repository.BookGenre

sealed interface BookToReadUIAction {
    data object OnBackClicked : BookToReadUIAction

    data class OnCoverSelected(val uri: Uri) : BookToReadUIAction
    data object OnSaveClicked : BookToReadUIAction

    data class OnTitleChanged(val value: String) : BookToReadUIAction
    data class OnAuthorChanged(val value: String) : BookToReadUIAction
    data class OnPageChanged(val value: String) : BookToReadUIAction
    data class OnGenreSelected(val value: BookGenre?) : BookToReadUIAction
    data class OnAddCustomGenre(val value: String) : BookToReadUIAction
}