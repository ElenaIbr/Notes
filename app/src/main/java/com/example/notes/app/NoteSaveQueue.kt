package com.example.notes.app

import androidx.annotation.MainThread
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Keeps queued saves alive after Back, and orders the next list refresh after the last save. */
internal class NoteSaveQueue {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var lastSave: Job? = null

    @MainThread
    fun enqueue(save: suspend () -> Unit) {
        val previous = lastSave
        lastSave =
            scope.launch {
                previous?.join()
                save()
            }
    }

    @MainThread
    suspend fun awaitPending() {
        lastSave?.join()
    }
}
