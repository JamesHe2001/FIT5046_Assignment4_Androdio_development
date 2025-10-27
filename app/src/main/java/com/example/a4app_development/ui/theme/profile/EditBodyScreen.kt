package com.example.a4app_development.ui.theme.profile

import android.app.Application
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a4app_development.ui.viewmodel.UserProfileViewModel
import androidx.compose.ui.Modifier.Companion as ModifierCompanion

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditBodyScreen(
    onBack: () -> Unit,
    viewModel: UserProfileViewModel = viewModel(
        factory = UserProfileViewModel.factory(
            LocalContext.current.applicationContext as Application
        )
    )
) {
    // observe profile
    val profile by viewModel.profile.collectAsState(initial = null)

    // user input state
    var gender by remember { mutableStateOf("Male") }
    var heightInput by remember { mutableStateOf("170") }
    var weightInput by remember { mutableStateOf("65") }

    // dropdown options
    val genderOptions = listOf("Male", "Female", "Other", "Prefer not to say")
    var genderExpanded by remember { mutableStateOf(false) }

    // load existing data
    LaunchedEffect(profile) {
        profile?.let {
            gender = it.gender
            heightInput = it.heightCm.toString()
            weightInput = it.weightKg.toString()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // title
        Text("Edit Body Data", fontSize = 30.sp, style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(24.dp))

        // gender dropdown
        ExposedDropdownMenuBox(expanded = genderExpanded, onExpandedChange = { genderExpanded = !genderExpanded }) {
            OutlinedTextField(
                value = gender,
                onValueChange = {},
                readOnly = true,
                label = { Text("Gender") },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(),
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = genderExpanded) },
                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
            )
            ExposedDropdownMenu(
                expanded = genderExpanded,
                onDismissRequest = { genderExpanded = false }
            ) {
                genderOptions.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            gender = option
                            genderExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // height input
        OutlinedTextField(
            value = heightInput,
            onValueChange = { if (it.all { ch -> ch.isDigit() }) heightInput = it },
            label = { Text("Height (cm)") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // weight input
        OutlinedTextField(
            value = weightInput,
            onValueChange = { if (it.all { ch -> ch.isDigit() }) weightInput = it },
            label = { Text("Weight (kg)") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // save button
        Button(
            onClick = {
                viewModel.updateBasicInfo(gender, profile?.dateOfBirth ?: "2000-01-01")
                viewModel.updateBodyData(heightInput.toIntOrNull() ?: 170, weightInput.toIntOrNull() ?: 65)
                onBack()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save")
        }
    }
}
