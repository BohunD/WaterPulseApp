package com.waterpulse.app.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.waterpulse.app.domain.models.User
import com.waterpulse.app.domain.repository.FirebaseDatabaseRepository
import kotlinx.coroutines.tasks.await

class FirebaseDatabaseRepositoryImpl : FirebaseDatabaseRepository {
    private val database = FirebaseDatabase.getInstance().reference
    private val auth = FirebaseAuth.getInstance()

    override suspend fun saveUserInfo(userInfo: User) {
        try {
            val currentUser = auth.currentUser
            if (currentUser != null) {
                val uid = currentUser.uid
                val userRef = database.child("users").child(uid)
                userRef.setValue(userInfo.copy(id = uid)).await()
            } else {
                throw Exception("User is not authenticated")
            }
        } catch (e: Exception) {
            throw Exception("Failed to save user info: ${e.message}")
        }
    }

    override suspend fun getUserInfo(userId: String): User? {
        return try {
            val userSnapshot = database.child("users").child(userId).get().await()
            userSnapshot.getValue(User::class.java)
        } catch (e: Exception) {
            throw Exception("Failed to retrieve user info: ${e.message}")
        }
    }
}
