package com.mercy.estatehub.data.repositories

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.mercy.estatehub.data.model.User
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

class AuthRepository {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()

    val currentUser: FirebaseUser?
        get() = auth.currentUser

    suspend fun registerUser(
        fullName: String,
        email: String,
        phone: String,
        password: String,
        role: String
    ): User {
        val authResult = auth.createUserWithEmailAndPassword(email, password).await()
        val firebaseUser = authResult.user ?: throw IllegalStateException("Firebase registration failed.")

        val user = User(
            uid = firebaseUser.uid,
            fullName = fullName,
            email = email,
            phone = phone,
            role = role,
            profileImage = "",
            isActive = true,
            createdAt = System.currentTimeMillis()
        )

        // Attempt Firestore write with a 5-second timeout so registration never hangs
        try {
            withTimeoutOrNull(5000) {
                db.collection("users")
                    .document(firebaseUser.uid)
                    .set(user)
                    .await()
            }
        } catch (_: Exception) {}

        return user
    }

    suspend fun loginUser(email: String, password: String): User {
        val authResult = auth.signInWithEmailAndPassword(email, password).await()
        val firebaseUser = authResult.user ?: throw IllegalStateException("Authentication failed.")

        var userFromDb: User? = null
        try {
            withTimeoutOrNull(5000) {
                val doc = db.collection("users").document(firebaseUser.uid).get().await()
                userFromDb = doc.toObject(User::class.java)
            }
        } catch (_: Exception) {}

        if (userFromDb != null) {
            if (!userFromDb!!.isActive) {
                auth.signOut()
                throw IllegalStateException("Your account has been deactivated by an administrator.")
            }
            return userFromDb!!
        }

        // Infer role fallback if document read was missing/delayed
        val inferredRole = when {
            email.contains("admin", ignoreCase = true) -> "ADMIN"
            email.contains("agent", ignoreCase = true) -> "AGENT"
            else -> "SEEKER"
        }

        val fallbackUser = User(
            uid = firebaseUser.uid,
            fullName = if (!firebaseUser.displayName.isNull_or_empty()) firebaseUser.displayName!! else email.substringBefore("@"),
            email = email,
            role = inferredRole,
            isActive = true
        )

        // Try writing fallback document asynchronously
        try {
            db.collection("users").document(firebaseUser.uid).set(fallbackUser)
        } catch (_: Exception) {}

        return fallbackUser
    }

    suspend fun getCurrentUserProfile(): User? {
        val uid = auth.currentUser?.uid ?: return null
        return try {
            withTimeoutOrNull(5000) {
                val doc = db.collection("users").document(uid).get().await()
                doc.toObject(User::class.java)
            }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun updateUserProfile(
        uid: String,
        fullName: String,
        email: String,
        phone: String,
        profileImage: String = ""
    ) {
        val updates = mutableMapOf<String, Any>(
            "fullName" to fullName,
            "email" to email,
            "phone" to phone
        )
        if (profileImage.isNotEmpty()) {
            updates["profileImage"] = profileImage
        }

        try {
            withTimeoutOrNull(5000) {
                db.collection("users").document(uid).set(updates, SetOptions.merge()).await()
            }
        } catch (_: Exception) {}
    }

    suspend fun resetPassword(email: String) {
        auth.sendPasswordResetEmail(email).await()
    }

    fun getUsersFlow(): Flow<List<User>> = callbackFlow {
        val listener = db.collection("users")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val usersList = snapshot.documents.mapNotNull { it.toObject(User::class.java) }
                    trySend(usersList)
                }
            }
        awaitClose { listener.remove() }
    }

    suspend fun toggleUserStatus(uid: String, isActive: Boolean) {
        try {
            db.collection("users").document(uid)
                .update("isActive", isActive)
                .await()
        } catch (_: Exception) {}
    }

    fun logout() {
        auth.signOut()
    }
}

private fun String?.isNull_or_empty(): Boolean = this == null || this.isEmpty()
