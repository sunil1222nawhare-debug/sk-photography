package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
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

class StudioRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeEnquiries(userId: String): Flow<List<Enquiry>> = flow {
        require(userId.isNotBlank()) { "Authenticated userId is required" }
        val path = "users/$userId/enquiries"
        emitAll(
            db.collection("users").document(userId).collection("enquiries")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Enquiry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun submitEnquiry(
        customerName: String,
        phone: String,
        email: String?,
        serviceCategory: String,
        eventDate: String?,
        albumSheets: Int,
        estimatedAmountInr: Int,
        message: String?
    ): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/enquiries"
        return try {
            val uid = requireUserId()
            val cleanName = customerName.trim()
            val cleanPhone = phone.trim()
            val cleanEmail = email?.trim()?.takeIf { it.isNotEmpty() }
            val cleanCategory = serviceCategory.trim()
            val cleanDate = eventDate?.trim()?.takeIf { it.isNotEmpty() }
            val cleanMessage = message?.trim()?.takeIf { it.isNotEmpty() }

            require(cleanName.length in 2..80) { "Please enter your full name (2–80 characters)." }
            require(cleanPhone.length in 7..20) { "Please enter a valid phone number." }
            require(cleanEmail == null || cleanEmail.length <= 120) { "Email address is too long." }
            require(cleanCategory.length in 2..60) { "Please select a service." }
            require(cleanDate == null || cleanDate.length <= 40) { "Event date text is too long." }
            require(albumSheets in 0..500) { "Album sheets must be between 0 and 500." }
            require(estimatedAmountInr in 0..5_000_000) { "Estimated amount is out of range." }
            require(cleanMessage == null || cleanMessage.length <= 1000) { "Notes must be 1000 characters or fewer." }

            val docRef = db.collection("users").document(uid).collection("enquiries").document()
            docPath = docRef.path

            val rawPayload = mutableMapOf<String, Any?>(
                "userId" to uid,
                "customerName" to cleanName,
                "phone" to cleanPhone,
                "email" to cleanEmail,
                "serviceCategory" to cleanCategory,
                "eventDate" to cleanDate,
                "albumSheets" to albumSheets,
                "estimatedAmountInr" to estimatedAmountInr,
                "message" to cleanMessage,
                "status" to EnquiryStatus.PENDING.name,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            @Suppress("UNCHECKED_CAST")
            val payload = rawPayload.filterValues { it != null } as Map<String, Any>

            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun cancelEnquiry(enquiryId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/enquiries/$enquiryId"
        return try {
            val uid = requireUserId()
            require(enquiryId.isNotBlank()) { "Enquiry ID must not be blank." }
            val docRef = db.collection("users").document(uid)
                .collection("enquiries").document(enquiryId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "status" to EnquiryStatus.CANCELLED.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observeGalleryItems(userId: String): Flow<List<GalleryItem>> = flow {
        require(userId.isNotBlank()) { "Authenticated userId is required" }
        val path = "users/$userId/gallery_items"
        emitAll(
            db.collection("users").document(userId).collection("gallery_items")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        GalleryItem::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addGalleryItem(
        title: String,
        category: String,
        imageUrl: String,
        caption: String?
    ): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/gallery_items"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim()
            val cleanUrl = imageUrl.trim()
            val cleanCaption = caption?.trim()?.takeIf { it.isNotEmpty() }

            require(cleanTitle.length in 2..80) { "Photo title must be 2–80 characters." }
            require(category in StudioCatalog.CLOUD_GALLERY_CATEGORIES) { "Invalid gallery category." }
            require(
                cleanUrl.length in 10..600 &&
                    (cleanUrl.startsWith("https://") || cleanUrl.startsWith("http://"))
            ) { "Please provide a valid http:// or https:// photo URL." }
            require(cleanCaption == null || cleanCaption.length <= 300) { "Caption must be 300 characters or fewer." }

            val docRef = db.collection("users").document(uid).collection("gallery_items").document()
            docPath = docRef.path

            val rawPayload = mutableMapOf<String, Any?>(
                "userId" to uid,
                "title" to cleanTitle,
                "category" to category,
                "imageUrl" to cleanUrl,
                "caption" to cleanCaption,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            @Suppress("UNCHECKED_CAST")
            val payload = rawPayload.filterValues { it != null } as Map<String, Any>

            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteGalleryItem(itemId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/gallery_items/$itemId"
        return try {
            val uid = requireUserId()
            require(itemId.isNotBlank()) { "Gallery item ID must not be blank." }
            val docRef = db.collection("users").document(uid)
                .collection("gallery_items").document(itemId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeStudioLocation(userId: String): Flow<StudioSetting?> = flow {
        require(userId.isNotBlank()) { "Authenticated userId is required" }
        val path = "users/$userId/studio_settings/$LOCATION_DOC_ID"
        emitAll(
            db.collection("users").document(userId)
                .collection("studio_settings").document(LOCATION_DOC_ID)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            StudioSetting::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveStudioLocation(
        addressLine: String,
        city: String,
        mapsQuery: String,
        studioHours: String?
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/studio_settings/$LOCATION_DOC_ID"
        return try {
            val uid = requireUserId()
            val cleanAddress = addressLine.trim()
            val cleanCity = city.trim()
            val cleanQuery = mapsQuery.trim().ifEmpty { "$cleanAddress, $cleanCity" }
            val cleanHours = studioHours?.trim()?.takeIf { it.isNotEmpty() }

            require(cleanAddress.length in 2..250) { "Address must be 2–250 characters." }
            require(cleanCity.length in 2..80) { "City must be 2–80 characters." }
            require(cleanQuery.length in 2..300) { "Maps search query must be 2–300 characters." }
            require(cleanHours == null || cleanHours.length <= 100) { "Studio hours must be 100 characters or fewer." }

            val docRef = db.collection("users").document(uid)
                .collection("studio_settings").document(LOCATION_DOC_ID)
            docPath = docRef.path

            val existingSnap = docRef.get().await()
            if (existingSnap.exists()) {
                val updateMap = mutableMapOf<String, Any?>(
                    "addressLine" to cleanAddress,
                    "city" to cleanCity,
                    "mapsQuery" to cleanQuery,
                    "studioHours" to cleanHours,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                @Suppress("UNCHECKED_CAST")
                docRef.update(updateMap.filterValues { it != null } as Map<String, Any>).await()
            } else {
                val createMap = mutableMapOf<String, Any?>(
                    "userId" to uid,
                    "addressLine" to cleanAddress,
                    "city" to cleanCity,
                    "mapsQuery" to cleanQuery,
                    "studioHours" to cleanHours,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                @Suppress("UNCHECKED_CAST")
                docRef.set(createMap.filterValues { it != null } as Map<String, Any>).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    companion object {
        const val LOCATION_DOC_ID = "location"
    }
}
