package dev.alsatianconsulting.gitvanity.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_repos")
data class SavedRepoEntity(
    @PrimaryKey val id: String,
    val owner: String,
    val name: String,
    val fullName: String,
    val isPrivate: Boolean,
    val addedAt: Long,
    val lastViewedAt: Long?,
    val updatedAt: String? = null
)
