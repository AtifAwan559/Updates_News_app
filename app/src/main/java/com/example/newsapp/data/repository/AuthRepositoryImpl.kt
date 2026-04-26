package com.example.newsapp.data.repository

import com.example.newsapp.domain.model.User
import com.example.newsapp.domain.model.UserRole
import com.example.newsapp.domain.repository.AuthRepository
import com.example.newsapp.utils.SessionManager
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val sessionManager: SessionManager
) : AuthRepository {

    private val mockUsers = mutableListOf<Triple<String, String, User>>(
        Triple("admin@news.com", "admin123", User("1", "Admin", "admin@news.com", UserRole.ADMIN)),
        Triple("user@news.com", "user123", User("2", "User", "user@news.com", UserRole.USER))
    )

    override suspend fun signIn(email: String, password: String): Result<User> {
        val userEntry = mockUsers.find { it.first == email && it.second == password }
        return if (userEntry != null) {
            sessionManager.login(userEntry.third)
            Result.success(userEntry.third)
        } else {
            Result.failure(Exception("Invalid email or password"))
        }
    }

    override suspend fun signUp(username: String, email: String, password: String, role: UserRole): Result<User> {
        if (mockUsers.any { it.first == email }) {
            return Result.failure(Exception("User already exists"))
        }
        val newUser = User(
            id = (mockUsers.size + 1).toString(),
            username = username,
            email = email,
            role = role
        )
        mockUsers.add(Triple(email, password, newUser))
        sessionManager.login(newUser)
        return Result.success(newUser)
    }

    override suspend fun logout() {
        sessionManager.logout()
    }
}
