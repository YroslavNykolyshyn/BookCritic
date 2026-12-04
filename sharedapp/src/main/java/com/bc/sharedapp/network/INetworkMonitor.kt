package com.bc.sharedapp.network

import kotlinx.coroutines.flow.Flow

interface INetworkMonitor {
    val isOnlineFlow: Flow<Boolean>
    suspend fun isOnline(): Boolean
}