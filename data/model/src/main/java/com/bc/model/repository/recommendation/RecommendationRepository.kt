package com.bc.model.repository.recommendation

import android.util.Log
import com.bc.api.library.OpenLibraryApi
import com.bc.model.repository.RecommendedBook
import com.bc.model.repository.toRecommendedBook
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

class RecommendationRepository @Inject constructor(
    private val api: OpenLibraryApi,
): IRecommendationRepository {
    override suspend fun getRecommendations(genres: List<String>): Result<List<RecommendedBook>> =
        try {
            val query = buildSubjectQuery(genres)
            val responseTest = api.searchBooks(query = query)
            val mapped = responseTest.docs.mapNotNull { it.toRecommendedBook() }
            Log.d("Recs", "query=$query docs=${responseTest.docs.size} mapped=${mapped.size} withPages=${mapped.count { it.pageCount > 0 }}")

            val response = api.searchBooks(query = buildSubjectQuery(genres))
            val books = response.docs
                .mapNotNull { it.toRecommendedBook() }
                .distinctBy { it.id }
                .sortedByDescending { it.pageCount > 0 }
                .take(10)
            Result.success(books)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
}

private fun buildSubjectQuery(genres: List<String>): String =
    genres.joinToString(" OR ") { "subject:\"${it.replace("\"", "")}\"" }