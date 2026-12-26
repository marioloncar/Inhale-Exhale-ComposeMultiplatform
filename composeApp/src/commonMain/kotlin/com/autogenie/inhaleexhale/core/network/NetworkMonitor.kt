package com.autogenie.inhaleexhale.core.network

import kotlinx.coroutines.flow.Flow

/**
 * Observes whether the device has an internet-capable network.
 */
fun interface NetworkMonitor {

    /**
     * Emits the current connectivity state immediately, then every change.
     */
    fun isOnline(): Flow<Boolean>
}
