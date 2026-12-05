package com.example.jather.data

import android.content.Context
import android.content.pm.ApplicationInfo
import com.example.jather.data.local.JathrDatabase
import com.example.jather.data.local.UserDao
import com.example.jather.data.local.UserProfileEntity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

object UserRepository {
    private var userDao: UserDao? = null
    private var appContext: Context? = null
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val firestore: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    fun init(context: Context) {
        appContext = context.applicationContext
        if (userDao == null) {
            userDao = JathrDatabase.getInstance(context).userDao()
        }
    }

    private fun isDebugBuild(): Boolean {
        val ctx = appContext ?: return true
        return try {
            (ctx.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        } catch (_: Exception) {
            true
        }
    }

    suspend fun registerUser(email: String, name: String, password: String): Result<UserProfileEntity> = withContext(Dispatchers.IO) {
        try {
            val dao = userDao ?: return@withContext Result.failure(IllegalStateException("UserRepository not initialized"))

            // 1. Create Firebase Auth user (New users default to client role for security - specialist role requires backend approval)
            val authResult = auth.createUserWithEmailAndPassword(email, password).await()
            val firebaseUser = authResult.user ?: return@withContext Result.failure(IllegalStateException("فشل إنشاء الحساب في نظام المصادقة"))
            val uid = firebaseUser.uid

            val profile = UserProfileEntity(
                uid = uid,
                email = firebaseUser.email ?: email,
                name = name,
                isSpecialist = false // Prevent self-granted specialist privileges during registration
            )

            // 2. Save profile in Firestore (trusted backend-controlled source)
            try {
                firestore.collection("users").document(uid).set(
                    mapOf(
                        "uid" to uid,
                        "email" to profile.email,
                        "name" to profile.name,
                        "isSpecialist" to profile.isSpecialist,
                        "createdAt" to profile.createdAt
                    )
                ).await()
            } catch (firestoreException: Exception) {
                // Rollback Firebase Auth user on partial registration/Firestore failure
                try {
                    firebaseUser.delete().await()
                } catch (_: Exception) {}
                return@withContext Result.failure(Exception("فشل حفظ الملف الشخصي في الخادم: ${firestoreException.localizedMessage}"))
            }

            // 3. Cache locally in Room
            try {
                dao.insertUser(profile)
            } catch (roomException: Exception) {
                // Rollback Firebase Auth user on local caching failure
                try {
                    firebaseUser.delete().await()
                } catch (_: Exception) {}
                return@withContext Result.failure(Exception("فشل التخزين المؤقت محلياً: ${roomException.localizedMessage}"))
            }

            Result.success(profile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loginUser(email: String, password: String): Result<UserProfileEntity> = withContext(Dispatchers.IO) {
        try {
            val dao = userDao ?: return@withContext Result.failure(IllegalStateException("UserRepository not initialized"))

            // 1. Authenticate with Firebase Auth
            val authResult = auth.signInWithEmailAndPassword(email, password).await()
            val firebaseUser = authResult.user ?: return@withContext Result.failure(IllegalArgumentException("بيانات الدخول غير صحيحة"))
            val uid = firebaseUser.uid

            // 2. Retrieve role strictly from trusted backend source (Firestore). Do not rely on unverified Room cache for privileges.
            var isSpecialist: Boolean
            var name = firebaseUser.displayName ?: email.substringBefore("@")

            try {
                val doc = firestore.collection("users").document(uid).get().await()
                if (doc.exists()) {
                    isSpecialist = doc.getBoolean("isSpecialist") ?: false
                    name = doc.getString("name") ?: name
                } else {
                    isSpecialist = false
                }
            } catch (_: Exception) {
                // If offline and backend unreachable, do not grant specialist privileges from stale cache for security.
                isSpecialist = false
            }

            val profile = UserProfileEntity(
                uid = uid,
                email = firebaseUser.email ?: email,
                name = name,
                isSpecialist = isSpecialist
            )

            // 3. Update local cache with verified backend data
            dao.insertUser(profile)
            Result.success(profile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loginDemo(isSpecialist: Boolean, name: String = "مستخدم تجريبي (Demo)"): Result<UserProfileEntity> = withContext(Dispatchers.IO) {
        // Restrict Demo Mode strictly to debug builds and isolate from real Firebase sessions
        if (!isDebugBuild()) {
            return@withContext Result.failure(SecurityException("Demo mode is disabled in release builds"))
        }
        try {
            val dao = userDao ?: return@withContext Result.failure(IllegalStateException("UserRepository not initialized"))
            val uid = if (isSpecialist) "demo_specialist_uid" else "demo_client_uid"
            val email = if (isSpecialist) "specialist.demo@jather.com" else "client.demo@jather.com"

            val profile = UserProfileEntity(
                uid = uid,
                email = email,
                name = name,
                isSpecialist = isSpecialist
            )
            dao.insertUser(profile)
            Result.success(profile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun resetPassword(email: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            auth.sendPasswordResetEmail(email).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun logout() {
        try {
            auth.signOut()
        } catch (_: Exception) {}
    }
}
