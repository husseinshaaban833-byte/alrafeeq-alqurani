package com.example.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.ResponseBody
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

data class GitHubRepo(
    val id: Long,
    val fullName: String,
    val ownerLogin: String,
    val description: String,
    val htmlUrl: String,
    val language: String,
    val stars: Int,
    val forks: Int,
    val isPrivate: Boolean,
    val licenseName: String,
    val updatedAt: String
)

data class GitHubUser(
    val login: String,
    val name: String,
    val bio: String,
    val htmlUrl: String,
    val publicRepos: Int,
    val followers: Int
)

data class GitHubGist(
    val id: String,
    val description: String,
    val htmlUrl: String,
    val isPublic: Boolean,
    val createdAt: String,
    val fileNames: List<String>
)

interface GitHubApi {
    @GET("search/repositories")
    suspend fun searchRepositories(
        @Query("q") query: String,
        @Query("sort") sort: String = "stars",
        @Query("order") order: String = "desc",
        @Query("per_page") perPage: Int = 20,
        @Header("Authorization") authHeader: String? = null
    ): ResponseBody

    @GET("user")
    suspend fun getAuthenticatedUser(
        @Header("Authorization") authHeader: String
    ): ResponseBody

    @GET("user/repos")
    suspend fun getUserRepositories(
        @Header("Authorization") authHeader: String,
        @Query("sort") sort: String = "updated",
        @Query("per_page") perPage: Int = 20
    ): ResponseBody

    @GET("gists")
    suspend fun getUserGists(
        @Header("Authorization") authHeader: String,
        @Query("per_page") perPage: Int = 10
    ): ResponseBody

    @POST("gists")
    suspend fun createGist(
        @Header("Authorization") authHeader: String,
        @Body body: RequestBody
    ): ResponseBody
}

class GitHubRepository {

