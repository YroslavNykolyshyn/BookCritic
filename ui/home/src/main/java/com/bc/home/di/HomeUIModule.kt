package com.bc.home.di

import com.bc.core.navigation.AddBookInProgress
import com.bc.core.navigation.AddBookToRead
import com.bc.core.navigation.EntryProviderInstaller
import com.bc.core.navigation.FinishBook
import com.bc.core.navigation.Home
import com.bc.core.navigation.ViewAllToReadBooks
import com.bc.home.HomeRouter
import com.bc.home.book_in_progress.add.BookInProgressRouter
import com.bc.home.book_in_progress.finish.FinishBookRouter
import com.bc.home.book_to_read.BookToReadRouter
import com.bc.home.book_to_read.list.BookToReadListRouter
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(ActivityRetainedComponent::class)
class HomeUIModule {
    @IntoSet
    @Provides
    fun provideEntryProviderInstaller() : EntryProviderInstaller = {
        entry<Home>{
            HomeRouter()
        }
        entry<AddBookInProgress> {
            BookInProgressRouter()
        }
        entry<FinishBook> { data ->
            FinishBookRouter(data)
        }
        entry<AddBookToRead> {
            BookToReadRouter()
        }
        entry<ViewAllToReadBooks> {
            BookToReadListRouter()
        }
    }
}