package com.example.a4app_development.ui.theme.datacollection

import android.app.Application
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a4app_development.R
import com.example.a4app_development.data.local.entity.UserProfile
import com.example.a4app_development.ui.viewmodel.UserProfileViewModel
import kotlinx.coroutines.launch

@Composable
fun UserInfoScreen(
    onNextClick: () -> Unit,
    onBackClick: () -> Unit
) {
    val app = LocalContext.current.applicationContext as Application
    val vm: UserProfileViewModel = viewModel(factory = UserProfileViewModel.factory(app))
    val profile by vm.profile.collectAsState(initial = null)
    val scope = rememberCoroutineScope()

    var gender by remember { mutableStateOf("Male") }
    var birthdayText by remember { mutableStateOf("2000-01-01") }

    val (initYear, initMonth, initDay) = parseDate(birthdayText)
    var year by remember(birthdayText) { mutableStateOf(initYear) }
    var month by remember(birthdayText) { mutableStateOf(initMonth) }
    var day by remember(birthdayText) { mutableStateOf(initDay) }

    LaunchedEffect(profile) {
        gender = profile?.gender ?: "Male"
        birthdayText = profile?.dateOfBirth ?: "2000-01-01"
    }

    MyScreen(
        currentStep = 1,
        totalSteps = 3,
        onBackClick = onBackClick,
        onNextClick = {
            birthdayText = "%04d-%02d-%02d".format(year, month, day)
            val newProfile = UserProfile(
                uid = profile?.uid ?: 0,
                gender = gender,
                dateOfBirth = birthdayText
            )
            scope.launch {
                if (profile == null) vm.saveProfile(newProfile)
                else vm.updateBasicInfo(gender, birthdayText)
            }
            onNextClick()
        },
        onSkipClick = onNextClick,
        topContent = {
            Spacer(Modifier.height(20.dp))
            Text("Please set your information",
                style = MaterialTheme.typography.headlineMedium.copy(
                    color = Color.DarkGray,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(Modifier.height(12.dp))
            Text("Please fill in your real information",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = Color.DarkGray,
                    fontWeight = FontWeight.SemiBold
                )
            )
            Spacer(Modifier.height(16.dp))
        },
        mainContent = {
            Text("Select your Gender",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = Color.DarkGray,
                    fontWeight = FontWeight.SemiBold
                )
            )
            Spacer(Modifier.height(8.dp))
            GenderSelector(gender) { gender = it }
            Spacer(Modifier.height(48.dp))

            Text("Date of Birth",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = Color.DarkGray,
                    fontWeight = FontWeight.SemiBold
                )
            )
            Spacer(Modifier.height(8.dp))

            DateWheelPicker(
                year = year,
                month = month,
                day = day,
                onDateChanged = { y, m, d ->
                    year = y
                    month = m
                    day = d
                    birthdayText = "%04d-%02d-%02d".format(y, m, d)
                }
            )

            Spacer(Modifier.height(12.dp))
            Text("Your Birthday: $birthdayText",
                style = MaterialTheme.typography.titleMedium.copy(color = Color.DarkGray)
            )
        }
    )
}

/* ─────────────────────── Gender card ─────────────────────── */

@Composable
private fun GenderSelector(
    selectedGender: String,
    onGenderSelected: (String) -> Unit
) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        listOf(
            "Male" to R.drawable.male1,
            "female" to R.drawable.female,
            "secret" to R.drawable.lock
        ).forEach { (label, icon) ->
            GenderCard(label, icon, selectedGender == label) { onGenderSelected(label) }
        }
    }
}

@Composable
private fun GenderCard(
    genderText: String,
    imageRes: Int,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val bg = if (isSelected) Color(0xFFFF6D00) else Color(0xFFF5F5F5)
    val fg = if (isSelected) Color.White else Color.DarkGray
    Card(
        Modifier.size(110.dp).clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = bg)
    ) {
        Column(
            Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(painterResource(imageRes), contentDescription = null, Modifier.size(40.dp))
            Spacer(Modifier.height(4.dp))
            Text(genderText, color = fg)
        }
    }
}

/* ─────────────────────── Date wheel ─────────────────────── */

@Composable
private fun DateWheelPicker(
    year: Int,
    month: Int,
    day: Int,
    onDateChanged: (Int, Int, Int) -> Unit
) {
    val years = (1900..2099).toList()
    val months = (1..12).toList()
    val days = (1..calcDaysInMonth(year, month)).toList()

    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
            .background(Color.White)
            .padding(vertical = 16.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            Wheel(years.map { "$it" }, years.indexOf(year)) { idx ->
                onDateChanged(years[idx], month, day)
            }
            Wheel(months.map { "$it" }, months.indexOf(month)) { idx ->
                onDateChanged(year, months[idx], day)
            }
            Wheel(days.map { "$it" }, days.indexOf(day)) { idx ->
                onDateChanged(year, month, days[idx])
            }
        }

        Box(
            Modifier
                .fillMaxWidth()
                .height(36.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFFFF6D00).copy(alpha = 0.2f))
                .align(Alignment.Center)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Wheel(
    items: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    val state = rememberLazyListState()
    val fling = rememberSnapFlingBehavior(state)
    val scope = rememberCoroutineScope()

    LaunchedEffect(selectedIndex) {
        state.scrollToItem(selectedIndex)
    }

    LaunchedEffect(state.firstVisibleItemIndex, state.firstVisibleItemScrollOffset) {
        val center = if (state.firstVisibleItemScrollOffset > 20)
            state.firstVisibleItemIndex + 1 else state.firstVisibleItemIndex
        if (center in items.indices) onSelect(center)
    }

    LazyColumn(
        state = state,
        flingBehavior = fling,
        modifier = Modifier.width(70.dp).height(160.dp),
        contentPadding = PaddingValues(vertical = 65.dp),
        verticalArrangement = Arrangement.Center
    ) {
        itemsIndexed(items) { idx, label ->
            val isSelected = idx == selectedIndex
            Text(
                label,
                fontSize = if (isSelected) 20.sp else 16.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) Color(0xFFFF6D00) else Color.DarkGray,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        scope.launch {
                            state.animateScrollToItem(idx)
                        }
                    }
                    .padding(vertical = 4.dp)
            )
        }
    }
}


private fun calcDaysInMonth(y: Int, m: Int) = when (m) {
    2 -> if ((y % 400 == 0) || (y % 4 == 0 && y % 100 != 0)) 29 else 28
    4, 6, 9, 11 -> 30
    else -> 31
}

private fun parseDate(str: String): Triple<Int, Int, Int> = runCatching {
    val (y, m, d) = str.split("-").map { it.toInt() }
    Triple(y, m, d)
}.getOrElse { Triple(2000, 1, 1) }