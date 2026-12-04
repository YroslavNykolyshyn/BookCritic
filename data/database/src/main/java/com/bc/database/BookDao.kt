package com.bc.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.bc.database.genre.BookGenreEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {
    @Query("SELECT * FROM book WHERE id = :id")
    suspend fun getBookById(id: String): BookWithGenre?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBook(bookEntity: BookEntity)

    @Update
    suspend fun updateBook(bookEntity: BookEntity)

    @Query("DELETE FROM book WHERE id = :id")
    suspend fun deleteBook(id: String)

    @Query("DELETE FROM book")
    suspend fun deleteAllBooks()

    @Query("SELECT COUNT(*) FROM book WHERE status = :status")
    fun observeBookCount(status: String): Flow<Int>

    @Query("""
    UPDATE book
    SET favorite = NOT favorite
    WHERE id = :bookId
""")
    suspend fun toggleFavorite(bookId: String): Int

    @Query("SELECT * FROM book WHERE status = :status")
    fun observeBooksByStatus(status: String): Flow<List<BookWithGenre>>

    @Query("SELECT * FROM book_genres WHERE id = :id LIMIT 1")
    suspend fun getGenreById(id: String): BookGenreEntity?

    @Query("SELECT * FROM book_genres WHERE name = :name COLLATE NOCASE LIMIT 1")
    suspend fun getGenreByName(name: String): BookGenreEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertGenre(genre: BookGenreEntity)

    @Query(
        """
    UPDATE book
    SET status = :status,
        startedDate = :startedDate,
        currentPage = COALESCE(currentPage, 0)
    WHERE id = :id
    """
    )
    suspend fun markAsReading(id: String, status: String, startedDate: Long)

    @Query(
        """
    UPDATE book
    SET status = :status,
        startedDate = null
    WHERE id = :id
    """
    )
    suspend fun moveToShelf(id: String, status: String)

    @Query("SELECT coverPath FROM book WHERE id = :id")
    suspend fun getCoverPath(id: String): String?

    @Transaction
    suspend fun insertBookEnsuringGenre(book: BookEntity, genre: BookGenreEntity?) {
        val genreId = genre?.let { g ->
            getGenreById(g.id)?.id              // already there
                ?: getGenreByName(g.name)?.id   // same name under another id: reuse that row
                ?: run { insertGenre(g); g.id } // genuinely new
        }
        insertBook(book.copy(genreId = genreId))
    }
}