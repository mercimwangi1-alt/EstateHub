package com.mercy.estatehub.data.repositories

import com.google.firebase.firestore.FirebaseFirestore
import com.mercy.estatehub.data.model.Enquiry
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

class EnquiryRepository {
    private val db = FirebaseFirestore.getInstance()

    fun getEnquiriesFlow(): Flow<List<Enquiry>> = callbackFlow {
        val listener = db.collection("enquiries")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(Enquiry::class.java)?.copy(enquiryId = doc.id)
                    }
                    trySend(list)
                }
            }
        awaitClose { listener.remove() }
    }

    suspend fun addEnquiry(enquiry: Enquiry): String {
        val docRef = db.collection("enquiries").document()
        val item = enquiry.copy(enquiryId = docRef.id)
        try {
            withTimeoutOrNull(5000) {
                docRef.set(item).await()
            }
        } catch (_: Exception) {}
        return docRef.id
    }

    suspend fun updateEnquiryStatus(enquiryId: String, status: String) {
        try {
            withTimeoutOrNull(5000) {
                db.collection("enquiries").document(enquiryId)
                    .update("status", status)
                    .await()
            }
        } catch (_: Exception) {}
    }
}
