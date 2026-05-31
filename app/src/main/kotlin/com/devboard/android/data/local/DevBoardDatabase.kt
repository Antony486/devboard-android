package com.devboard.android.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.devboard.android.data.local.dao.GoalDao
import com.devboard.android.data.local.dao.SnippetDao
import com.devboard.android.data.local.dao.TaskDao
import com.devboard.android.data.local.entity.GoalEntity
import com.devboard.android.data.local.entity.SnippetEntity
import com.devboard.android.data.local.entity.TaskEntity

@Database(
    entities = [TaskEntity::class, SnippetEntity::class, GoalEntity::class],
    version = 1,
    exportSchema = false
)
abstract class DevBoardDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun snippetDao(): SnippetDao
    abstract fun goalDao(): GoalDao
}
