package com.example.bugtracker

import androidx.room.TypeConverter

class Converters {
    @TypeConverter fun fromPriority(value: Priority): String = value.name
    @TypeConverter fun toPriority(value: String): Priority = Priority.valueOf(value)

    @TypeConverter fun fromStatus(value: Status): String = value.name
    @TypeConverter fun toStatus(value: String): Status = Status.valueOf(value)

    @TypeConverter fun fromSyncState(value: SyncState): String = value.name
    @TypeConverter fun toSyncState(value: String): SyncState = SyncState.valueOf(value)
}