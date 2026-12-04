package com.bc.bookcritic.hilt.di

import com.bc.sharedapp.network.INetworkMonitor
import com.bc.bookcritic.utils.NetworkMonitor
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class ApplicationBindingModule {

    @Binds
    abstract fun bindNetworkMonitor(impl: NetworkMonitor): INetworkMonitor
}