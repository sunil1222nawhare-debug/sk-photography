package com.example.data

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class EnquiryStatus {
    PENDING,
    CONFIRMED,
    CANCELLED;

    companion object {
        fun fromRaw(raw: String?): EnquiryStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

@Keep
@IgnoreExtraProperties
data class Enquiry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val customerName: String = "",
    val phone: String = "",
    val email: String = "",
    val serviceCategory: String = "",
    val eventDate: String = "",
    val albumSheets: Long = 0L,
    val estimatedAmountInr: Long = 0L,
    val message: String = "",
    val status: String = EnquiryStatus.PENDING.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedStatus(): EnquiryStatus = EnquiryStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class GalleryItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val category: String = "",
    val imageUrl: String = "",
    val caption: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudioSetting(
    @DocumentId val id: String = "",
    val userId: String = "",
    val addressLine: String = "",
    val city: String = "",
    val mapsQuery: String = "",
    val studioHours: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class PhotographyService(
    val id: String,
    val title: String,
    val shortTitle: String,
    val galleryCategory: String,
    val tagline: String,
    val description: String,
    val highlights: List<String>,
    @DrawableRes val imageRes: Int,
    val priceNote: String
)

data class ShowcasePhoto(
    val id: String,
    val title: String,
    val category: String,
    val galleryFilter: String,
    val subtitle: String,
    @DrawableRes val imageRes: Int? = null,
    val remoteUrl: String? = null,
    val cloudDocId: String? = null
)
