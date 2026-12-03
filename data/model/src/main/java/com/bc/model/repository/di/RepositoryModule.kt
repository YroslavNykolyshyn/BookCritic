package com.bc.model.repository.di

import com.bc.model.repository.BookRepository
import com.bc.model.repository.IBookRepository
import com.bc.model.repository.recommendation.IRecommendationRepository
import com.bc.model.repository.recommendation.RecommendationRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindBookRepository(
        implementation: BookRepository,
    ): IBookRepository

    @Binds
    @Singleton
    abstract fun bindRecommendationBookRepository(
        implementation: RecommendationRepository,
    ): IRecommendationRepository
}