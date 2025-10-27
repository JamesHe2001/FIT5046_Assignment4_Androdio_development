package com.example.a4app_development.ui.theme.login_register

import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a4app_development.BuildConfig
import com.example.a4app_development.R
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore


@Composable
fun LoginScreen(
    onNavigateToRegister: () -> Unit,
    onLoginSuccess: () -> Unit,
    onLoginSuccessFirstTime: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var passwordVisible by remember { mutableStateOf(false) }

    // Google Auth
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            val credential = GoogleAuthProvider.getCredential(account.idToken, null)
            FirebaseAuth.getInstance().signInWithCredential(credential)
                .addOnCompleteListener { authTask ->
                    if (authTask.isSuccessful) {
                        val user = FirebaseAuth.getInstance().currentUser
                        val uid = user?.uid ?: return@addOnCompleteListener
                        val email = user.email ?: ""
                        val username = email.substringBefore("@")

                        val db = FirebaseFirestore.getInstance()
                        val userRef = db.collection("users").document(uid)

                        userRef.get().addOnSuccessListener { document ->
                            if (!document.exists()) {
                                val newUser = mapOf(
                                    "username" to username,
                                    "email" to email,
                                    "createdAt" to System.currentTimeMillis()
                                )
                                userRef.set(newUser).addOnSuccessListener {
                                    Log.d("GOOGLE_AUTH", "Firestore user created")
                                    onLoginSuccessFirstTime()
                                }
                                .addOnFailureListener { e ->
                                    Log.e("GOOGLE_AUTH", "Failed to create user doc", e)
                                }
                            } else {
                                Log.d("GOOGLE_AUTH", "User already exists in Firestore")
                                onLoginSuccess()
                            }
                        }
                        .addOnFailureListener { e ->
                            Log.e("GOOGLE_AUTH", "Failed to check user existence", e)
                        }
                    } else {
                        Log.e("GOOGLE_AUTH", "Failure", authTask.exception)
                    }
                }
        } catch (e: ApiException) {
            Log.e("GOOGLE_AUTH", "Google sign in failed", e)
        }
    }


    Box(
        modifier = Modifier.fillMaxSize().padding(24.dp)
    ) {
        Column(
            modifier = Modifier.align(Alignment.Center).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "Log in",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            OutlinedTextField(
                value = email,
                onValueChange = {
                    if (!it.contains(" ")) email = it
                },
                label = { Text("E-mail") },
                modifier = Modifier.padding(top = 16.dp).fillMaxWidth()
            )

            Column {
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    visualTransformation =
                    if(passwordVisible) VisualTransformation.None
                    else PasswordVisualTransformation(),
                    trailingIcon = {
                        val icon =
                            if (passwordVisible) Icons.Default.VisibilityOff
                            else Icons.Default.Visibility
                        val description = if (passwordVisible) "Hide password" else "Show password"

                        Icon(
                            imageVector = icon,
                            contentDescription = description,
                            modifier = Modifier.clickable { passwordVisible = !passwordVisible }
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    "Forget my Password",
                    modifier = Modifier.padding(top = 4.dp).clickable {
                        if (email.isBlank()) {
                            error = "Please enter your email first"
                        } else {
                            FirebaseAuth.getInstance().sendPasswordResetEmail(email)
                                .addOnCompleteListener { task ->
                                    if (task.isSuccessful) {
                                        error = "Reset email sent to $email"
                                        Log.d("RESET_PASSWORD", "Email sent.")
                                    } else {
                                        error = task.exception?.message ?: "Failed to send reset email"
                                        Log.e("RESET_PASSWORD", "Failed", task.exception)
                                    }
                                }
                        }
                    },
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }


            Button(
                onClick = {
                    error = null
                    if (email.isBlank()  || password.isBlank()) {
                        error = "Email and password must not be empty"
                        return@Button
                    }
                    FirebaseAuth.getInstance().signInWithEmailAndPassword(email, password)
                        .addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                Log.d("EMAIL_AUTH", "Login success: ${task.result.user?.email}")
                                onLoginSuccess()
                            } else {
                                error = task.exception?.message ?: "Login failed"
                                Log.e("EMAIL_AUTH", "Login failed", task.exception)
                            }
                        }
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFF6D00)
                )
            ) {
                Text("Login", fontSize = 16.sp)
            }

            error?.let {
                Text(it, color = Color.Red)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                androidx.compose.material3.HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = Color.Gray
                )

                Text(
                    text = "  or  ",
                    color = Color.Gray,
                    style = MaterialTheme.typography.bodyMedium
                )

                androidx.compose.material3.HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = Color.Gray
                )
            }

            Button(
                onClick = {
                    val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                    .requestIdToken(BuildConfig.GOOGLE_WEB_CLIENT_ID)
                    .requestEmail()
                    .build()
                    val client = GoogleSignIn.getClient(context, gso)
                    launcher.launch(client.signInIntent)
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFF6D00)
                )
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.google),
                    contentDescription = "Google Icon",
                    modifier = Modifier.padding(end = 8.dp),
                    tint = Color.Unspecified
                )
                Text("Continue with Google", fontSize = 16.sp)
            }

            Text(
                "Don't have an account? Register",
                modifier = Modifier.align(Alignment.CenterHorizontally).clickable {
                    onNavigateToRegister()
                },
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
