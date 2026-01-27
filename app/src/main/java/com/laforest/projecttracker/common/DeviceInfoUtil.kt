package com.laforest.projecttracker.common


import android.annotation.SuppressLint
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.Sensor
import android.hardware.SensorManager
import android.net.wifi.WifiManager
import android.opengl.GLES20
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import android.view.WindowManager
import android.util.DisplayMetrics
import java.io.BufferedReader
import java.io.File
import java.io.FileReader
import java.io.IOException
import java.net.NetworkInterface
import java.security.MessageDigest
import java.util.UUID

class DeviceInfoUtil(private val context: Context) {

    // Get Basic Device Info
    @SuppressLint("HardwareIds")
    fun getBasicDeviceInfo(): String {
        return """
            Manufacturer: ${Build.MANUFACTURER}
            Model: ${Build.MODEL}
            Android Version: ${Build.VERSION.RELEASE}
            SDK Version: ${Build.VERSION.SDK_INT}
            Android ID: ${Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)}
        """.trimIndent()
    }

    @SuppressLint("HardwareIds")
    fun getAndroidID(context: Context): String {
        val androidId = Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
        return androidId.toString()
    }

    // Get CPU Info
    fun getCPUInfo(): String {
        val cpuInfo = StringBuilder()
        try {
            BufferedReader(FileReader("/proc/cpuinfo")).use { br ->
                br.forEachLine { cpuInfo.append(it).append("\n") }
            }
        } catch (e: IOException) {
            return "Could not retrieve CPU info"
        }
        return cpuInfo.toString()
    }

    // Get Number of CPU Cores
    fun getNumberOfCores(): Int {
        val dir = File("/sys/devices/system/cpu/")
        return dir.listFiles { _, name -> name.matches(Regex("cpu[0-9]+")) }?.size ?: 1
    }

    // Get CPU Frequency
    fun getCPUFrequency(): String {
        return try {
            BufferedReader(FileReader("/sys/devices/system/cpu/cpu0/cpufreq/cpuinfo_max_freq")).use { br ->
                "${br.readLine()} Hz"
            }
        } catch (e: IOException) {
            "Unavailable"
        }
    }

    // Get RAM Size
    fun getTotalRAM(): Long {
        val memoryInfo = ActivityManager.MemoryInfo()
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        activityManager.getMemoryInfo(memoryInfo)
        return memoryInfo.totalMem / (1024 * 1024 * 1024) // Convert to GB
    }

    // Get Total Internal Storage
    fun getTotalStorage(): Long {
        val stat = StatFs(Environment.getExternalStorageDirectory().path)
        val bytesAvailable = stat.blockSizeLong * stat.blockCountLong
        return bytesAvailable / (1024 * 1024 * 1024) // Convert to GB
    }

    // Get Screen Resolution
    fun getScreenResolution(): String {
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val metrics = DisplayMetrics()
        wm.defaultDisplay.getMetrics(metrics)
        return "${metrics.widthPixels} x ${metrics.heightPixels} pixels, ${metrics.densityDpi} DPI"
    }

    // Get GPU Info
    fun getGPUInfo(): String {
        return """
            GPU: ${GLES20.glGetString(GLES20.GL_RENDERER)}
            Vendor: ${GLES20.glGetString(GLES20.GL_VENDOR)}
        """.trimIndent()
    }

    // Get MAC Address
    @SuppressLint("HardwareIds")
    fun getMacAddress(): String {
        val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        return wifiManager.connectionInfo.macAddress ?: "Unavailable"
    }

    // Get IP Address
    fun getIPAddress(): String {
        return try {
            NetworkInterface.getNetworkInterfaces().toList().flatMap { networkInterface ->
                networkInterface.inetAddresses.toList()
            }.firstOrNull { inetAddress ->
                !inetAddress.isLoopbackAddress && inetAddress.isSiteLocalAddress
            }?.hostAddress ?: "Unknown"
        } catch (e: Exception) {
            "Unknown"
        }
    }

    // Get Sensor List
    fun getSensorList(): String {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val sensorList = sensorManager.getSensorList(Sensor.TYPE_ALL)
        return "Available Sensors:\n" + sensorList.joinToString("\n") { it.name }
    }

    // Get Battery Health & Temperature
    fun getBatteryInfo(): String {
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        val batteryStatus = context.registerReceiver(null, filter)

        val health = batteryStatus?.getIntExtra(BatteryManager.EXTRA_HEALTH, -1) ?: -1
        val temperature = (batteryStatus?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1) ?: -1) / 10.0

        val healthStatus = when (health) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "Good"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Overheat"
            BatteryManager.BATTERY_HEALTH_DEAD -> "Dead"
            else -> "Unknown"
        }

        return "Battery Health: $healthStatus\nTemperature: $temperature°C"
    }

    // Get Number of Cameras
    fun getNumberOfCameras(): Int {
        return try {
            android.hardware.Camera.getNumberOfCameras()
        } catch (e: Exception) {
            0
        }
    }

    @SuppressLint("HardwareIds")
    fun getDeviceId(context: Context): String {
        // Try to get ANDROID_ID first
        val androidId = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ANDROID_ID
        )

        // If ANDROID_ID is valid, return it
        if (!androidId.isNullOrBlank() && androidId != "9774d56d682e549c") {
            return androidId
        }

        // Otherwise, fallback to stored/generated UUID
        return getOrCreateUUID(context)
    }

    private fun getOrCreateUUID(context: Context): String {
        val prefs = context.getSharedPreferences("device_prefs", Context.MODE_PRIVATE)
        var uuid = prefs.getString("device_uuid", null)

        if (uuid == null) {
            uuid = UUID.randomUUID().toString()
            prefs.edit().putString("device_uuid", uuid).apply()
        }

        return uuid
    }

    //Notes
    /*
    1. ANDROID_ID → stable per device, survives uninstall/reinstall.
    2. Hardware info → makes collisions less likely on identical devices.
    3. SHA-256 → produces a short, consistent identifier you can store.

    Pros/Cons of Settings.Secure.ANDROID_ID:
    * Pros
    * It does not change when your app is uninstalled and reinstalled.
    *
    * Cons
    * The device is factory reset, or
    * A new user profile is created on the device.
    * */

    fun generateDeviceUniqueID(context: Context): String {
        // Base ID from Android
        val androidId = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ANDROID_ID
        ) ?: "unknown"

        // Some stable hardware info (doesn't require permissions)
        val hardwareId = listOf(
            Build.BOARD,
            Build.BRAND,
            Build.DEVICE,
            Build.HARDWARE,
            Build.MANUFACTURER,
            Build.MODEL,
            Build.PRODUCT
        ).joinToString("_")

        // Combine
        val longId = androidId + "_" + hardwareId

        // Hash with SHA-256 for fixed length and uniqueness
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest(longId.toByteArray())
        println("udid: ${digest.joinToString("") { "%02x".format(it) }}")
        return digest.joinToString("") { "%02x".format(it) }
    }
}

//32f23ae8141d8680a85d123619c433173e1725431ce6a02c7d274c9dd7c0d8a2