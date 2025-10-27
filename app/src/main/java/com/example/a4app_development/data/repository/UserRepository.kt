package com.example.a4app_development.data.repository

import android.app.Application
import com.example.a4app_development.data.local.AppDatabase
import com.example.a4app_development.data.local.entity.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class UserRepository(app: Application) {

    private val dao = AppDatabase.get(app).userProfileDao()

    /** ---------- Room ----------- */
    val profileFlow: Flow<UserProfile?> = dao.getProfile()

    suspend fun saveLocal(profile: UserProfile) = dao.insert(profile)
    suspend fun updateLocal(profile: UserProfile) = dao.update(profile)

    suspend fun updateBasicInfo(uid: Int, gender: String, dob: String) =
        dao.updateBasicInfo(uid, gender, dob)
    suspend fun updateBodyData(uid: Int, heightCm: Int, weightKg: Int) =
        dao.updateBodyData(uid, heightCm, weightKg)

    suspend fun updateGoal(uid: Int, steps: Int, cal: Int, weight: Int) =
        dao.updateGoal(uid, steps, cal, weight)

    suspend fun clear() {
        dao.clear()
    }

    suspend fun updateFitnessTime(uid: Int, minutes: Int) {
        dao.updateFitnessTime(uid, minutes)
    }

    suspend fun updateAvatar(uid: Int, uri: String) {
        dao.updateAvatar(uid, uri)
    }

    suspend fun refresh(): UserProfile? {
        return dao.getProfile().firstOrNull()
    }

    /** ---------- Firebase  ----------- */
    // suspend fun uploadToCloud(profile: UserProfile) { ... }
    // fun syncFromCloud(userId: String) { ... }
}