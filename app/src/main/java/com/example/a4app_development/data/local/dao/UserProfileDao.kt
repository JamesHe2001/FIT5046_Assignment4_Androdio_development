package com.example.a4app_development.data.local.dao

import androidx.room.*
import com.example.a4app_development.data.local.entity.UserProfile
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile LIMIT 1")
    fun getProfile(): Flow<UserProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(profile: UserProfile)

    @Update
    suspend fun update(profile: UserProfile)

    @Query("DELETE FROM user_profile")
    suspend fun clear()

    @Query("""
      UPDATE user_profile
      SET gender      = :g,
          dateOfBirth = :d
      WHERE uid = :uid
    """)
    suspend fun updateBasicInfo(uid: Int, g: String, d: String)

    @Query("UPDATE user_profile SET heightCm = :h, weightKg = :w WHERE uid = :uid")
    suspend fun updateBodyData(uid: Int, h: Int, w: Int)

    @Query("UPDATE user_profile SET fitnessTime = :minutes WHERE uid = :uid")
    suspend fun updateFitnessTime(uid: Int, minutes: Int)

    @Query("UPDATE user_profile SET avatarUri = :uri WHERE uid = :uid")
    suspend fun updateAvatar(uid: Int, uri: String)

    @Query("""
        UPDATE user_profile 
        SET targetSteps = :steps, targetCalorie = :cal, targetWeightKg = :weight 
        WHERE uid = :uid
    """)
    suspend fun updateGoal(uid: Int, steps: Int, cal: Int, weight: Int)
}