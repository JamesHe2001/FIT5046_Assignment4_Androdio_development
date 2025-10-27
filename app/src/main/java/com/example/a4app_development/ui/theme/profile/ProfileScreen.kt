package com.example.a4app_development.ui.theme.profile

import android.app.Application
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import coil.compose.rememberAsyncImagePainter
import com.example.a4app_development.BuildConfig
import com.example.a4app_development.R
import com.example.a4app_development.component.ProfileCardBlock
import com.example.a4app_development.ui.theme.homepage.HomeViewModel
import com.example.a4app_development.ui.viewmodel.UserProfileViewModel
import com.example.a4app_development.worker.TipWorker
import kotlinx.coroutines.launch
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth
import java.io.File
import java.io.FileOutputStream
import com.example.a4app_development.ui.theme.MyApp

@Composable
fun ProfileScreen(
    padding: PaddingValues,
    onNavigate: (String) -> Unit,
    onNavigateToLogin: () -> Unit = {},
    viewModel: UserProfileViewModel = viewModel(
        factory = UserProfileViewModel.factory(
            LocalContext.current.applicationContext as Application
        )
    )
) {
    val userProfileState = viewModel.profile.collectAsState()
    val userProfile = userProfileState.value
    val homeViewModel: HomeViewModel = viewModel()
    val username by homeViewModel.username.collectAsState()
    val email by homeViewModel.email.collectAsState()
    val phone by homeViewModel.phone.collectAsState()

    if (userProfile == null) {
        // show loading
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val context = LocalContext.current

    // select image from gallery
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            val inputStream = context.contentResolver.openInputStream(uri)
            val file = File(context.filesDir, "avatar.jpg")
            val outputStream = FileOutputStream(file)
            inputStream?.copyTo(outputStream)
            inputStream?.close()
            outputStream.close()
            val savedPath = file.absolutePath
            viewModel.updateAvatar(savedPath)
            viewModel.refreshProfile()
        }
    }

    // set up google login
    val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
        .requestIdToken(BuildConfig.GOOGLE_WEB_CLIENT_ID)
        .requestEmail()
        .build()
    val googleSignInClient = GoogleSignIn.getClient(context, gso)

    // load avatar image
    val avatarPainter = if (!userProfile.avatarUri.isNullOrBlank()) {
        rememberAsyncImagePainter(model = File(userProfile.avatarUri))
    } else {
        painterResource(id = R.drawable.logo)
    }

    val unknown = "N/A"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(padding)
            .padding(16.dp)
    ) {
        // title
        Text(
            text = "My Profile",
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally),
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(12.dp))

        // profile image
        Image(
            painter = avatarPainter,
            contentDescription = "Avatar",
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .align(Alignment.CenterHorizontally)
                .clickable { launcher.launch("image/*") },
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.height(12.dp))

        // username
        Text(
            text = username,
            modifier = Modifier.align(Alignment.CenterHorizontally),
            fontWeight = FontWeight.Medium,
            fontSize = 18.sp,
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(12.dp))

        // body info block
        ProfileCardBlock(
            title = "BODY DATA",
            items = listOf(
                "Gender" to (userProfile.gender ?: unknown),
                "Height" to (userProfile.heightCm?.toString()?.plus(" cm") ?: unknown),
                "Weight" to (userProfile.weightKg?.toString()?.plus(" kg") ?: unknown),
                "Birthdate" to (userProfile.dateOfBirth ?: unknown)
            ),
            editButton = "Edit Body Data"
        ) {
            onNavigate("edit_body")
        }

        // personal info block
        ProfileCardBlock(
            title = "PERSONAL INFO",
            items = listOf(
                "Email" to email,
                "Phone number" to phone,
            ),
            editButton = "Edit Profile"
        ) {
            onNavigate("edit_account")
        }

        // fitness info block
        ProfileCardBlock(
            title = "FITNESS PLAN",
            items = listOf(
                "Steps Per Day" to (userProfile.targetSteps?.toString()?.plus(" steps") ?: unknown),
                "Fitness time" to (userProfile.fitnessTime?.toString()?.plus(" min") ?: unknown),
                "Calories Goal" to (userProfile.targetCalorie?.toString()?.plus(" kcal") ?: unknown),
                "Weight Goal" to (userProfile.targetWeightKg?.toString()?.plus(" kg") ?: unknown)
            ),
            editButton = "Edit Plan"
        ) {
            onNavigate("edit_fitness")
        }

        Spacer(modifier = Modifier.height(24.dp))

        // health tip button
        Button(
            onClick = {
                val request = OneTimeWorkRequestBuilder<TipWorker>().build()
                WorkManager.getInstance(context).enqueue(request)
            },
            modifier = Modifier
                .width(170.dp)
                .height(39.dp)
                .align(Alignment.CenterHorizontally),
            shape = MaterialTheme.shapes.medium
        ) {
            Text("Test Health Tip")
        }

        Spacer(modifier = Modifier.height(12.dp))

        // logout button
        Button(
            onClick = {
                FirebaseAuth.getInstance().signOut()
                googleSignInClient.signOut().addOnCompleteListener {
                    onNavigateToLogin()
                }
            },
            modifier = Modifier
                .width(170.dp)
                .height(39.dp)
                .align(Alignment.CenterHorizontally),
            shape = MaterialTheme.shapes.medium,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF44336))
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                contentDescription = "Logout",
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Log Out", color = Color.White, fontSize = 14.sp)
        }
    }
}
