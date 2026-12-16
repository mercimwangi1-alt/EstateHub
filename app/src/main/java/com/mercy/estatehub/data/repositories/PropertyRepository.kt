package com.mercy.estatehub.data.repositories

import com.google.firebase.firestore.FirebaseFirestore
import com.mercy.estatehub.data.model.Property
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

class PropertyRepository {
    private val db = FirebaseFirestore.getInstance()

    fun getPropertiesFlow(): Flow<List<Property>> = callbackFlow {
        val listener = db.collection("properties")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val properties = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(Property::class.java)?.copy(propertyId = doc.id)
                    }
                    trySend(properties)
                }
            }
        awaitClose { listener.remove() }
    }

    suspend fun addProperty(property: Property): String {
        val docRef = if (property.propertyId.isNotBlank()) {
            db.collection("properties").document(property.propertyId)
        } else {
            db.collection("properties").document()
        }

        val updatedProperty = property.copy(propertyId = docRef.id)
        try {
            withTimeoutOrNull(5000) {
                docRef.set(updatedProperty).await()
            }
        } catch (_: Exception) {}
        return docRef.id
    }

    suspend fun updateProperty(property: Property) {
        if (property.propertyId.isBlank()) return
        try {
            withTimeoutOrNull(5000) {
                db.collection("properties").document(property.propertyId)
                    .set(property)
                    .await()
            }
        } catch (_: Exception) {}
    }

    suspend fun updatePropertyStatus(propertyId: String, status: String, rejectionReason: String = "") {
        try {
            withTimeoutOrNull(5000) {
                db.collection("properties").document(propertyId)
                    .update(
                        mapOf(
                            "status" to status,
                            "rejectionReason" to rejectionReason
                        )
                    )
                    .await()
            }
        } catch (_: Exception) {}
    }

    suspend fun togglePropertyActive(propertyId: String, active: Boolean) {
        try {
            withTimeoutOrNull(5000) {
                db.collection("properties").document(propertyId)
                    .update("active", active)
                    .await()
            }
        } catch (_: Exception) {}
    }
}
