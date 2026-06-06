package dev.alsatianconsulting.gitvanity.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import dev.alsatianconsulting.gitvanity.data.local.dao.CachedApiDataDao
import dev.alsatianconsulting.gitvanity.data.local.dao.SavedRepoDao
import dev.alsatianconsulting.gitvanity.data.local.entity.CachedApiDataEntity
import dev.alsatianconsulting.gitvanity.data.local.entity.SavedRepoEntity

@Database(
    entities = [SavedRepoEntity::class, CachedApiDataEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun savedRepoDao(): SavedRepoDao
    abstract fun cachedApiDataDao(): CachedApiDataDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE saved_repos ADD COLUMN updatedAt TEXT DEFAULT NULL")
            }
        }
    }
}