    private val api: GitHubApi by lazy {
        val client = OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val req = chain.request().newBuilder()
                    .header("Accept", "application/vnd.github+json")
                    .header("X-GitHub-Api-Version", "2022-11-28")
                    .header("User-Agent", "QuranCompanionAndroid/1.0")
                    .build()
                chain.proceed(req)
            }
            .build()
        Retrofit.Builder()
            .baseUrl("https://api.github.com/")
            .client(client)
            .build()
            .create(GitHubApi::class.java)
    }

    private fun formatAuthHeader(token: String?): String? {
        val clean = token?.trim().orEmpty()
        return if (clean.isNotEmpty()) "Bearer $clean" else null
    }

    private fun mapGitHubError(e: Exception): Exception {
        if (e is HttpException) {
            val msg = when (e.code()) {
                401 -> "رمز الوصول الشخصي غير صالح أو منتهي الصلاحية"
                403 -> "تم رفض الطلب أو تجاوز حد طلبات GitHub (Rate Limit)"
                404 -> "المورد المطلوب غير موجود على GitHub"
                422 -> "بيانات البحث أو الطلب غير صالحة"
                else -> "خطأ من خادم GitHub (${e.code()})"
            }
            return IllegalStateException(msg, e)
        }
        return e
    }

    suspend fun searchRepositories(
        query: String,
        token: String? = null
    ): Result<List<GitHubRepo>> = withContext(Dispatchers.IO) {
        try {
            val safeQuery = query.trim().ifBlank { "quran android" }
            val raw = api.searchRepositories(
                query = safeQuery,
                authHeader = formatAuthHeader(token)
            ).string()
            val items = JSONObject(raw).optJSONArray("items") ?: JSONArray()
            Result.success(parseRepoArray(items))
        } catch (e: Exception) {
            Result.failure(mapGitHubError(e))
        }
    }

    suspend fun fetchUserProfile(token: String): Result<GitHubUser> = withContext(Dispatchers.IO) {
        try {
            val auth = formatAuthHeader(token) ?: return@withContext Result.failure(
                IllegalArgumentException("يرجى إدخال رمز الوصول الشخصي (Personal Access Token)")
            )
            val raw = api.getAuthenticatedUser(auth).string()
            val obj = JSONObject(raw)
            Result.success(
                GitHubUser(
                    login = obj.optString("login", ""),
                    name = obj.optString("name", "").ifBlank { obj.optString("login", "") },
                    bio = obj.optString("bio", ""),
                    htmlUrl = obj.optString("html_url", "https://github.com"),
                    publicRepos = obj.optInt("public_repos", 0),
                    followers = obj.optInt("followers", 0)
                )
            )
        } catch (e: Exception) {
            Result.failure(mapGitHubError(e))
        }
    }

    suspend fun fetchUserRepos(token: String): Result<List<GitHubRepo>> = withContext(Dispatchers.IO) {
        try {
            val auth = formatAuthHeader(token) ?: return@withContext Result.success(emptyList())
            val raw = api.getUserRepositories(auth).string()
            Result.success(parseRepoArray(JSONArray(raw)))
        } catch (e: Exception) {
            Result.failure(mapGitHubError(e))
        }
    }

    suspend fun fetchUserGists(token: String): Result<List<GitHubGist>> = withContext(Dispatchers.IO) {
        try {
            val auth = formatAuthHeader(token) ?: return@withContext Result.success(emptyList())
            val raw = api.getUserGists(auth).string()
            val arr = JSONArray(raw)
            val list = (0 until arr.length()).map { idx ->
                parseGist(arr.getJSONObject(idx))
            }
            Result.success(list)
        } catch (e: Exception) {
            Result.failure(mapGitHubError(e))
        }
    }

    suspend fun createBackupGist(
        token: String,
        description: String,
        markdownContent: String,
        jsonContent: String,
        isPublic: Boolean = false
    ): Result<GitHubGist> = withContext(Dispatchers.IO) {
        try {
            val auth = formatAuthHeader(token) ?: return@withContext Result.failure(
                IllegalArgumentException("يرجى ربط حساب GitHub أولاً")
            )
            val payload = JSONObject().apply {
                put("description", description)
                put("public", isPublic)
                put(
                    "files",
                    JSONObject().apply {
                        put("quran_companion_backup.md", JSONObject().put("content", markdownContent))
                        put("quran_companion_backup.json", JSONObject().put("content", jsonContent))
                    }
                )
            }
            val body = payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
            val raw = api.createGist(auth, body).string()
            Result.success(parseGist(JSONObject(raw)))
        } catch (e: Exception) {
            Result.failure(mapGitHubError(e))
        }
    }

    private fun parseRepoArray(arr: JSONArray): List<GitHubRepo> {
        val list = ArrayList<GitHubRepo>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            val owner = obj.optJSONObject("owner")
            val license = obj.optJSONObject("license")
            list.add(
                GitHubRepo(
                    id = obj.optLong("id", i.toLong()),
                    fullName = obj.optString("full_name", ""),
                    ownerLogin = owner?.optString("login", "").orEmpty(),
                    description = obj.optString("description", "").let { if (it == "null") "" else it },
                    htmlUrl = obj.optString("html_url", "https://github.com"),
                    language = obj.optString("language", "").let { if (it == "null") "" else it },
                    stars = obj.optInt("stargazers_count", 0),
                    forks = obj.optInt("forks_count", 0),
                    isPrivate = obj.optBoolean("private", false),
                    licenseName = license?.optString("spdx_id", "").orEmpty().let { if (it == "null") "" else it },
                    updatedAt = obj.optString("updated_at", "").take(10)
                )
            )
        }
        return list
    }

    private fun parseGist(obj: JSONObject): GitHubGist {
        val filesObj = obj.optJSONObject("files")
        val names = mutableListOf<String>()
        filesObj?.keys()?.forEach { key -> names.add(key) }
        return GitHubGist(
            id = obj.optString("id", ""),
            description = obj.optString("description", "").let { if (it == "null") "" else it },
            htmlUrl = obj.optString("html_url", "https://gist.github.com"),
            isPublic = obj.optBoolean("public", false),
            createdAt = obj.optString("created_at", "").take(10),
            fileNames = names
        )
    }
}
