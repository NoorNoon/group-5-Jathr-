package com.example.jather.data

import com.example.jather.data.local.AppointmentEntity
import com.example.jather.data.local.UserSubscriptionEntity
import com.example.jather.ui.screens.SubscriptionPackage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AppointmentDraft(
    val specialistId: String,
    val specialistName: String,
    val sessionType: String,
    val appointmentDate: String,
    val appointmentTime: String,
    val notes: String = "",
    val price: Double = 150.0,
)

sealed interface CheckoutItem {
    data class PackageCheckout(val pkg: SubscriptionPackage) : CheckoutItem
    data class AppointmentCheckout(val draft: AppointmentDraft) : CheckoutItem
}

object BookingCheckoutStore {

    private val _currentCheckout = MutableStateFlow<CheckoutItem?>(null)
    val currentCheckout: StateFlow<CheckoutItem?> = _currentCheckout.asStateFlow()

    private val _lastConfirmedAppointment = MutableStateFlow<AppointmentEntity?>(null)
    val lastConfirmedAppointment: StateFlow<AppointmentEntity?> = _lastConfirmedAppointment.asStateFlow()

    private val _lastConfirmedSubscription = MutableStateFlow<UserSubscriptionEntity?>(null)
    val lastConfirmedSubscription: StateFlow<UserSubscriptionEntity?> = _lastConfirmedSubscription.asStateFlow()

    fun selectPackage(pkg: SubscriptionPackage) {
        _currentCheckout.value = CheckoutItem.PackageCheckout(pkg)
    }

    fun selectAppointmentDraft(draft: AppointmentDraft) {
        _currentCheckout.value = CheckoutItem.AppointmentCheckout(draft)
    }

    fun setConfirmedAppointment(appointment: AppointmentEntity) {
        _lastConfirmedAppointment.value = appointment
    }

    fun setConfirmedSubscription(subscription: UserSubscriptionEntity) {
        _lastConfirmedSubscription.value = subscription
    }

    fun clearCheckout() {
        _currentCheckout.value = null
    }
}
