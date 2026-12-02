package com.bc.model.repository.recommendation

import com.bc.model.repository.RecommendedBook

interface IRecommendationRepository {
    suspend fun getRecommendations(genres: List<String>): Result<List<RecommendedBook>>
}