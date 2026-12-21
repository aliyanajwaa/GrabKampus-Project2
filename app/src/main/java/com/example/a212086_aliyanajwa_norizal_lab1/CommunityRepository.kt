package com.example.a212086_aliyanajwa_norizal_project1

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

data class CommunityGig(
    val id: String = "",
    val posterName: String = "",
    val gigTitle: String = "",
    val campusLocation: String = "",
    val payRate: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

class CommunityRepository {
    private val db = FirebaseFirestore.getInstance()
    private val gigsCollection = db.collection("community_gigs")

    fun getCommunityGigs(): Flow<List<CommunityGig>> = callbackFlow {
        val listener = gigsCollection
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val items = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(CommunityGig::class.java)?.copy(id = doc.id)
                } ?: emptyList()
                trySend(items)
            }
        awaitClose { listener.remove() }
    }

    suspend fun postCommunityGig(gig: CommunityGig) {
        gigsCollection.add(gig).await()
    }
}