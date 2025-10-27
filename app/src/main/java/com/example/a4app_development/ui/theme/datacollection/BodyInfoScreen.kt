package com.example.a4app_development.ui.theme.datacollection

import android.app.Application
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a4app_development.ui.viewmodel.UserProfileViewModel
import com.example.a4app_development.data.local.entity.UserProfile
import com.example.a4app_development.ui.theme.component.HorizontalRulerPicker

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BodyInfoScreen(
    onNextClick: () -> Unit,
    onBackClick: () -> Unit,
) {
    // get application and viewModel
    val app = LocalContext.current.applicationContext as Application
    val vm: UserProfileViewModel = viewModel(factory = UserProfileViewModel.factory(app))
    val profile by vm.profile.collectAsState(initial = null)

    // height and weight input state
    var userHeight by remember { mutableStateOf(170) }
    var userWeight by remember { mutableStateOf(65) }

    // load data if available
    LaunchedEffect(profile) {
        userHeight = profile?.heightCm ?: 170
        userWeight = profile?.weightKg ?: 65
    }

    // screen layout wrapper
    MyScreen(
        currentStep = 2,
        totalSteps = 3,
        onBackClick = onBackClick,
        onNextClick = {
            // save or update profile
            if (profile == null) {
                vm.saveProfile(
                    UserProfile(
                        gender     = "Male",
                        dateOfBirth= "2000-01-01",
                        heightCm   = userHeight,
                        weightKg   = userWeight
                    )
                )
            } else {
                vm.updateBodyData(userHeight, userWeight)
            }
            // go to next screen
            onNextClick()
        },
        onSkipClick = {},

        // header content
        topContent = {
            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Set your body information",
                style = MaterialTheme.typography.headlineMedium.copy(
                    color = Color.DarkGray,
                    fontWeight = FontWeight.Bold
                ),
                modifier = Modifier.align(Alignment.Start)
            )

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Used to calculate more accurate health data",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = Color.DarkGray,
                    fontWeight = FontWeight.SemiBold
                ),
                modifier = Modifier.align(Alignment.Start)
            )

            Spacer(modifier = Modifier.height(16.dp))
        },

        // main content with pickers
        mainContent = {
            Text(
                text = "Height",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = Color.DarkGray,
                    fontWeight = FontWeight.SemiBold
                ),
                modifier = Modifier.align(Alignment.Start)
            )
            Spacer(modifier = Modifier.height(8.dp))

            // height ruler
            HorizontalRulerPicker(
                value = userHeight,
                valueRange = (100..220),
                unitLabel = "cm",
                onValueChange = { userHeight = it }
            )

            Spacer(modifier = Modifier.height(52.dp))

            Text(
                text = "Weight",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = Color.DarkGray,
                    fontWeight = FontWeight.SemiBold
                ),
                modifier = Modifier.align(Alignment.Start)
            )
            Spacer(modifier = Modifier.height(8.dp))

            // weight ruler
            HorizontalRulerPicker(
                value = userWeight,
                valueRange = (30..150),
                unitLabel = "kg",
                onValueChange = { userWeight = it }
            )
        }
    )
}
