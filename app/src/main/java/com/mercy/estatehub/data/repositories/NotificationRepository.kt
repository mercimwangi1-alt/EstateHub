package com.mercy.estatehub.data.repositories

import com.google.firebase.firestore.FirebaseFirestore
import com.mercy.estatehub.data.model.AppNotification
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

class NotificationRepository {
    private val db = FirebaseFirestore.getInstance()

    fun getNotificationsFlow(): Flow<List<AppNotification>> = callbackFlow {
        val listener = db.collection("notifications")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(AppNotification::class.java)?.copy(notificationId = doc.id)
                    }
                    trySend(list)
                }
            }
        awaitClose { listener.remove() }
    }

    suspend fun addNotification(notification: AppNotification): String {
        val docRef = db.collection("notifications").document()
        val item = notification.copy(notificationId = docRef.id)
        try {
            withTimeoutOrNull(5000) {
                docRef.set(item).await()
            }
        } catch (_: Exception) {}
        return docRef.id
    }

    suspend fun markAsRead(notificationId: String) {
        try {
            withTimeoutOrNull(5000) {
                db.collection("notifications").document(notificationId)
                    .update("isRead", true)
                    .await()
            }
        } catch (_: Exception) {}
    }

    suspend fun markAllAsRead(notifications: List<AppNotification>) {
        try {
            withTimeoutOrNull(5000) {
                val batch = db.batch()
                notifications.forEach { notif ->
                    if (!notif.isRead && notif.notificationId.isNotBlank()) {
                        val ref = db.collection("notifications").document(notif.notificationId)
                        batch.update(ref, "isRead", true)
                    }
                }
                batch.commit().await()
            }
        } catch (_: Exception) {}
    }
}
