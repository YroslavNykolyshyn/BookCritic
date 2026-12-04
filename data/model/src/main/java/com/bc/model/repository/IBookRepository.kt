package com.bc.model.repository

import android.net.Uri
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface IBookRepository {
    fun observeBooks(status: ReadingStatus): Flow<List<BookData>>

    suspend fun observeBooksCount(status: ReadingStatus): Flow<Int>
    suspend fun getBookById(id: String): BookData?
    suspend fun saveBook(
        book: BookData,
        selectedCoverUri: Uri?,
    )
    suspend fun deleteBook(book: BookData)
    suspend fun deleteBookById(bookId: String)

    suspend fun updateBook(book: BookData)

    suspend fun toggleFavorite(bookId: String)

    // Genre
    val genres: StateFlow<List<BookGenre>>
    suspend fun addCustomGenre(name: String): BookGenre

    suspend fun seedPredefinedGenres()

    suspend fun addRecommendedBook(book: BookData, remoteCoverUrl: String?)
    suspend fun startReading(bookId: String)

    suspend fun moveToShelf(bookId: String)
}