package dev.alsatianconsulting.gitvanity.data.local.entity

import androidx.room.Entity

@Entity(tableName = "cached_api_data", primaryKeys = ["repoId", "endpoint"])
data class CachedApiDataEntity(
    val repoId: String,
    val endpoint: String,
    val data: String,
    val fetchedAt: Long
)
