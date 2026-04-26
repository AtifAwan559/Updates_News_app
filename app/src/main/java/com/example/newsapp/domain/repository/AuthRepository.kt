package com.example.newsapp.domain.repository

import com.example.newsapp.domain.model.User
import com.example.newsapp.domain.model.UserRole

interface AuthRepository {
    suspend fun signIn(email: String, password: String): Result<User>
    suspend fun signUp(username: String, email: String, password: String, role: UserRole): Result<User>
    suspend fun logout()
}
