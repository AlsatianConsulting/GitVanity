package dev.alsatianconsulting.gitvanity.data.api

import dev.alsatianconsulting.gitvanity.data.auth.AuthStore
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthInterceptor @Inject constructor(
    private val authStore: AuthStore
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = authStore.getToken()
        val request = chain.request().newBuilder()
            .apply {
                if (token != null) addHeader("Authorization", "Bearer $token")
            }
            .addHeader("Accept", "application/vnd.github+json")
            .addHeader("X-GitHub-Api-Version", "2022-11-28")
            .build()
        return chain.proceed(request)
    }
}
