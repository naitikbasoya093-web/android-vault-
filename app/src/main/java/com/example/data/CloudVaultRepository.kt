package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CloudVaultRepository(private val db: FirebaseFirestore) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing cloud vault.")
    }

    fun observeProfile(): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun upsertProfile(
        displayName: String,
        email: String
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            path = ref.path
            val snapshot = ref.get().await()
            val cleanName = displayName.trim().take(100)
            val cleanEmail = email.trim().take(150)

            if (!snapshot.exists()) {
                val createMap = mapOf<String, Any>(
                    "userId" to uid,
                    "displayName" to cleanName,
                    "email" to cleanEmail,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(createMap).await()
            } else {
                val updateMap = mapOf<String, Any>(
                    "displayName" to cleanName,
                    "email" to cleanEmail,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.update(updateMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeDocuments(): Flow<List<CloudVaultDocument>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/documents"
        emitAll(
            db.collection("users").document(uid).collection("documents")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudVaultDocument::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun upsertDocument(doc: VaultDocument): Result<String> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/documents"
        return try {
            val uid = requireUserId()
            val col = db.collection("users").document(uid).collection("documents")
            val existingId = doc.cloudId.takeIf { it.isNotBlank() }
            val ref = if (existingId != null) col.document(existingId) else col.document()
            path = ref.path

            val safeTitle = doc.title.trim().ifBlank { doc.type.displayName }.take(120)
            val safeType = doc.type.name.take(50)
            val safeHolder = doc.holderName.trim().take(120)
            val safePrimary = doc.primaryNumber.trim().take(80)
            val safeSecondary = doc.secondaryInfo.trim().take(200)
            val safeExtra = doc.extraInfo.trim().take(200)
            val safeIssue = doc.issueDate.trim().take(40)
            val safeExpiry = doc.expiryDate.trim().take(40)
            val safeNotes = doc.notes.trim().take(1000)

            val snap = if (existingId != null) ref.get().await() else null
            if (snap != null && snap.exists()) {
                val updatePayload = mapOf<String, Any>(
                    "typeName" to safeType,
                    "title" to safeTitle,
                    "holderName" to safeHolder,
                    "primaryNumber" to safePrimary,
                    "secondaryInfo" to safeSecondary,
                    "extraInfo" to safeExtra,
                    "issueDate" to safeIssue,
                    "expiryDate" to safeExpiry,
                    "notes" to safeNotes,
                    "favorite" to doc.isFavorite,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.update(updatePayload).await()
            } else {
                val createPayload = mapOf<String, Any>(
                    "userId" to uid,
                    "typeName" to safeType,
                    "title" to safeTitle,
                    "holderName" to safeHolder,
                    "primaryNumber" to safePrimary,
                    "secondaryInfo" to safeSecondary,
                    "extraInfo" to safeExtra,
                    "issueDate" to safeIssue,
                    "expiryDate" to safeExpiry,
                    "notes" to safeNotes,
                    "favorite" to doc.isFavorite,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(createPayload).await()
            }
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleFavorite(cloudId: String, favorite: Boolean): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/documents/$cloudId"
        return try {
            val uid = requireUserId()
            require(cloudId.isNotBlank()) { "Document cloud ID cannot be blank" }
            val ref = db.collection("users").document(uid).collection("documents").document(cloudId)
            path = ref.path
            ref.update(
                mapOf(
                    "favorite" to favorite,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteDocument(cloudId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/documents/$cloudId"
        return try {
            val uid = requireUserId()
            if (cloudId.isBlank()) return Result.success(Unit)
            val ref = db.collection("users").document(uid).collection("documents").document(cloudId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAllUserDocuments(): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/documents"
        return try {
            val uid = requireUserId()
            val col = db.collection("users").document(uid).collection("documents")
            path = col.path
            val snap = col.get().await()
            for (doc in snap.documents) {
                doc.reference.delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
