package com.laforest.projecttracker.common

import android.annotation.SuppressLint
import android.app.Application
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
import android.app.AlertDialog

object Utils {

    @SuppressLint("StaticFieldLeak")
    private var appContext: Context? = null
    private var toast: Toast? = null

    fun init(context: Application) {
        appContext = context.applicationContext
    }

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

    fun showToast(message: String) {
        appContext?.let {
            toast?.cancel()
            toast = Toast.makeText(it, message, Toast.LENGTH_SHORT)
            toast?.show()
        } ?: throw IllegalStateException("ToastHelper is not initialized. Call ToastHelper.init(application) in Application class.")
    }

    fun showConfirmationDialog(
        context: Context,
        title: String,
        message: String,
        positiveTitle: String,
        negativeTitle: String,
        onYes: () -> Unit = {},
        onNo: () -> Unit = {}
    ) {
        val builder = AlertDialog.Builder(context)
        builder.setTitle(title)
        builder.setMessage(message)

        builder.setPositiveButton(positiveTitle) { dialog, _ ->
            onYes()
            dialog.dismiss()
        }

        builder.setNegativeButton(negativeTitle) { dialog, _ ->
            onNo()
            dialog.dismiss()
        }

        val dialog = builder.create()
        dialog.show()
    }

    fun isWithinWorkingHours(dateTimeString: String): Boolean {
        val format = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()) // Match input format
        val date = format.parse(dateTimeString) ?: return false // Parse date-time

        val calendar = Calendar.getInstance().apply { time = date }
        val hour = calendar.get(Calendar.HOUR_OF_DAY)

        return hour in 7..20
    }
}