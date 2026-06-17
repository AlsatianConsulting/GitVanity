package dev.alsatianconsulting.gitvanity.data.api.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GitHubUser(
    val login: String,
    val name: String? = null,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    @SerialName("html_url") val htmlUrl: String? = null
)

@Serializable
data class RepoDetails(
    val id: Long,
    val name: String,
    @SerialName("full_name") val fullName: String,
    val description: String? = null,
    @SerialName("html_url") val htmlUrl: String,
    val private: Boolean,
    val fork: Boolean,
    @SerialName("stargazers_count") val stargazersCount: Int,
    @SerialName("watchers_count") val watchersCount: Int,
    @SerialName("forks_count") val forksCount: Int,
    @SerialName("open_issues_count") val openIssuesCount: Int,
    val language: String? = null,
    @SerialName("default_branch") val defaultBranch: String,
    @SerialName("created_at") val createdAt: String,
    @SerialName("updated_at") val updatedAt: String,
    @SerialName("pushed_at") val pushedAt: String? = null,
    val size: Int,
    val visibility: String? = null,
    val license: RepoLicense? = null
)

@Serializable
data class RepoLicense(
    val name: String,
    @SerialName("spdx_id") val spdxId: String? = null
)

@Serializable
data class ForkResponse(
    val id: Long,
    @SerialName("full_name") val fullName: String,
    val owner: GitHubUser? = null,
    @SerialName("stargazers_count") val stargazersCount: Int = 0,
    @SerialName("forks_count") val forksCount: Int = 0,
    @SerialName("created_at") val createdAt: String,
    @SerialName("html_url") val htmlUrl: String
)

@Serializable
data class TrafficView(
    val timestamp: String,
    val count: Int,
    val uniques: Int
)

@Serializable
data class TrafficViews(
    val count: Int,
    val uniques: Int,
    val views: List<TrafficView>
)

@Serializable
data class TrafficClone(
    val timestamp: String,
    val count: Int,
    val uniques: Int
)

@Serializable
data class TrafficClones(
    val count: Int,
    val uniques: Int,
    val clones: List<TrafficClone>
)

@Serializable
data class PopularPath(
    val path: String,
    val title: String,
    val count: Int,
    val uniques: Int
)

@Serializable
data class PopularReferrer(
    val referrer: String,
    val count: Int,
    val uniques: Int
)

@Serializable
data class CommitActivity(
    val days: List<Int>,
    val total: Int,
    val week: Long
)

@Serializable
data class ContributorWeek(
    val w: Long,
    val a: Int,
    val d: Int,
    val c: Int
)

@Serializable
data class Contributor(
    val total: Int,
    val weeks: List<ContributorWeek>,
    val author: GitHubUser? = null
)

@Serializable
data class CommunityProfile(
    @SerialName("health_percentage") val healthPercentage: Int,
    val description: String? = null,
    val documentation: String? = null,
    val files: CommunityFiles,
    @SerialName("updated_at") val updatedAt: String? = null
)

@Serializable
data class CommunityFiles(
    @SerialName("code_of_conduct") val codeOfConduct: CommunityFile? = null,
    val contributing: CommunityFile? = null,
    val license: CommunityFile? = null,
    val readme: CommunityFile? = null,
    @SerialName("issue_template") val issueTemplate: CommunityFile? = null,
    @SerialName("pull_request_template") val pullRequestTemplate: CommunityFile? = null
)

@Serializable
data class CommunityFile(
    val name: String? = null,
    val url: String? = null,
    @SerialName("html_url") val htmlUrl: String? = null
)
