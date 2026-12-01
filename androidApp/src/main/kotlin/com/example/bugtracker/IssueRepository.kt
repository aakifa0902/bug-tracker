package com.example.bugtracker

import java.io.IOException
import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException

class IssueRepository(
    private val dao: IssueDao,
    private val api: IssueApi
) {
    // The UI only ever reads from the local database
    val issues: Flow<List<IssueEntity>> = dao.observeIssues()

    // CREATE: save locally first, so it works offline
    suspend fun createIssue(title: String, description: String, priority: Priority) {
        val now = System.currentTimeMillis()
        dao.insert(
            IssueEntity(
                title = title, description = description,
                priority = priority, status = Status.OPEN,
                createdAt = now, updatedAt = now
            )
        )
    }

    // READ (single issue)
    suspend fun getIssue(id: String): IssueEntity? = dao.getById(id)

    // UPDATE: mark as needing sync (unless it has never reached the server)
    suspend fun updateIssue(issue: IssueEntity) {
        val newState =
            if (issue.syncState == SyncState.PENDING_CREATE) SyncState.PENDING_CREATE
            else SyncState.PENDING_UPDATE
        dao.update(issue.copy(updatedAt = System.currentTimeMillis(), syncState = newState))
    }

    // DELETE: remove at once if the server never saw it, else mark for deletion
    suspend fun deleteIssue(id: String) {
        val issue = dao.getById(id) ?: return
        if (issue.syncState == SyncState.PENDING_CREATE) {
            dao.deleteById(id)
        } else {
            dao.update(issue.copy(syncState = SyncState.PENDING_DELETE))
        }
    }

    // PUSH local changes to the server; returns true only if everything synced
    suspend fun syncPending(): Boolean {
        var allSynced = true
        for (issue in dao.getPendingSync()) {
            try {
                when (issue.syncState) {
                    SyncState.PENDING_CREATE -> api.createIssue(issue.toDto())
                    SyncState.PENDING_UPDATE -> api.updateIssue(issue.id, issue.toDto())
                    SyncState.PENDING_DELETE -> api.deleteIssue(issue.id)
                    SyncState.SYNCED -> {}
                }
                if (issue.syncState == SyncState.PENDING_DELETE) {
                    dao.deleteById(issue.id)
                } else {
                    dao.update(issue.copy(syncState = SyncState.SYNCED))
                }
            } catch (e: IOException) {
                allSynced = false       // no network or timeout
            } catch (e: HttpException) {
                allSynced = false       // server returned an error code
            }
        }
        return allSynced
    }

    // PULL the latest issues, without overwriting local edits not yet synced
    suspend fun refreshFromServer() {
        val pendingIds = dao.getPendingSync().map { it.id }.toSet()
        val remote = api.getIssues().filter { it.id !in pendingIds }
        dao.insertAll(remote.map { it.toEntity() })
    }
}

object ServiceLocator {
    fun repository(context: android.content.Context) = IssueRepository(
        AppDatabase.getInstance(context).issueDao(),
        ApiClient.api
    )
}