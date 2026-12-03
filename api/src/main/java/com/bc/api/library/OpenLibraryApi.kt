package com.bc.api.library

import com.bc.api.apimodels.RecommendBookResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface OpenLibraryApi {
    @GET("search.json")
    suspend fun searchBooks(
        @Query("q") query: String,
        @Query("fields") fields: String = "key,title,author_name,cover_i,number_of_pages_median,subject",
        @Query("sort") sort: String = "readinglog",
        @Query("limit") limit: Int = 100,
    ): RecommendBookResponse
}