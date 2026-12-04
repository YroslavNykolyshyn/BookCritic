package com.bc.model.repository

import android.net.Uri
import android.util.Log
import com.bc.api.utils.CoverDownloader
import com.bc.database.BookDao
import com.bc.database.genre.BookGenreDao
import com.bc.database.genre.BookGenreEntity
import com.bc.model.repository.di.ApplicationScope
import com.bc.model.repository.image.BookCoverStorage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import toDomain
import toEntity
import java.io.File
import java.util.UUID
import javax.inject.Inject

class BookRepository @Inject constructor(
    private val dao: BookDao,
    private val bookGenreDao: BookGenreDao,
    private val coverStorage: BookCoverStorage,
    private val coverDownloader: CoverDownloader,
    @ApplicationScope appScope: CoroutineScope,
) : IBookRepository {
    override fun observeBooks(
        status: ReadingStatus,
    ): Flow<List<BookData>> =
        dao.observeBooksByStatus(status.value)
            .map { entities ->
                entities.map { it.toDomain() }
            }

    override suspend fun observeBooksCount(status: ReadingStatus): Flow<Int> {
        return dao.observeBookCount(status.value)
    }

    override suspend fun getBookById(id: String): BookData? =
        dao.getBookById(id)?.toDomain()

    override suspend fun saveBook(
        book: BookData,
        selectedCoverUri: Uri?,
    ) {
        val oldCoverPath = book.coverPath

        val savedCoverPath = selectedCoverUri?.let {
            coverStorage.save(it)
        }

        try {
            val bookToSave = book.copy(
                coverPath = savedCoverPath ?: oldCoverPath,
            )

            dao.insertBookEnsuringGenre(bookToSave.toEntity(), bookToSave.genre?.toEntity())

            if (savedCoverPath != null && oldCoverPath != null) {
                runCatching {
                    coverStorage.delete(oldCoverPath)
                }.onFailure { cleanupError ->
                    Log.e(
                        TAG,
                        "Failed to delete old book cover",
                        cleanupError,
                    )
                }
            }
        } catch (e: Exception) {
            savedCoverPath?.let { path ->
                runCatching {
                    coverStorage.delete(path)
                }.onFailure { cleanupError ->
                    Log.e(
                        TAG,
                        "Failed to clean up new cover after save failure",
                        cleanupError,
                    )
                }
            }

            throw e
        }
    }

    override suspend fun deleteBook(book: BookData) {
        dao.deleteBook(book.id)
        book.coverPath?.let { path ->
            coverStorage.delete(path)
        }
    }

    override suspend fun deleteBookById(bookId: String) {
        val coverPath = dao.getCoverPath(bookId)

        dao.deleteBook(bookId)

        coverPath?.let { path ->
            runCatching { coverStorage.delete(path) }
                .onFailure { Log.e(TAG, "Failed to delete cover for book $bookId", it) }
        }
    }

    override suspend fun updateBook(book: BookData) {
        dao.updateBook(book.toEntity())
    }

    override suspend fun toggleFavorite(bookId: String) {
        dao.toggleFavorite(bookId)
    }

    private val genreOrder = BookGenres.ordered.withIndex().associate { it.value to it.index }

    override val genres: StateFlow<List<BookGenre>> = bookGenreDao.observeGenres()
        .map { entities ->
            val (predefined, custom) = entities.map { it.toDomain() }.partition { !it.isCustom }
            predefined.sortedBy { genreOrder[it.id] } + custom.sortedBy { it.name.lowercase() }
        }
        .distinctUntilChanged()
        .stateIn(appScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    override suspend fun addCustomGenre(name: String): BookGenre {
        val normalizedName = name.trim()

        require(normalizedName.isNotBlank())

        val genre = BookGenre(
            id = UUID.randomUUID().toString(),
            name = normalizedName,
            isCustom = true,
        )

        bookGenreDao.insertGenre(genre.toEntity())

        return genre
    }

    override suspend fun seedPredefinedGenres() {
        bookGenreDao.insertGenres(
            BookGenres.ordered.map { BookGenreEntity(id = it, name = it, isCustom = true) }
        )
    }

    override suspend fun addRecommendedBook(
        book: BookData,
        remoteCoverUrl: String?
    ) {
        val tempCoverUri = remoteCoverUrl?.let { coverDownloader.download(it) }
        try {
            // If the download failed, tempCoverUri is null and the book is saved without a cover.
            saveBook(book, tempCoverUri)
        } finally {
            tempCoverUri?.path?.let { runCatching { File(it).delete() } }
        }
    }

    override suspend fun startReading(bookId: String) {
        dao.markAsReading(
            id = bookId,
            status = ReadingStatus.READING.value,
            startedDate = System.currentTimeMillis(),
        )
    }

    override suspend fun moveToShelf(bookId: String) {
        dao.moveToShelf(
            id = bookId,
            status = ReadingStatus.TO_READ.value
        )
    }

    companion object {
        private const val TAG = "BookRepository"
    }
}