package com.example.jather.data

import android.content.Context
import com.example.jather.data.local.JathrDatabase
import com.example.jather.data.local.SubscriptionPackageDao
import com.example.jather.data.local.SubscriptionPackageEntity
import com.example.jather.data.model.SubscriptionPackage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class PackageRepository(private val dao: SubscriptionPackageDao) {

    fun observePackages(): Flow<List<SubscriptionPackage>> {
        return dao.observePackages().map { entities ->
            entities.map { it.toModel() }
        }
    }

    suspend fun ensureDefaultPackages() {
        if (dao.countPackages() == 0) {
            dao.insertPackages(defaultPackageEntities())
        }
    }

    companion object {
        private lateinit var singletonDao: SubscriptionPackageDao
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        private val _packages = MutableStateFlow<List<SubscriptionPackage>>(emptyList())
        val packages: StateFlow<List<SubscriptionPackage>> = _packages.asStateFlow()

        private val _isLoaded = MutableStateFlow(false)
        val isLoaded: StateFlow<Boolean> = _isLoaded.asStateFlow()

        fun init(context: Context) {
            if (::singletonDao.isInitialized) return
            singletonDao = JathrDatabase.getInstance(context).subscriptionPackageDao()
            val repo = PackageRepository(singletonDao)
            scope.launch {
                repo.ensureDefaultPackages()
                repo.observePackages().collect { list ->
                    _packages.value = list
                    _isLoaded.value = true
                }
            }
        }
    }
}

fun SubscriptionPackageEntity.toModel(): SubscriptionPackage {
    return SubscriptionPackage(
        id = id,
        title = title,
        price = price,
        duration = duration,
        badge = badge,
        isRecommended = isRecommended,
        description = description,
        features = features.split("||").filter { it.isNotBlank() },
    )
}

fun defaultPackageEntities(): List<SubscriptionPackageEntity> {
    return listOf(
        SubscriptionPackageEntity(
            id = "basic",
            title = "الباقة الأساسية",
            price = 150.0,
            duration = "شهرياً",
            badge = "الأنسب للبداية",
            isRecommended = false,
            description = "مثالية للراغبين في البدء بتحسين نمط حياتهم الغذائي.",
            features = "خطة غذائية أسبوعية مخصصة||استشارة نصية واحدة شهرياً||متابعة الوزن والقياسات عبر التطبيق",
        ),
        SubscriptionPackageEntity(
            id = "standard",
            title = "الباقة المتقدمة",
            price = 300.0,
            duration = "شهرياً",
            badge = "⭐ الأكثر طلباً",
            isRecommended = true,
            description = "الخيار الأفضل للحصول على متابعة مستمرة ونتائج أسرع.",
            features = "خطة غذائية أسبوعية محدثة باستمرار||استشارتان عبر الاتصال الصوتي أو الفيديو||دعم وتواصل مباشر مع أخصائي التغذية||تقارير تحليل التقدم الأسبوعي",
        ),
        SubscriptionPackageEntity(
            id = "premium",
            title = "الباقة الشاملة",
            price = 500.0,
            duration = "شهرياً",
            badge = "👑 متابعة مكثفة",
            isRecommended = false,
            description = "تغطية كاملة ومتابعة يومية مكثفة مع كبار الأخصائيين.",
            features = "خطط غذائية مخصصة متكاملة مع الوصفات||استشارات أسبوعية مباشرة غير محدودة||تواصل مباشر على مدار الساعة||تصميم برامج رياضية مرافقة للخطة||مراجعة دقيقة للتحاليل والملفات الطبية",
        )
    )
}
