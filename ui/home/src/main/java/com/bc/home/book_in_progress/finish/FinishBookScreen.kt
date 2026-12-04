package com.bc.home.book_in_progress.finish

import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.bc.core.R
import com.bc.core.widgets.AppBottomBarButton
import com.bc.core.widgets.AppCircularLoadingIndicator
import com.bc.core.widgets.AppTopBar
import com.bc.core.widgets.BookContentLayout
import com.bc.model.repository.BookGenre

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FinishBookScreen(
    state: FinishBookUIState,
    genres: List<BookGenre> = emptyList(),
    onAction: (FinishBookUIAction) -> Unit,
) {
    val isKeyBoardVisible = WindowInsets.isImeVisible
    Scaffold(
        topBar = {
            AppTopBar(
                title = stringResource(R.string.finish_book_in_progress),
                onAction = {
                    onAction(FinishBookUIAction.OnBackPressed)
                },
            )
        },
        bottomBar = {
            AppBottomBarButton(
                visible = isKeyBoardVisible,
                onSaveClicked = { onAction(FinishBookUIAction.OnConfirm) },
                buttonEnabled = state.isSaving,
            )
        }
    ) { paddingValues ->
        if (state.isSaving) {
            AppCircularLoadingIndicator()
        }
        BookContentLayout(
            paddingValues = paddingValues,
            title = state.book?.title ?: "",
            author = state.book?.author ?: "",
            rating = state.rating,
            startedDate = state.book?.startedDate,
            finishedDate = System.currentTimeMillis(),
            totalPages = state.totalPages,
            summary = state.summary,
            note = state.note,
            onTitleChanged = {
                // No action needed
            },
            onAuthorChanged = {
                // No action needed
            },
            onRatingChanged = { onAction(FinishBookUIAction.OnRatingChanged(it)) },
            onStartedDateChanged = {
                // No action needed
            },
            onFinishedDateChanged = {
                // No action needed
            },
            onTotalPagesChanged = {
                onAction(FinishBookUIAction.OnTotalPagesChanged(it))
            },
            onSummaryChanged = { onAction(FinishBookUIAction.OnSummaryChanged(it)) },
            onNoteChanged = { onAction(FinishBookUIAction.OnNoteChanged(it)) },
            onCoverChange = {
                // No action needed
            },
            selectedCoverUri = state.book?.coverPath,
            genres = genres,
            selectedGenreId = state.genre?.id,
            onGenreSelected = {
                onAction(FinishBookUIAction.OnGenreChanged(it))
            },
            onAddCustomGenre = {
                onAction(FinishBookUIAction.OnCustomGenreAdded(it))
            },
            validationErrors = state.validationErrors,
        )
    }
}