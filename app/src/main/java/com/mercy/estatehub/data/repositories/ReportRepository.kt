package com.mercy.estatehub.data.repositories

import com.google.firebase.firestore.FirebaseFirestore
import com.mercy.estatehub.data.model.Report
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

class ReportRepository {
    private val db = FirebaseFirestore.getInstance()

    fun getReportsFlow(): Flow<List<Report>> = callbackFlow {
        val listener = db.collection("reports")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(Report::class.java)?.copy(reportId = doc.id)
                    }
                    trySend(list)
                }
            }
        awaitClose { listener.remove() }
    }

    suspend fun addReport(report: Report): String {
        val docRef = db.collection("reports").document()
        val item = report.copy(reportId = docRef.id)
        try {
            withTimeoutOrNull(5000) {
                docRef.set(item).await()
            }
        } catch (_: Exception) {}
        return docRef.id
    }

    suspend fun updateReportStatus(reportId: String, status: String) {
        try {
            withTimeoutOrNull(5000) {
                db.collection("reports").document(reportId)
                    .update("status", status)
                    .await()
            }
        } catch (_: Exception) {}
    }
}
