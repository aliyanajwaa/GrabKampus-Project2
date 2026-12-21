package com.example.a212086_aliyanajwa_norizal_project1

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

data class RemotiveResponse(
    val jobs: List<RemoteJob>
)

data class RemoteJob(
    val id: Int,
    val title: String,
    val company_name: String,
    val category: String,
    val salary: String?
)

interface RemotiveApiService {
    @GET("api/remote-jobs")
    suspend fun getRemoteJobs(@Query("limit") limit: Int = 15): RemotiveResponse
}

object RetrofitInstance {
    val api: RemotiveApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://remotive.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RemotiveApiService::class.java)
    }
}