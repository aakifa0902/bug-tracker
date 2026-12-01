package com.example.bugtracker

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

enum class Priority { LOW, MEDIUM, HIGH, CRITICAL }
enum class Status { OPEN, IN_PROGRESS, RESOLVED, CLOSED }
enum class SyncState { SYNCED, PENDING_CREATE, PENDING_UPDATE, PENDING_DELETE }

@Entity(tableName = "issues")
data class IssueEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String,
    val priority: Priority,
    val status: Status,
    val createdAt: Long,        // epoch milliseconds
    val updatedAt: Long,
    val syncState: SyncState = SyncState.PENDING_CREATE
)