package dev.alsatianconsulting.gitvanity.data.repository

import dev.alsatianconsulting.gitvanity.data.api.GitHubApi
import dev.alsatianconsulting.gitvanity.data.api.models.*
import dev.alsatianconsulting.gitvanity.data.auth.AuthStore
import dev.alsatianconsulting.gitvanity.data.local.dao.CachedApiDataDao
import dev.alsatianconsulting.gitvanity.data.local.dao.SavedRepoDao
import dev.alsatianconsulting.gitvanity.data.local.entity.CachedApiDataEntity
import dev.alsatianconsulting.gitvanity.data.local.entity.SavedRepoEntity
import dev.alsatianconsulting.gitvanity.data.model.ApiResult
import dev.alsatianconsulting.gitvanity.data.model.SavedRepo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.SerializationException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import retrofit2.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GitHubInsightsRepository @Inject constructor(
    private val api: GitHubApi,
    private val savedRepoDao: SavedRepoDao,
    private val cachedApiDataDao: CachedApiDataDao,
    private val authStore: AuthStore,
    private val json: Json
) {
    val savedRepos: Flow<List<SavedRepo>> = savedRepoDao.getAllRepos().map { list ->
        list.map { it.toDomain() }
    }

    suspend fun getRepoById(id: String): SavedRepo? = savedRepoDao.getRepoById(id)?.toDomain()

    suspend fun addRepo(repo: SavedRepo) = savedRepoDao.insertRepo(repo.toEntity())

    suspend fun deleteRepo(repo: SavedRepo) = savedRepoDao.deleteRepo(repo.toEntity())

    suspend fun updateLastViewed(id: String) =
        savedRepoDao.updateLastViewed(id, System.currentTimeMillis())

    suspend fun verifyToken(token: String): Boolean {
        return try {
            authStore.setToken(token)
            val response = api.getAuthenticatedUser()
            if (!response.isSuccessful) {
                authStore.clearToken()
                false
            } else true
        } catch (e: Exception) {
            authStore.clearToken()
            false
        }
    }

    suspend fun refreshUpdatedAt() {
        val updatedIds = mutableSetOf<String>()

        val bulkResult = getUserRepos()
        if (bulkResult is ApiResult.Success) {
            bulkResult.data.forEach { repo ->
                repo.updatedAt?.let {
                    savedRepoDao.updateUpdatedAt(repo.id.toString(), it)
                    updatedIds.add(repo.id.toString())
                }
            }
        }

        // Individually refresh any saved repos not covered by the bulk call
        savedRepoDao.getAllReposOnce()
            .filter { it.id !in updatedIds }
            .forEach { saved ->
                try {
                    val response = api.getRepoDetails(saved.owner, saved.name)
                    if (response.isSuccessful) {
                        response.body()?.updatedAt?.let {
                            savedRepoDao.updateUpdatedAt(saved.id, it)
                        }
                    }
                } catch (_: Exception) { }
            }
    }

    suspend fun getUserRepos(): ApiResult<List<RepoResponse>> {
        return try {
            val all = mutableListOf<RepoResponse>()
            var page = 1
            while (true) {
                val body = api.getUserRepos(page = page).body() ?: break
                all.addAll(body)
                if (body.size < 100) break
                page++
            }
            ApiResult.Success(all)
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "Failed to load repositories")
        }
    }

    suspend fun getRepoDetails(owner: String, repo: String, repoId: String): ApiResult<RepoDetails> {
        val result = fetchWithCache(repoId, "details/$owner/$repo") { api.getRepoDetails(owner, repo) }
        if (result is ApiResult.Success) {
            savedRepoDao.updateUpdatedAt(repoId, result.data.updatedAt)
        }
        return result
    }

    suspend fun getTrafficViews(owner: String, repo: String, repoId: String): ApiResult<TrafficViews> =
        fetchWithCache(repoId, "traffic/views/$owner/$repo") { api.getTrafficViews(owner, repo) }

    suspend fun getTrafficClones(owner: String, repo: String, repoId: String): ApiResult<TrafficClones> =
        fetchWithCache(repoId, "traffic/clones/$owner/$repo") { api.getTrafficClones(owner, repo) }

    suspend fun getPopularPaths(owner: String, repo: String, repoId: String): ApiResult<List<PopularPath>> =
        fetchWithCache(repoId, "traffic/paths/$owner/$repo") { api.getPopularPaths(owner, repo) }

    suspend fun getPopularReferrers(owner: String, repo: String, repoId: String): ApiResult<List<PopularReferrer>> =
        fetchWithCache(repoId, "traffic/referrers/$owner/$repo") { api.getPopularReferrers(owner, repo) }

    suspend fun getCommitActivity(owner: String, repo: String, repoId: String): ApiResult<List<CommitActivity>> =
        fetchWithCache(repoId, "stats/commit_activity/$owner/$repo") { api.getCommitActivity(owner, repo) }

    suspend fun getContributors(owner: String, repo: String, repoId: String): ApiResult<List<Contributor>> =
        fetchWithCache(repoId, "stats/contributors/$owner/$repo") { api.getContributors(owner, repo) }

    suspend fun getLanguages(owner: String, repo: String, repoId: String): ApiResult<Map<String, Long>> =
        fetchWithCache(repoId, "languages/$owner/$repo") { api.getLanguages(owner, repo) }

    suspend fun getCommunityProfile(owner: String, repo: String, repoId: String): ApiResult<CommunityProfile> =
        fetchWithCache(repoId, "community/$owner/$repo") { api.getCommunityProfile(owner, repo) }

    suspend fun getForks(owner: String, repo: String, repoId: String): ApiResult<List<ForkResponse>> =
        fetchWithCache(repoId, "forks/$owner/$repo") { api.getForks(owner, repo) }

    suspend fun getStargazers(owner: String, repo: String, repoId: String): ApiResult<List<GitHubUser>> =
        fetchWithCache(repoId, "stargazers/$owner/$repo") { api.getStargazers(owner, repo) }

    suspend fun getWatchers(owner: String, repo: String, repoId: String): ApiResult<List<GitHubUser>> =
        fetchWithCache(repoId, "watchers/$owner/$repo") { api.getWatchers(owner, repo) }

    private suspend inline fun <reified T> fetchWithCache(
        repoId: String,
        endpoint: String,
        crossinline apiCall: suspend () -> Response<T>
    ): ApiResult<T> {
        return try {
            val response = apiCall()
            when {
                response.code() == 202 -> {
                    val cached = cachedApiDataDao.getCachedData(repoId, endpoint)
                    if (cached != null) ApiResult.Success(json.decodeFromString(cached.data), fromCache = true)
                    else ApiResult.Generating
                }
                response.code() == 403 -> ApiResult.Forbidden
                response.code() == 404 -> ApiResult.NotFound
                response.isSuccessful -> {
                    val body = response.body()!!
                    cachedApiDataDao.insertOrUpdate(
                        CachedApiDataEntity(repoId, endpoint, json.encodeToString(body), System.currentTimeMillis())
                    )
                    ApiResult.Success(body)
                }
                else -> ApiResult.Error("HTTP ${response.code()}")
            }
        } catch (e: Exception) {
            val cached = cachedApiDataDao.getCachedData(repoId, endpoint)
            when {
                cached != null -> ApiResult.Success(json.decodeFromString(cached.data), fromCache = true)
                e is SerializationException -> ApiResult.Generating
                else -> ApiResult.Error(e.message ?: "Network error")
            }
        }
    }

    private fun SavedRepoEntity.toDomain() = SavedRepo(id, owner, name, fullName, isPrivate, addedAt, lastViewedAt, updatedAt)
    private fun SavedRepo.toEntity() = SavedRepoEntity(id, owner, name, fullName, isPrivate, addedAt, lastViewedAt, updatedAt)
}
