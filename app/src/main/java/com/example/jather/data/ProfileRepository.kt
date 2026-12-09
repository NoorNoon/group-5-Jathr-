package com.example.jather.data

import com.example.jather.data.local.UserDao
import com.example.jather.data.local.UserDetailsDao
import com.example.jather.data.local.UserDetailsEntity
import com.example.jather.data.local.UserProfileEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Profile data of one user: name and email from user_profile, everything else from user_details. */
class ProfileRepository(
    private val userDao: UserDao,
    private val detailsDao: UserDetailsDao
) {
    fun observeProfile(uid: String): Flow<UserProfileEntity?> =
        userDao.observeUsers().map { users -> users.firstOrNull { it.uid == uid } }

    fun observeDetails(uid: String): Flow<UserDetailsEntity?> = detailsDao.observeDetails(uid)

    /** Edit Profile: saves the name and all the details. */
    suspend fun saveProfile(uid: String, name: String, details: UserDetailsEntity) {
        saveName(uid, name)
        detailsDao.insert(details.copy(uid = uid))
    }

    /** Account screen: saves only the name and the phone. */
    suspend fun saveNameAndPhone(uid: String, name: String, phone: String) {
        saveName(uid, name)
        val old = detailsDao.getDetails(uid) ?: UserDetailsEntity(uid = uid)
        detailsDao.insert(old.copy(phone = phone))
    }

    /** Demo Mode: saves the demo name and details the first time only, so the user's own edits are never overwritten. */
    suspend fun seedDemoProfile(uid: String, name: String, details: UserDetailsEntity) {
        if (detailsDao.getDetails(uid) != null) return
        saveName(uid, name)
        detailsDao.insert(details.copy(uid = uid))
    }

    private suspend fun saveName(uid: String, name: String) {
        val profile = userDao.getUserByUid(uid) ?: return
        userDao.insertUser(profile.copy(name = name))
    }
}
