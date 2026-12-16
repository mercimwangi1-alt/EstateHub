package com.mercy.estatehub.data.repositories

import com.google.firebase.firestore.FirebaseFirestore
import com.mercy.estatehub.data.model.Appointment
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

class AppointmentRepository {
    private val db = FirebaseFirestore.getInstance()

    fun getAppointmentsFlow(): Flow<List<Appointment>> = callbackFlow {
        val listener = db.collection("appointments")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(Appointment::class.java)?.copy(appointmentId = doc.id)
                    }
                    trySend(list)
                }
            }
        awaitClose { listener.remove() }
    }

    suspend fun addAppointment(appointment: Appointment): String {
        val docRef = db.collection("appointments").document()
        val item = appointment.copy(appointmentId = docRef.id)
        try {
            withTimeoutOrNull(5000) {
                docRef.set(item).await()
            }
        } catch (_: Exception) {}
        return docRef.id
    }

    suspend fun updateAppointmentStatus(appointmentId: String, status: String) {
        try {
            withTimeoutOrNull(5000) {
                db.collection("appointments").document(appointmentId)
                    .update("status", status)
                    .await()
            }
        } catch (_: Exception) {}
    }
}
