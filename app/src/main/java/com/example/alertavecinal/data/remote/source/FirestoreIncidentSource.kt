package com.example.alertavecinal.data.remote.source

import com.example.alertavecinal.data.remote.dto.IncidentDto
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreIncidentSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val incidentsCollection = firestore.collection("incidents")

    fun observeRemoteIncidents(): Flow<List<IncidentDto>> = callbackFlow {
        val listener = incidentsCollection
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val dtos = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(IncidentDto::class.java)?.copy(id = doc.id)
                    }
                    trySend(dtos)
                }
            }
        awaitClose { listener.remove() }
    }

    suspend fun saveIncident(dto: IncidentDto) {
        incidentsCollection.document(dto.id).set(dto).await()
    }

    suspend fun toggleVote(incidentId: String, userId: String) {
        val docRef = incidentsCollection.document(incidentId)
        firestore.runTransaction { transaction ->
            val snapshot = transaction.get(docRef)
            val usersList = snapshot.get("confirmedByUserIds") as? List<*> ?: emptyList<Any>()
            val stringUsers = usersList.filterIsInstance<String>()

            if (stringUsers.contains(userId)) {
                transaction.update(docRef, "confirmedByUserIds", FieldValue.arrayRemove(userId))
            } else {
                transaction.update(docRef, "confirmedByUserIds", FieldValue.arrayUnion(userId))
            }
            null
        }.await()
    }

    suspend fun updateStatus(incidentId: String, newStatus: String) {
        incidentsCollection.document(incidentId)
            .update("status", newStatus)
            .await()
    }
}
