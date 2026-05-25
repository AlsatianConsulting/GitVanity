package dev.alsatianconsulting.gitvanity.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import dev.alsatianconsulting.gitvanity.data.local.dao.CachedApiDataDao
import dev.alsatianconsulting.gitvanity.data.local.dao.SavedRepoDao
import dev.alsatianconsulting.gitvanity.data.local.entity.CachedApiDataEntity
import dev.alsatianconsulting.gitvanity.data.local.entity.SavedRepoEntity

@Database(
    entities = [SavedRepoEntity::class, CachedApiDataEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun savedRepoDao(): SavedRepoDao
    abstract fun cachedApiDataDao(): CachedApiDataDao
}
