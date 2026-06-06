package dev.alsatianconsulting.gitvanity.data.local.dao

import androidx.room.*
import dev.alsatianconsulting.gitvanity.data.local.entity.CachedApiDataEntity

@Dao
interface CachedApiDataDao {
    @Query("SELECT * FROM cached_api_data WHERE repoId = :repoId AND endpoint = :endpoint")
    suspend fun getCachedData(repoId: String, endpoint: String): CachedApiDataEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(data: CachedApiDataEntity)

    @Query("DELETE FROM cached_api_data WHERE repoId = :repoId")
    suspend fun deleteForRepo(repoId: String)
}
