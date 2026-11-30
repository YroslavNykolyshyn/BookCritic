package com.bc.home.book_to_read.list

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bc.home.book_to_read.BookToReadViewModel

@Composable
fun BookToReadListRouter(
    viewModel: BookToReadListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    BookToReadListScreen(state = uiState, onAction = viewModel::onAction)
}