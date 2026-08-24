package dev.alsatianconsulting.gitvanity.data.api

import dev.alsatianconsulting.gitvanity.data.api.models.*
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface GitHubApi {
    @GET("user")
    suspend fun getAuthenticatedUser(): Response<GitHubUser>

    @GET("user/repos")
    suspend fun getUserRepos(
        @Query("per_page") perPage: Int = 100,
        @Query("page") page: Int = 1,
        @Query("sort") sort: String = "updated",
        @Query("affiliation") affiliation: String = "owner,collaborator,organization_member"
    ): Response<List<RepoResponse>>

    @GET("repos/{owner}/{repo}")
    suspend fun getRepoDetails(
        @Path("owner") owner: String,
        @Path("repo") repo: String
    ): Response<RepoDetails>

    @GET("repos/{owner}/{repo}/releases/latest")
    suspend fun getLatestRelease(
        @Path("owner") owner: String,
        @Path("repo") repo: String
    ): Response<LatestReleaseResponse>

    @GET("repos/{owner}/{repo}/traffic/views")
    suspend fun getTrafficViews(
        @Path("owner") owner: String,
        @Path("repo") repo: String
    ): Response<TrafficViews>

    @GET("repos/{owner}/{repo}/traffic/clones")
    suspend fun getTrafficClones(
        @Path("owner") owner: String,
        @Path("repo") repo: String
    ): Response<TrafficClones>

    @GET("repos/{owner}/{repo}/traffic/popular/paths")
    suspend fun getPopularPaths(
        @Path("owner") owner: String,
        @Path("repo") repo: String
    ): Response<List<PopularPath>>

    @GET("repos/{owner}/{repo}/traffic/popular/referrers")
    suspend fun getPopularReferrers(
        @Path("owner") owner: String,
        @Path("repo") repo: String
    ): Response<List<PopularReferrer>>

    @GET("repos/{owner}/{repo}/stats/commit_activity")
    suspend fun getCommitActivity(
        @Path("owner") owner: String,
        @Path("repo") repo: String
    ): Response<List<CommitActivity>>

    @GET("repos/{owner}/{repo}/stats/contributors")
    suspend fun getContributors(
        @Path("owner") owner: String,
        @Path("repo") repo: String
    ): Response<List<Contributor>>

    @GET("repos/{owner}/{repo}/languages")
    suspend fun getLanguages(
        @Path("owner") owner: String,
        @Path("repo") repo: String
    ): Response<Map<String, Long>>

    @GET("repos/{owner}/{repo}/community/profile")
    suspend fun getCommunityProfile(
        @Path("owner") owner: String,
        @Path("repo") repo: String
    ): Response<CommunityProfile>

    @GET("repos/{owner}/{repo}/forks")
    suspend fun getForks(
        @Path("owner") owner: String,
        @Path("repo") repo: String,
        @Query("sort") sort: String = "newest",
        @Query("per_page") perPage: Int = 30
    ): Response<List<ForkResponse>>

    @GET("repos/{owner}/{repo}/stargazers")
    suspend fun getStargazers(
        @Path("owner") owner: String,
        @Path("repo") repo: String,
        @Query("per_page") perPage: Int = 100,
        @Query("page") page: Int = 1
    ): Response<List<GitHubUser>>

    @GET("repos/{owner}/{repo}/subscribers")
    suspend fun getWatchers(
        @Path("owner") owner: String,
        @Path("repo") repo: String,
        @Query("per_page") perPage: Int = 100,
        @Query("page") page: Int = 1
    ): Response<List<GitHubUser>>
}
