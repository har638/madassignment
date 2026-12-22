package com.example.q5retrofit

import retrofit2.http.GET

// Each function is one web service endpoint
interface ApiService {
    @GET("users")
    suspend fun getUsers(): List<User>
}
