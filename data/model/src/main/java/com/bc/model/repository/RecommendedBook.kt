package com.bc.model.repository

import com.bc.api.apimodels.RecommendBookItem
import kotlin.collections.joinToString
import kotlin.collections.orEmpty
import kotlin.collections.take

data class RecommendedBook(
    val id: String,
    val title: String,
    val author: String,
    val coverUrl: String?,
    val pageCount: Long,
    val genres: List<String>,
)

private const val COVERS_BASE_URL = "https://covers.openlibrary.org/b/id"

fun RecommendBookItem.toRecommendedBook(): RecommendedBook? {
    val cleanTitle = title?.trim().orEmpty()
    if (cleanTitle.isEmpty()) return null

    return RecommendedBook(
        id = key.substringAfterLast('/'),
        title = cleanTitle,
        author = authorNames.orEmpty().take(2).joinToString(", ").ifBlank { "Unknown author" },
        coverUrl = coverId?.let { "$COVERS_BASE_URL/$it-M.jpg" },
        pageCount = (pageCount ?: 0).toLong(),
        genres = subjects.orEmpty().take(5),
    )
}