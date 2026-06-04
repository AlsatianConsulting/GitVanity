package dev.alsatianconsulting.gitvanity.data.local.dao

import androidx.room.*
import dev.alsatianconsulting.gitvanity.data.local.entity.SavedRepoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedRepoDao {
    @Query("SELECT * FROM saved_repos ORDER BY lastViewedAt DESC, addedAt DESC")
    fun getAllRepos(): Flow<List<SavedRepoEntity>>

    @Query("SELECT * FROM saved_repos")
    suspend fun getAllReposOnce(): List<SavedRepoEntity>

    @Query("SELECT * FROM saved_repos WHERE id = :id")
    suspend fun getRepoById(id: String): SavedRepoEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRepo(repo: SavedRepoEntity)

    @Delete
    suspend fun deleteRepo(repo: SavedRepoEntity)

    @Query("UPDATE saved_repos SET lastViewedAt = :timestamp WHERE id = :id")
    suspend fun updateLastViewed(id: String, timestamp: Long)

    @Query("UPDATE saved_repos SET updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateUpdatedAt(id: String, updatedAt: String)
}
