package com.example.jather.data

import android.content.Context
import com.example.jather.data.local.JathrDatabase
import com.example.jather.data.local.SubscriptionDao
import com.example.jather.data.local.UserSubscriptionEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

object SubscriptionRepository {

    private lateinit var dao: SubscriptionDao
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _isLoaded = MutableStateFlow(false)
    val isLoaded: StateFlow<Boolean> = _isLoaded.asStateFlow()

    fun init(context: Context) {
        if (::dao.isInitialized) return
        dao = JathrDatabase.getInstance(context).subscriptionDao()
        scope.launch {
            if (dao.countSubscriptions() == 0) {
                defaultSubscriptionEntities().forEach { dao.insertUserSubscription(it) }
            }
            _isLoaded.value = true
        }
    }

    fun observeUserSubscriptions(clientId: String): Flow<List<UserSubscriptionEntity>> {
        return dao.observeUserSubscriptions(clientId)
    }

    suspend fun saveSubscription(subscription: UserSubscriptionEntity) {
        dao.insertUserSubscription(subscription)
    }

    private fun defaultSubscriptionEntities(): List<UserSubscriptionEntity> {
        val clientId = DemoData.CURRENT_CLIENT_ID.toString()
        val sdf = SimpleDateFormat("yyyy/MM/dd", Locale.US)

        val cal = Calendar.getInstance()
        val currentYear = cal.get(Calendar.YEAR)

        // sub1: Active subscription starting 1 month ago, ending in 2 months
        val cal1Start = Calendar.getInstance().apply { add(Calendar.MONTH, -1) }
        val cal1End = Calendar.getInstance().apply { add(Calendar.MONTH, 2) }
        val sub1Start = sdf.format(cal1Start.time)
        val sub1End = sdf.format(cal1End.time)

        // sub2: Expired subscription from 6 months ago to 5 months ago
        val cal2Start = Calendar.getInstance().apply { add(Calendar.MONTH, -6) }
        val cal2End = Calendar.getInstance().apply { add(Calendar.MONTH, -5) }
        val sub2Start = sdf.format(cal2Start.time)
        val sub2End = sdf.format(cal2End.time)

        // sub3: Expired trial subscription from 8 months ago
        val cal3Start = Calendar.getInstance().apply { add(Calendar.MONTH, -8) }
        val cal3End = Calendar.getInstance().apply { add(Calendar.MONTH, -8); add(Calendar.DAY_OF_MONTH, 7) }
        val sub3Start = sdf.format(cal3Start.time)
        val sub3End = sdf.format(cal3End.time)

        return listOf(
            UserSubscriptionEntity(
                id = "sub_1",
                clientId = clientId,
                packageId = "standard",
                packageName = "الباقة المتقدمة - 3 شهور",
                startDate = sub1Start,
                endDate = sub1End,
                price = 300.0,
                status = "نشط 🟢",
                isActive = true,
                invoiceNumber = "INV-$currentYear-0501",
            ),
            UserSubscriptionEntity(
                id = "sub_2",
                clientId = clientId,
                packageId = "basic",
                packageName = "الباقة الأساسية",
                startDate = sub2Start,
                endDate = sub2End,
                price = 150.0,
                status = "منتهي 🔴",
                isActive = false,
                invoiceNumber = "INV-${currentYear - 1}-0401",
            ),
            UserSubscriptionEntity(
                id = "sub_3",
                clientId = clientId,
                packageId = "trial",
                packageName = "الباقة التجريبية الأسبوعية",
                startDate = sub3Start,
                endDate = sub3End,
                price = 50.0,
                status = "منتهي 🔴",
                isActive = false,
                invoiceNumber = "INV-${currentYear - 1}-0320",
            ),
        )
    }
}
