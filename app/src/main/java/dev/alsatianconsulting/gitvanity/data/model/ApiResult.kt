package dev.alsatianconsulting.gitvanity.data.model

sealed class ApiResult<out T> {
    object Loading : ApiResult<Nothing>()
    data class Success<T>(val data: T, val fromCache: Boolean = false) : ApiResult<T>()
    data class Error(val message: String) : ApiResult<Nothing>()
    object Generating : ApiResult<Nothing>()
    object Forbidden : ApiResult<Nothing>()
    object NotFound : ApiResult<Nothing>()
}
