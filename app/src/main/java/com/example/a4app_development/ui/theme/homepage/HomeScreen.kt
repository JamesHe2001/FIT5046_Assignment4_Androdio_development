package com.example.a4app_development.ui.theme.homepage

import android.app.Application
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.example.a4app_development.R
import com.example.a4app_development.ui.theme.homepage.components.*
import com.example.a4app_development.ui.viewmodel.UserProfileViewModel
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import java.io.File

@Composable
fun HomeScreen(padding: PaddingValues, onLogout: () -> Unit = {}) {
    val viewModel: HomeViewModel = viewModel()
    val username by viewModel.username.collectAsState()
    var isWorkoutStarted by remember { mutableStateOf(false) }

    // get user profile and avatar
    val profileViewModel: UserProfileViewModel = viewModel(
        factory = UserProfileViewModel.factory(LocalContext.current.applicationContext as Application)
    )
    val userProfile by profileViewModel.profile.collectAsState()

    // show profile picture
    val avatarPainter = if (!userProfile?.avatarUri.isNullOrBlank()) {
        rememberAsyncImagePainter(model = File(userProfile!!.avatarUri!!))
    } else {
        painterResource(id = R.drawable.logo)
    }

    // workout screen or home screen
    if (isWorkoutStarted) {
        StartWorkoutScreen(onExit = { isWorkoutStarted = false })
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White),
            contentPadding = PaddingValues(
                top = padding.calculateTopPadding() + 16.dp,
                bottom = padding.calculateBottomPadding() + 24.dp,
                start = 16.dp,
                end = 16.dp),
            verticalArrangement = Arrangement.Top
        ) {
            item {
                // top row with image and weather
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = avatarPainter,
                        contentDescription = "Profile Picture",
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                    )
                    Column(horizontalAlignment = Alignment.End) {
                        WeatherSection()
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }

            // greeting text
            item { UserGreeting(username = username) }

            item { Spacer(modifier = Modifier.height(16.dp)) }

            // show step/time summary
            item { ActivitySummary() }

            item { Spacer(modifier = Modifier.height(16.dp)) }

            // start workout button
            item {
                Button(
                    onClick = { isWorkoutStarted = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Start Workout")
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }

            // show history
            item { RecentActivityList() }

            item { Spacer(modifier = Modifier.height(32.dp)) }
        }
    }
}
