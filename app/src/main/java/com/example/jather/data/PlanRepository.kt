package com.example.jather.data

import android.content.Context
import com.example.jather.data.local.JathrDatabase
import com.example.jather.data.local.PlanDao
import com.example.jather.data.local.UserAccountDao
import com.example.jather.data.local.toDietPlan
import com.example.jather.data.local.toEntity
import com.example.jather.data.local.toMealEntities
import com.example.jather.data.model.Client
import com.example.jather.data.model.DietPlan
import com.example.jather.data.model.Meal
import com.example.jather.data.model.PlanStatus
import com.example.jather.data.model.WeekDay
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private fun normalizeName(name: String): String {
    return name.trim()
        .replace(Regex("\\s+"), " ")
        .replace('أ', 'ا').replace('إ', 'ا').replace('آ', 'ا')
        .replace('ة', 'ه')
        .replace('ى', 'ي')
}

fun findClientByName(name: String?, clients: List<Client>): Client? {
    if (name.isNullOrBlank()) return null
    val wanted = normalizeName(name)
    clients.find { normalizeName(it.name) == wanted }?.let { return it }
    val firstName = wanted.substringBefore(" ")
    val sameFirstName = clients.filter { normalizeName(it.name).substringBefore(" ") == firstName }
    return sameFirstName.singleOrNull()
}

fun accountClientId(userId: String): Int {
    return 1000 + (userId.hashCode() and 0x3FFFFFFF)
}

fun clientForAccount(userId: String, name: String, demoClients: List<Client>): Client {
    return findClientByName(name, demoClients) ?: Client(accountClientId(userId), name.trim())
}

fun mergeClients(demoClients: List<Client>, accounts: List<Pair<String, String>>): List<Client> {
    val registered = accounts.map { (userId, name) -> clientForAccount(userId, name, demoClients) }
    return (demoClients + registered).distinctBy { it.id }
}

object PlanRepository {

    const val CURRENT_CLIENT_ID = DemoData.CURRENT_CLIENT_ID

    private val demoClients = DemoData.clients.map { Client(it.id, it.name) }

    private val _clients = MutableStateFlow(demoClients)
    val clientsFlow: StateFlow<List<Client>> = _clients.asStateFlow()
    val clients: List<Client>
        get() = _clients.value

    private lateinit var dao: PlanDao
    private lateinit var accountDao: UserAccountDao
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _plans = MutableStateFlow<List<DietPlan>>(emptyList())
    val plans: StateFlow<List<DietPlan>> = _plans.asStateFlow()

    private val _isLoaded = MutableStateFlow(false)
    val isLoaded: StateFlow<Boolean> = _isLoaded.asStateFlow()

    private var lastLocalMealId = 0

    fun init(context: Context) {
        if (::dao.isInitialized) return
        val database = JathrDatabase.getInstance(context)
        dao = database.planDao()
        accountDao = database.userAccountDao()
        scope.launch {
            accountDao.observeRegisteredClients().collect { accounts ->
                _clients.value = mergeClients(demoClients, accounts.map { it.userId to it.fullName })
            }
        }
        scope.launch {
            if (dao.countPlans() == 0) {
                samplePlans().forEach { savePlan(it) }
            }
            dao.observePlans().collect { rows ->
                _plans.value = rows.map { it.toDietPlan() }
                _isLoaded.value = true
            }
        }
    }

    fun newMealId(): Int {
        lastLocalMealId--
        return lastLocalMealId
    }

    fun getClient(clientId: Int): Client? {
        return clients.find { it.id == clientId }
    }

    fun clientIdForName(name: String?): Int? {
        return findClientByName(name, clients)?.id
    }

    suspend fun clientIdForUser(userId: String): Int? {
        if (!::accountDao.isInitialized) return null
        val account = accountDao.getUserById(userId) ?: return null
        return clientForAccount(account.userId, account.fullName, demoClients).id
    }

    fun latestPlanFor(clientId: Int, allPlans: List<DietPlan> = _plans.value): DietPlan? {
        return allPlans.filter { it.clientId == clientId }.maxByOrNull { it.week }
    }

    fun latestPublishedPlanFor(clientId: Int, allPlans: List<DietPlan> = _plans.value): DietPlan? {
        return allPlans
            .filter { it.clientId == clientId && it.status == PlanStatus.PUBLISHED }
            .maxByOrNull { it.week }
    }

    fun planForEditor(clientId: Int): DietPlan {
        val latest = latestPlanFor(clientId)
        if (latest != null && latest.status == PlanStatus.DRAFT) {
            return latest
        }
        return DietPlan(
            id = nextPlanId(),
            clientId = clientId,
            clientName = getClient(clientId)?.name ?: "",
            week = (latest?.week ?: 0) + 1,
            status = PlanStatus.DRAFT,
            meals = latest?.meals.orEmpty().mapValues { entry ->
                entry.value.map { meal -> meal.copy(id = newMealId()) }
            },
            notes = latest?.notes.orEmpty()
        )
    }

    private fun nextPlanId(): Int {
        val maxId = _plans.value.maxOfOrNull { it.id } ?: 0
        return maxId + 1
    }

    suspend fun savePlan(plan: DietPlan) {
        dao.savePlanWithMeals(plan.toEntity(), plan.toMealEntities())
    }

    suspend fun publishPlan(planId: Int) {
        dao.updateStatus(planId, PlanStatus.PUBLISHED.name)
    }

    private fun sampleDay(): List<Meal> {
        return listOf(
            Meal(newMealId(), "الفطور", "8:00 ص", 420, "شوفان + حليب + موز", "عصيدة الشعير + زبادي بالفواكه"),
            Meal(newMealId(), "الغداء", "1:30 م", 650, "أرز + دجاج + سلطة", "برغل + سمك مشوي"),
            Meal(newMealId(), "العشاء", "7:30 م", 380, "زبادي + توت", "جبن قريش + خيار")
        )
    }

    private fun publishedPlan(id: Int, clientId: Int, week: Int, days: List<WeekDay>, notes: String): DietPlan {
        return DietPlan(
            id = id,
            clientId = clientId,
            clientName = getClient(clientId)?.name ?: "",
            week = week,
            status = PlanStatus.PUBLISHED,
            meals = days.associateWith { sampleDay() },
            notes = notes
        )
    }

    private fun emptyDraft(id: Int, clientId: Int, week: Int): DietPlan {
        return DietPlan(
            id = id,
            clientId = clientId,
            clientName = getClient(clientId)?.name ?: "",
            week = week,
            status = PlanStatus.DRAFT,
            meals = emptyMap(),
            notes = ""
        )
    }

    private fun samplePlans(): List<DietPlan> {
        return listOf(
            publishedPlan(
                id = 1,
                clientId = 2,
                week = 2,
                days = listOf(WeekDay.SUN, WeekDay.MON, WeekDay.TUE, WeekDay.WED),
                notes = "اشربي 8 أكواب ماء يومياً."
            ),
            publishedPlan(
                id = 2,
                clientId = 3,
                week = 4,
                days = listOf(WeekDay.SUN, WeekDay.TUE, WeekDay.THU),
                notes = "قللي السكريات وزيدي الخضار في العشاء."
            ),
            emptyDraft(id = 3, clientId = 1, week = 1)
        )
    }
}
