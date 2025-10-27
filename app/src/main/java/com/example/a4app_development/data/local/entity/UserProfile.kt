package com.example.a4app_development.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey(autoGenerate = true) val uid: Int = 0,
    val phone: String? = null,
    val email: String? = null,
    val password: String? = null,
    val gender: String = "Male",
    val dateOfBirth: String = "2000-01-01",
    val heightCm: Int = 165,
    val weightKg: Int = 60,
    val targetSteps: Int = 8000,
    val targetCalorie: Int = 300,
    val targetWeightKg: Int = 70,
    val fitnessTime: Int = 60,
    val avatarUri: String? = null
)