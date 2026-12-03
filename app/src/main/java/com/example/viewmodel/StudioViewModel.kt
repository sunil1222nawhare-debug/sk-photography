package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Enquiry
import com.example.data.GalleryItem
import com.example.data.StudioCatalog
import com.example.data.StudioRepository
import com.example.data.StudioSetting
import com.example.data.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BookingFormState(
    val customerName: String = "",
    val phone: String = "",
    val email: String = "",
    val selectedService: String = StudioCatalog.services.first().title,
    val eventDate: String = "",
    val includeAlbumSheets: Boolean = false,
    val albumSheets: Int = 30,
    val message: String = "",
    val isSubmitting: Boolean = false,
    val feedbackMessage: String? = null,
    val isError: Boolean = false
) {
    val estimatedAlbumTotalInr: Int
        get() = if (includeAlbumSheets) albumSheets * StudioCatalog.ALBUM_SHEET_PRICE_INR else 0
}

class StudioViewModel(
    private val repository: StudioRepository,
    private val currentUserId: String,
    defaultUserName: String = "",
    defaultUserEmail: String = ""
) : ViewModel() {

    private val _selectedGalleryFilter = MutableStateFlow("All")
    val selectedGalleryFilter: StateFlow<String> = _selectedGalleryFilter.asStateFlow()

    private val _albumCalculatorSheets = MutableStateFlow(30)
    val albumCalculatorSheets: StateFlow<Int> = _albumCalculatorSheets.asStateFlow()

    private val _bookingForm = MutableStateFlow(
        BookingFormState(
            customerName = defaultUserName,
            email = defaultUserEmail
        )
    )
    val bookingForm: StateFlow<BookingFormState> = _bookingForm.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    val enquiriesState: StateFlow<UiState<List<Enquiry>>> = repository.observeEnquiries(currentUserId)
        .map<List<Enquiry>, UiState<List<Enquiry>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing enquiries", rootError)
            emit(UiState.Error(rootError.message ?: "Unable to load your enquiries"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val cloudGalleryState: StateFlow<UiState<List<GalleryItem>>> = repository.observeGalleryItems(currentUserId)
        .map<List<GalleryItem>, UiState<List<GalleryItem>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing gallery items", rootError)
            emit(UiState.Error(rootError.message ?: "Unable to load cloud gallery"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val studioLocationState: StateFlow<UiState<StudioSetting?>> = repository.observeStudioLocation(currentUserId)
        .map<StudioSetting?, UiState<StudioSetting?>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing studio location", rootError)
            emit(UiState.Error(rootError.message ?: "Unable to load studio address"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    fun selectGalleryFilter(filter: String) {
        _selectedGalleryFilter.value = filter
    }

    fun updateAlbumCalculatorSheets(sheets: Int) {
        _albumCalculatorSheets.value = sheets.coerceIn(5, 200)
    }

    fun prepareBooking(serviceTitle: String, albumSheets: Int = 0) {
        val isAlbumOrder = albumSheets > 0 || serviceTitle.contains("Album", ignoreCase = true)
        _bookingForm.update { current ->
            current.copy(
                selectedService = serviceTitle,
                includeAlbumSheets = isAlbumOrder,
                albumSheets = if (albumSheets > 0) albumSheets.coerceIn(5, 500) else current.albumSheets,
                feedbackMessage = null,
                isError = false
            )
        }
    }

    fun updateBookingForm(transform: (BookingFormState) -> BookingFormState) {
        _bookingForm.update { state ->
            transform(state).copy(feedbackMessage = null, isError = false)
        }
    }

    fun submitBookingEnquiry() {
        val form = _bookingForm.value
        if (form.isSubmitting) return

        val name = form.customerName.trim()
        val phone = form.phone.trim()
        if (name.length < 2) {
            _bookingForm.update {
                it.copy(feedbackMessage = "Please enter your full name.", isError = true)
            }
            return
        }
        if (phone.length < 7) {
            _bookingForm.update {
                it.copy(feedbackMessage = "Please enter a valid mobile number.", isError = true)
            }
            return
        }

        _bookingForm.update { it.copy(isSubmitting = true, feedbackMessage = null, isError = false) }
        viewModelScope.launch {
            val sheets = if (form.includeAlbumSheets) form.albumSheets else 0
            val estimated = sheets * StudioCatalog.ALBUM_SHEET_PRICE_INR
            val result = repository.submitEnquiry(
                customerName = name,
                phone = phone,
                email = form.email,
                serviceCategory = form.selectedService,
                eventDate = form.eventDate,
                albumSheets = sheets,
                estimatedAmountInr = estimated,
                message = form.message
            )
            result.fold(
                onSuccess = {
                    _bookingForm.update { current ->
                        current.copy(
                            eventDate = "",
                            message = "",
                            isSubmitting = false,
                            feedbackMessage = "Enquiry submitted! Sunil Nawhare will connect with you shortly.",
                            isError = false
                        )
                    }
                    _snackbarMessage.value = "Booking enquiry saved to SK Photography"
                },
                onFailure = { error ->
                    _bookingForm.update { current ->
                        current.copy(
                            isSubmitting = false,
                            feedbackMessage = error.localizedMessage ?: "Failed to submit enquiry.",
                            isError = true
                        )
                    }
                }
            )
        }
    }

    fun cancelEnquiry(enquiryId: String) {
        viewModelScope.launch {
            repository.cancelEnquiry(enquiryId).fold(
                onSuccess = { _snackbarMessage.value = "Enquiry cancelled" },
                onFailure = { err ->
                    _snackbarMessage.value = err.localizedMessage ?: "Could not cancel enquiry"
                }
            )
        }
    }

    fun addCloudGalleryPhoto(
        title: String,
        category: String,
        imageUrl: String,
        caption: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        viewModelScope.launch {
            repository.addGalleryItem(title, category, imageUrl, caption).fold(
                onSuccess = {
                    _snackbarMessage.value = "Photo added to cloud gallery"
                    onResult(true, null)
                },
                onFailure = { err ->
                    onResult(false, err.localizedMessage ?: "Could not add photo")
                }
            )
        }
    }

    fun deleteCloudGalleryPhoto(itemId: String) {
        viewModelScope.launch {
            repository.deleteGalleryItem(itemId).fold(
                onSuccess = { _snackbarMessage.value = "Cloud photo removed" },
                onFailure = { err ->
                    _snackbarMessage.value = err.localizedMessage ?: "Could not remove photo"
                }
            )
        }
    }

    fun saveStudioAddress(
        addressLine: String,
        city: String,
        mapsQuery: String,
        studioHours: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        viewModelScope.launch {
            repository.saveStudioLocation(addressLine, city, mapsQuery, studioHours).fold(
                onSuccess = {
                    _snackbarMessage.value = "Studio address saved"
                    onResult(true, null)
                },
                onFailure = { err ->
                    onResult(false, err.localizedMessage ?: "Could not save studio address")
                }
            )
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    private companion object {
        const val TAG = "StudioViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
