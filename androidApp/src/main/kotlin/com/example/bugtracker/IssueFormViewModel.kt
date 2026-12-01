package com.example.bugtracker

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class IssueFormViewModel(
    application: Application,
    private val savedState: SavedStateHandle
) : AndroidViewModel(application) {

    private val repository = ServiceLocator.repository(application)

    // The draft survives rotation, app switching and process death
    var title: String
        get() = savedState["title"] ?: ""
        set(value) { savedState["title"] = value }

    var description: String
        get() = savedState["description"] ?: ""
        set(value) { savedState["description"] = value }

    var priority: Priority
        get() = savedState["priority"] ?: Priority.MEDIUM
        set(value) { savedState["priority"] = value }

    fun submit() {
        viewModelScope.launch {
            // 1. Save to Room first, so the issue can never be lost
            repository.createIssue(title, description, priority)
            // 2. Ask WorkManager to sync as soon as there is a connection
            SyncScheduler.schedule(getApplication())
            // 3. Clear the draft
            title = ""
            description = ""
            priority = Priority.MEDIUM
        }
    }
}