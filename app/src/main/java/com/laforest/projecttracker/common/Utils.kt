package com.laforest.projecttracker.common

import android.content.Context
import android.os.Build
import android.widget.Toast
import com.laforest.projecttracker.api_classes.RetrofitClient.apiService
import com.laforest.projecttracker.database.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

object Utils {
    fun localDateTimeToString(dateTime: Any, format: String = "yyyy-MM-dd HH:mm:ss"): String {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && dateTime is LocalDateTime) {
            // Use DateTimeFormatter for API 26+
            val formatter = DateTimeFormatter.ofPattern(format)
            dateTime.format(formatter)
        } else if (dateTime is Date) {
            // Use SimpleDateFormat for API < 26
            val sdf = SimpleDateFormat(format, Locale.getDefault())
            sdf.format(dateTime)
        } else {
            throw IllegalArgumentException("Invalid date object")
        }
    }
}