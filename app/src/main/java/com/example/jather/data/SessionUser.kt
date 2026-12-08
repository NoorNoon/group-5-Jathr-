package com.example.jather.data

import com.example.jather.navigation.SessionRole
import com.google.firebase.auth.FirebaseAuth

/**
 * The id of the signed-in user. Demo Mode has no Firebase user, so it uses the same
 * demo ids that UserRepository.loginDemo() saves in Room.
 */
fun currentUserId(): String =
    runCatching { FirebaseAuth.getInstance().currentUser?.uid }.getOrNull()
        ?: if (SessionRole.isSpecialist) "demo_specialist_uid" else "demo_client_uid"
