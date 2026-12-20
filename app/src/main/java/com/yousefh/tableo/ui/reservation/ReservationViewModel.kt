package com.yousefh.tableo.ui.reservation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.yousefh.tableo.core.diagnostics.CrashReporter
import com.yousefh.tableo.core.network.ApiErrorCodes
import com.yousefh.tableo.core.network.ApiFailure
import com.yousefh.tableo.core.network.NetworkResult
import com.yousefh.tableo.core.time.CairoClock
import com.yousefh.tableo.data.repository.ReservationRepository
import com.yousefh.tableo.data.repository.RestaurantRepository
import com.yousefh.tableo.domain.model.AvailabilitySlot
import com.yousefh.tableo.domain.model.ReservationConfirmation
import com.yousefh.tableo.domain.model.Restaurant
import com.yousefh.tableo.domain.validation.ReservationValidator
import com.yousefh.tableo.notifications.FcmTokenProvider
import com.yousefh.tableo.ui.navigation.ReservationRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject

data class ReservationUiState(
    val restaurant: Restaurant? = null,
    val isLoadingRestaurant: Boolean = true,
    val selectedDate: LocalDate = CairoClock.today(),
    val guestCount: Int = 2,
    val slots: List<AvailabilitySlot> = emptyList(),
    val selectedSlotId: String? = null,
    val isLoadingSlots: Boolean = false,
    val slotsErrorMessage: String? = null,
    val customerName: String = "",
    val customerPhone: String = "",
    val nameError: String? = null,
    val phoneError: String? = null,
    val isSubmitting: Boolean = false,
    val submissionErrorMessage: String? = null,
    val canRetrySubmission: Boolean = false,
) {
    val maxGuests: Int get() = (restaurant?.maxGuests ?: 10).coerceAtLeast(1)
    val selectedSlot: AvailabilitySlot? get() = slots.firstOrNull { it.slotId == selectedSlotId }
}

sealed interface ReservationEvent {
    data class Confirmed(val confirmation: ReservationConfirmation) : ReservationEvent
    data class RestaurantUnavailable(val message: String) : ReservationEvent
}

