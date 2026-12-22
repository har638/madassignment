package com.example.q5retrofit

// Model class: matches the JSON fields returned by the web service
data class User(
    val id: Int,
    val name: String,
    val email: String
)
