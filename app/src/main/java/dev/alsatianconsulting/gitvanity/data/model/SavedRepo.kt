package dev.alsatianconsulting.gitvanity.data.model

data class SavedRepo(
    val id: String,
    val owner: String,
    val name: String,
    val fullName: String,
    val isPrivate: Boolean,
    val addedAt: Long,
    val lastViewedAt: Long?,
    val updatedAt: String? = null
)