@HiltViewModel
class ReservationViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val restaurantRepository: RestaurantRepository,
    private val reservationRepository: ReservationRepository,

    private val fcmTokenProvider: FcmTokenProvider,
    private val crashReporter: CrashReporter,
) : ViewModel() {

    private val restaurantId: String = savedStateHandle.toRoute<ReservationRoute>().restaurantId

    private val _uiState = MutableStateFlow(ReservationUiState())
    val uiState: StateFlow<ReservationUiState> = _uiState.asStateFlow()

    private val _events = Channel<ReservationEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var availabilityJob: Job? = null

    private var pendingIdempotencyKey: String?
        get() = savedStateHandle[KEY_IDEMPOTENCY]
        set(value) { savedStateHandle[KEY_IDEMPOTENCY] = value }

    private var pendingPayloadFingerprint: String?
        get() = savedStateHandle[KEY_PAYLOAD_FINGERPRINT]
        set(value) { savedStateHandle[KEY_PAYLOAD_FINGERPRINT] = value }

    init {
        observeRestaurant()
        refreshRestaurantDetails()
        loadAvailability(debounceMs = 0L)
    }

    private fun observeRestaurant() {
        viewModelScope.launch {
            restaurantRepository.observeRestaurant(restaurantId).collect { restaurant ->
                if (restaurant != null) {
                    val clampedGuests = _uiState.value.guestCount.coerceIn(1, restaurant.maxGuests.coerceAtLeast(1))
                    val guestsChanged = clampedGuests != _uiState.value.guestCount
                    _uiState.update {
                        it.copy(
                            restaurant = restaurant,
                            isLoadingRestaurant = false,
                            guestCount = clampedGuests,
                        )
                    }
                    if (guestsChanged) {
                        loadAvailability(debounceMs = 0L)
                    }
                }
            }
        }
    }

    private fun refreshRestaurantDetails() {
        viewModelScope.launch {
            when (val result = restaurantRepository.refreshRestaurant(restaurantId)) {
                is NetworkResult.Success -> {
                    _uiState.update { it.copy(isLoadingRestaurant = false) }
                }
                is NetworkResult.Failure -> {
                    _uiState.update { it.copy(isLoadingRestaurant = false) }
                    val error = result.error
                    if (error is ApiFailure.Http &&
                        error.httpCode == 404 &&
                        error.errorCode == ApiErrorCodes.RESTAURANT_NOT_FOUND
                    ) {
                        _events.send(
                            ReservationEvent.RestaurantUnavailable("This restaurant is currently unavailable.")
                        )
                    }
                }
            }
        }
    }

    fun onGuestCountChanged(newCount: Int) {
        val max = _uiState.value.maxGuests
        val safeCount = newCount.coerceIn(1, max)
        if (safeCount == _uiState.value.guestCount) return

        _uiState.update {
            it.copy(
                guestCount = safeCount,
                submissionErrorMessage = null,
                canRetrySubmission = false,
            )
        }
        loadAvailability(debounceMs = 250L)
    }

    fun onDateSelected(newDate: LocalDate) {
        if (newDate == _uiState.value.selectedDate) return
        _uiState.update {
            it.copy(
                selectedDate = newDate,
                selectedSlotId = null,
                submissionErrorMessage = null,
                canRetrySubmission = false,
            )
        }
        loadAvailability(debounceMs = 0L)
    }

    fun onSlotSelected(slotId: String) {
        _uiState.update {
            it.copy(
                selectedSlotId = slotId,
                submissionErrorMessage = null,
                canRetrySubmission = false,
            )
        }
    }

    fun onCustomerNameChanged(value: String) {
        _uiState.update {
            it.copy(
                customerName = value,
                nameError = if (it.nameError != null) ReservationValidator.validateName(value) else null,
                submissionErrorMessage = null,
                canRetrySubmission = false,
            )
        }
    }

    fun onCustomerPhoneChanged(value: String) {
        _uiState.update {
            it.copy(
                customerPhone = value,
                phoneError = if (it.phoneError != null) ReservationValidator.validatePhone(value) else null,
                submissionErrorMessage = null,
                canRetrySubmission = false,
            )
        }
    }

    fun refreshAvailability() {
        loadAvailability(debounceMs = 0L)
    }

    private fun loadAvailability(debounceMs: Long) {
        availabilityJob?.cancel()
        availabilityJob = viewModelScope.launch {
            if (debounceMs > 0L) delay(debounceMs)

            val state = _uiState.value
            val apiDate = CairoClock.toApiDate(state.selectedDate)

            _uiState.update {
                it.copy(
                    isLoadingSlots = true,
                    slotsErrorMessage = null,
                )
            }

            when (
                val result = reservationRepository.getAvailability(
                    restaurantId = restaurantId,
                    apiDate = apiDate,
                    guests = state.guestCount,
                )
            ) {
                is NetworkResult.Success -> {
                    val slots = result.data
                    _uiState.update { current ->
                        val preservedSelection = current.selectedSlotId
                            ?.takeIf { selected -> slots.any { it.slotId == selected } }
                        current.copy(
                            slots = slots,
                            selectedSlotId = preservedSelection ?: slots.firstOrNull()?.slotId,
                            isLoadingSlots = false,
                            slotsErrorMessage = null,
                        )
                    }
                }
                is NetworkResult.Failure -> {
                    val error = result.error
                    if (error is ApiFailure.Http &&
                        error.httpCode == 404 &&
                        error.errorCode == ApiErrorCodes.RESTAURANT_NOT_FOUND
                    ) {
                        _events.send(
                            ReservationEvent.RestaurantUnavailable("This restaurant is currently unavailable.")
                        )
                        return@launch
                    }

                    _uiState.update {
                        it.copy(
                            slots = emptyList(),
                            selectedSlotId = null,
                            isLoadingSlots = false,
                            slotsErrorMessage = error.toAvailabilityErrorMessage(),
                        )
                    }
                }
            }
        }
    }

    fun submitReservation() {
        val current = _uiState.value
        if (current.isSubmitting) return

        val slotId = current.selectedSlotId
        if (slotId.isNullOrBlank()) {
            _uiState.update {
                it.copy(
                    submissionErrorMessage = "Please select an available time slot.",
                    canRetrySubmission = false,
                )
            }
            return
        }

        val nameError = ReservationValidator.validateName(current.customerName)
        val phoneError = ReservationValidator.validatePhone(current.customerPhone)
        if (nameError != null || phoneError != null) {
            _uiState.update {
                it.copy(
                    nameError = nameError,
                    phoneError = phoneError,
                )
            }
            return
        }

        if (!ReservationValidator.isGuestCountValid(current.guestCount, current.maxGuests)) {
            _uiState.update {
                it.copy(
                    submissionErrorMessage = "Guest count must be between 1 and ${current.maxGuests}.",
                    canRetrySubmission = false,
                )
            }
            return
        }

        val trimmedName = current.customerName.trim()
        val trimmedPhone = current.customerPhone.trim()
        val fingerprint = "$slotId|${current.guestCount}|$trimmedName|$trimmedPhone"

        val idempotencyKey = if (pendingIdempotencyKey != null && pendingPayloadFingerprint == fingerprint) {
            pendingIdempotencyKey!!
        } else {
            UUID.randomUUID().toString().also { newKey ->
                pendingIdempotencyKey = newKey
                pendingPayloadFingerprint = fingerprint
            }
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    submissionErrorMessage = null,
                    canRetrySubmission = false,
                )
            }

            val optionalFcmToken = fcmTokenProvider.getTokenOrNull()

            when (
                val result = reservationRepository.createReservation(
                    idempotencyKey = idempotencyKey,
                    slotId = slotId,
                    guestCount = current.guestCount,
                    customerName = trimmedName,
                    customerPhone = trimmedPhone,
                    fcmToken = optionalFcmToken,
                )
            ) {
                is NetworkResult.Success -> {
                    clearPendingIdempotencyKey()
                    _uiState.update { it.copy(isSubmitting = false) }
                    _events.send(ReservationEvent.Confirmed(result.data))
                }
                is NetworkResult.Failure -> {
                    handleSubmissionFailure(result.error)
                }
            }
        }
    }

    private suspend fun handleSubmissionFailure(error: ApiFailure) {
        when (error) {
            is ApiFailure.Network -> {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        submissionErrorMessage = "Connection interrupted. Tap Retry to confirm your booking safely.",
                        canRetrySubmission = true,
                    )
                }
            }

            is ApiFailure.Http -> {
                when {
                    error.httpCode == 429 || error.errorCode == ApiErrorCodes.RATE_LIMIT_EXCEEDED -> {
                        val waitText = error.retryAfterSeconds?.let { " ($it s)" }.orEmpty()
                        _uiState.update {
                            it.copy(
                                isSubmitting = false,
                                submissionErrorMessage = "Too many requests. Please wait a moment$waitText and tap Retry.",
                                canRetrySubmission = true,
                            )
                        }
                    }

                    error.httpCode in 500..599 -> {
                        _uiState.update {
                            it.copy(
                                isSubmitting = false,
                                submissionErrorMessage = "Something went wrong. Tap Retry to confirm your booking safely.",
                                canRetrySubmission = true,
                            )
                        }
                    }

                    error.errorCode == ApiErrorCodes.INSUFFICIENT_CAPACITY -> {
                        clearPendingIdempotencyKey()
                        _uiState.update {
                            it.copy(
                                isSubmitting = false,
                                selectedSlotId = null,
                                submissionErrorMessage = "Not enough seats left for this time. Please choose another slot.",
                                canRetrySubmission = false,
                            )
                        }
                        loadAvailability(debounceMs = 0L)
                    }

                    error.errorCode == ApiErrorCodes.SLOT_UNAVAILABLE ||
                            error.errorCode == ApiErrorCodes.SLOT_NOT_FOUND -> {
                        clearPendingIdempotencyKey()
                        _uiState.update {
                            it.copy(
                                isSubmitting = false,
                                selectedSlotId = null,
                                submissionErrorMessage = "This time slot is no longer available. Please choose another time.",
                                canRetrySubmission = false,
                            )
                        }
                        loadAvailability(debounceMs = 0L)
                    }

                    error.errorCode == ApiErrorCodes.IDEMPOTENCY_KEY_CONFLICT -> {
                        clearPendingIdempotencyKey()
                        _uiState.update {
                            it.copy(
                                isSubmitting = false,
                                submissionErrorMessage = "Booking details changed since the previous attempt. Please verify and submit again.",
                                canRetrySubmission = false,
                            )
                        }
                    }

                    error.httpCode == 404 && error.errorCode == ApiErrorCodes.RESTAURANT_NOT_FOUND -> {
                        clearPendingIdempotencyKey()
                        _uiState.update { it.copy(isSubmitting = false) }
                        _events.send(
                            ReservationEvent.RestaurantUnavailable("This restaurant is currently unavailable.")
                        )
                    }

                    else -> {
                        _uiState.update {
                            it.copy(
                                isSubmitting = false,
                                submissionErrorMessage = error.serverMessage
                                    ?: "Please check your booking details and try again.",
                                canRetrySubmission = false,
                            )
                        }
                    }
                }
            }

            is ApiFailure.Unexpected -> {
                crashReporter.recordNonFatal("reservation_unexpected", error.cause)
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        submissionErrorMessage = "Unexpected response from server. Please try again.",
                        canRetrySubmission = false,
                    )
                }
            }
        }
    }

    private fun clearPendingIdempotencyKey() {
        pendingIdempotencyKey = null
        pendingPayloadFingerprint = null
    }

    private fun ApiFailure.toAvailabilityErrorMessage(): String = when (this) {
        is ApiFailure.Network -> "No internet connection. Live availability requires a connection."
        is ApiFailure.Http -> when (httpCode) {
            429 -> "Too many requests. Please wait a moment and retry."
            in 500..599 -> "Server unavailable. Tap retry to load times."
            else -> serverMessage ?: "Could not load available times."
        }
        is ApiFailure.Unexpected -> "Could not load available times."
    }

    companion object {
        private const val KEY_IDEMPOTENCY = "pending_idempotency_key"
        private const val KEY_PAYLOAD_FINGERPRINT = "pending_payload_fingerprint"
    }
}