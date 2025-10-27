package com.example.a4app_development.ui.theme.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a4app_development.ui.theme.homepage.HomeViewModel
import com.google.firebase.auth.FirebaseAuth
import androidx.compose.ui.graphics.Color

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditAccountScreen(
    onBack: () -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
//    val profile by viewModel.profile.collectAsState(initial = null)
    val email by viewModel.email.collectAsState()
    val phone by viewModel.phone.collectAsState()

    var phoneInput by remember { mutableStateOf("") }

    var phoneError by remember { mutableStateOf(false) }
    var resetMessage by remember { mutableStateOf("") }

    LaunchedEffect(phone) {
        phoneInput = phone
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Edit Personal Info", fontSize = 30.sp, style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = email,
            onValueChange = {},
            readOnly = true,
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = phoneInput,
            onValueChange = { newValue ->
                if (newValue.all { it.isDigit() } && newValue.length <= 10) {
                    phoneInput = newValue
                    phoneError = !(newValue.startsWith("04") && newValue.length == 10)
                }
            },
            isError = phoneError,
            label = { Text("Edit Phone Number") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
        )

        Spacer(modifier = Modifier.height(32.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = {
                    if (email.isNotBlank()) {
                        FirebaseAuth.getInstance().sendPasswordResetEmail(email)
                            .addOnCompleteListener { task ->
                                resetMessage = if (task.isSuccessful) {
                                    "Reset email sent to $email"
                                } else {
                                    task.exception?.message ?: "Failed to send reset email"
                                }
                            }
                    }
                },
                modifier = Modifier.width(200.dp)
            ) {
                Text("Reset Password")
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (!phoneError) {
                        viewModel.updatePhone(phoneInput)
                        onBack()
                    }
                },
                modifier = Modifier.width(200.dp)
            ) {
                Text("Save")
            }
        }

        if (resetMessage.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(resetMessage, color = Color.Gray, fontSize = 12.sp)
        }
    }
}