package com.bc.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {

    @Query("SELECT * FROM book ORDER BY title COLLATE NOCASE ASC")
    fun observeBooks(): Flow<List<BookWithGenre>>

    @Query("SELECT * FROM book WHERE id = :id")
    fun observeBookById(id: String): Flow<BookWithGenre?>

    @Query("SELECT * FROM book WHERE id = :id")
    suspend fun getBookById(id: String): BookWithGenre?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBook(bookEntity: BookEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooks(bookEntities: List<BookEntity>)

    @Update
    suspend fun updateBook(bookEntity: BookEntity)

    @Query("DELETE FROM book WHERE id = :id")
    suspend fun deleteBook(id: String)

    @Query("DELETE FROM book")
    suspend fun deleteAllBooks()

    @Query(
        """
        SELECT * FROM book
        WHERE title LIKE '%' || :query || '%'
        ORDER BY title COLLATE NOCASE ASC
    """
    )
    fun searchBooks(query: String): Flow<List<BookEntity>>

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
}