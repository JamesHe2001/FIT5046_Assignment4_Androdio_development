package com.example.a4app_development.ui.theme.homepage

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {
    private val _username = MutableStateFlow("Loading...")
    val username: StateFlow<String> = _username

    private val _email = MutableStateFlow("Loading...")
    val email: StateFlow<String> = _email

    private val _phone = MutableStateFlow("Loading...")
    val phone: StateFlow<String> = _phone

    init {
        fetchUserInfo()
    }

    private fun fetchUserInfo() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val db = FirebaseFirestore.getInstance()
        db.collection("users").document(uid).get()
            .addOnSuccessListener { document ->
                _username.value = document.getString("username") ?: "User"
                _email.value = document.getString("email") ?: "N/A"
                _phone.value = document.getString("phone") ?: ""
            }
            .addOnFailureListener {
                _username.value = "Unknown"
                _email.value = "Unknown"
                _phone.value = "Unknown"
            }
    }

    fun updatePhone(newPhone: String) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val db = FirebaseFirestore.getInstance()
        viewModelScope.launch {
            db.collection("users").document(uid)
                .update("phone", newPhone)
                .addOnSuccessListener {
                    _phone.value = newPhone
                }
                .addOnFailureListener { e ->
                    Log.e("HomeViewModel", "Failed to update phone", e)
                }
        }
    }
}