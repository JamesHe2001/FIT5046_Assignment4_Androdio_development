package com.example.a4app_development.ui.theme.homepage.utils

import java.text.SimpleDateFormat
import java.util.*

fun getCurrentDate(): String {
    return SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
}
