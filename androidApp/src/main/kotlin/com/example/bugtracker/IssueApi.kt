package com.example.bugtracker

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

data class IssueDto(
    val id: String,
    val title: String,
    val description: String,
    val priority: String,
    val status: String,
    val createdAt: Long,
    val updatedAt: Long
)

fun IssueEntity.toDto() = IssueDto(
    id, title, description, priority.name, status.name, createdAt, updatedAt
)

fun IssueDto.toEntity() = IssueEntity(
    id = id, title = title, description = description,
    priority = Priority.valueOf(priority), status = Status.valueOf(status),
    createdAt = createdAt, updatedAt = updatedAt, syncState = SyncState.SYNCED
)

interface IssueApi {
    @GET("issues")
    suspend fun getIssues(): List<IssueDto>

    @POST("issues")
    suspend fun createIssue(@Body issue: IssueDto): IssueDto

    @PUT("issues/{id}")
    suspend fun updateIssue(@Path("id") id: String, @Body issue: IssueDto): IssueDto

    @DELETE("issues/{id}")
    suspend fun deleteIssue(@Path("id") id: String)
}

object ApiClient {
    val api: IssueApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://example.com/api/")   // replace with your backend URL
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(IssueApi::class.java)
    }
}