package com.example.jather.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.jather.data.AppointmentRepository
import com.example.jather.data.BookingCheckoutStore
import com.example.jather.data.CheckoutItem
import com.example.jather.data.DemoData
import com.example.jather.data.SubscriptionRepository
import com.example.jather.data.local.AppointmentEntity
import com.example.jather.data.local.UserSubscriptionEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class PaymentUiState(
    val selectedMethod: String = "mada",
    val cardHolderName: String = "",
    val cardNumber: String = "4532 •••• •••• 8892",
    val expiryDate: String = "08/27",
    val cvv: String = "321",
    val checkoutItem: CheckoutItem? = null,
    val serviceName: String = "",
    val specialistName: String = "",
    val priceAmount: Double = 150.0,
    val vatAmount: Double = 22.5,
    val totalAmount: Double = 172.5,
    val priceText: String = "150.00",
    val vatText: String = "22.50",
    val totalText: String = "172.50",
    val isProcessing: Boolean = false
)

class PaymentViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(PaymentUiState())
    val uiState: StateFlow<PaymentUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val clientName = AppointmentRepository.getClientName(AppointmentRepository.activeClientId())
                .takeIf { it != "عميل" }
                ?: DemoData.currentClientName
            _uiState.update { it.copy(cardHolderName = clientName) }
        }

        viewModelScope.launch {
            BookingCheckoutStore.currentCheckout.collect { item ->
                val serviceName = when (item) {
                    is CheckoutItem.PackageCheckout -> "اشتراك - ${item.pkg.title}"
                    is CheckoutItem.AppointmentCheckout -> "استشارة (${item.draft.sessionType})"
                    null -> "استشارة تغذية علاجية"
                }

                val specialistName = when (item) {
                    is CheckoutItem.PackageCheckout -> "أخصائي جذر المعتمد"
                    is CheckoutItem.AppointmentCheckout -> item.draft.specialistName
                    null -> DemoData.SPECIALIST_NAME
                }

                val price = when (item) {
                    is CheckoutItem.PackageCheckout -> item.pkg.price
                    is CheckoutItem.AppointmentCheckout -> item.draft.price
                    null -> 150.0
                }

                val vat = price * 0.15
                val total = price + vat

                val priceText = if ((price % 1.0) == 0.0) "${price.toInt()}.00" else "%.2f".format(price)
                val vatText = "%.2f".format(vat)
                val totalText = "%.2f".format(total)

                _uiState.update { currentState ->
                    currentState.copy(
                        checkoutItem = item,
                        serviceName = serviceName,
                        specialistName = specialistName,
                        priceAmount = price,
                        vatAmount = vat,
                        totalAmount = total,
                        priceText = priceText,
                        vatText = vatText,
                        totalText = totalText
                    )
                }
            }
        }
    }

    fun onSelectMethod(method: String) {
        _uiState.update { it.copy(selectedMethod = method) }
    }

    fun onCardHolderNameChange(name: String) {
        _uiState.update { it.copy(cardHolderName = name) }
    }

    fun onCardNumberChange(number: String) {
        _uiState.update { it.copy(cardNumber = number) }
    }

    fun onExpiryDateChange(expiry: String) {
        _uiState.update { it.copy(expiryDate = expiry) }
    }

    fun onCvvChange(cvv: String) {
        _uiState.update { it.copy(cvv = cvv) }
    }

    fun confirmPayment(onSuccess: () -> Unit) {
        _uiState.update { it.copy(isProcessing = true) }
        viewModelScope.launch {
            val currentState = _uiState.value
            val refNumber = "#JATHR-${(10000..99999).random()}"
            val clientId = AppointmentRepository.activeClientId()
            val nowCalendar = Calendar.getInstance()
            val dateFormatter = SimpleDateFormat("yyyy/MM/dd", Locale.US)
            val startDateStr = dateFormatter.format(nowCalendar.time)

            when (val item = currentState.checkoutItem) {
                is CheckoutItem.PackageCheckout -> {
                    val endCalendar = Calendar.getInstance().apply { time = nowCalendar.time }
                    if (item.pkg.id == "standard" || item.pkg.duration.contains("3")) {
                        endCalendar.add(Calendar.MONTH, 3)
                    } else if (item.pkg.duration.contains("أسبوع")) {
                        endCalendar.add(Calendar.WEEK_OF_YEAR, 1)
                    } else {
                        endCalendar.add(Calendar.MONTH, 1)
                    }
                    val endDateStr = dateFormatter.format(endCalendar.time)
                    val invoiceNum = "INV-${nowCalendar.get(Calendar.YEAR)}-${(1000..9999).random()}"

                    val sub = UserSubscriptionEntity(
                        id = "sub_${System.currentTimeMillis()}",
                        clientId = clientId,
                        packageId = item.pkg.id,
                        packageName = item.pkg.title,
                        startDate = startDateStr,
                        endDate = endDateStr,
                        price = item.pkg.price,
                        status = "نشط 🟢",
                        isActive = true,
                        invoiceNumber = invoiceNum,
                    )
                    SubscriptionRepository.saveSubscription(sub)
                    BookingCheckoutStore.setConfirmedSubscription(sub)

                    val appDateFormat = SimpleDateFormat("EEEE، d MMMM yyyy", Locale("ar"))
                    val appDateStr = appDateFormat.format(nowCalendar.time)
                    val app = AppointmentEntity(
                        id = "app_${System.currentTimeMillis()}",
                        referenceNumber = refNumber,
                        clientId = clientId,
                        specialistId = "1",
                        specialistName = "أخصائي جذر المعتمد",
                        sessionType = "اشتراك: ${item.pkg.title}",
                        appointmentDate = appDateStr,
                        appointmentTime = "05:00 مساءً",
                        notes = item.pkg.description,
                        price = currentState.priceAmount,
                        vat = currentState.vatAmount,
                        totalPrice = currentState.totalAmount,
                        paymentStatus = "PAID",
                    )
                    AppointmentRepository.saveAppointment(app)
                    BookingCheckoutStore.setConfirmedAppointment(app)
                }
                is CheckoutItem.AppointmentCheckout -> {
                    val app = AppointmentEntity(
                        id = "app_${System.currentTimeMillis()}",
                        referenceNumber = refNumber,
                        clientId = clientId,
                        specialistId = item.draft.specialistId,
                        specialistName = item.draft.specialistName,
                        sessionType = item.draft.sessionType,
                        appointmentDate = item.draft.appointmentDate,
                        appointmentTime = item.draft.appointmentTime,
                        notes = item.draft.notes,
                        price = currentState.priceAmount,
                        vat = currentState.vatAmount,
                        totalPrice = currentState.totalAmount,
                        paymentStatus = "PAID",
                    )
                    AppointmentRepository.saveAppointment(app)
                    BookingCheckoutStore.setConfirmedAppointment(app)
                }
                null -> {
                    val appDateFormat = SimpleDateFormat("EEEE، d MMMM yyyy", Locale("ar"))
                    val appDateStr = appDateFormat.format(nowCalendar.time)
                    val app = AppointmentEntity(
                        id = "app_${System.currentTimeMillis()}",
                        referenceNumber = refNumber,
                        clientId = clientId,
                        specialistId = "1",
                        specialistName = DemoData.SPECIALIST_NAME,
                        sessionType = "استشارة تغذية علاجية",
                        appointmentDate = appDateStr,
                        appointmentTime = "05:00 مساءً",
                        notes = "",
                        price = currentState.priceAmount,
                        vat = currentState.vatAmount,
                        totalPrice = currentState.totalAmount,
                        paymentStatus = "PAID",
                    )
                    AppointmentRepository.saveAppointment(app)
                    BookingCheckoutStore.setConfirmedAppointment(app)
                }
            }
            _uiState.update { it.copy(isProcessing = false) }
            onSuccess()
        }
    }
}
