package com.laforest.projecttracker
import android.content.Intent
import android.widget.Toast
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import com.laforest.projecttracker.api_classes.RetrofitClient
import com.laforest.projecttracker.dao.DashDao
import com.laforest.projecttracker.dao.JobDao
import com.laforest.projecttracker.dao.ScanDao
import com.laforest.projecttracker.dao.StageDao
import com.laforest.projecttracker.database.AppDatabase
import com.laforest.projecttracker.databinding.ActivityMainBinding
import com.laforest.projecttracker.entity.Job
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.google.gson.JsonParseException
import android.accounts.NetworkErrorException
import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.IntentFilter
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.navigation.findNavController
import com.laforest.projecttracker.api_classes.APIClient
import com.laforest.projecttracker.common.DeviceInfoUtil
import com.laforest.projecttracker.dao.DeviceDao
import com.laforest.projecttracker.fragments.DevicePinCode
import com.laforest.projecttracker.listeners.AppListeners
import androidx.navigation.findNavController
import androidx.navigation.fragment.NavHostFragment
import com.honeywell.aidc.AidcManager
import com.honeywell.aidc.BarcodeFailureEvent
import com.honeywell.aidc.BarcodeReadEvent
import com.honeywell.aidc.BarcodeReader
import com.honeywell.aidc.BarcodeReader.BarcodeListener
import java.lang.Compiler.enable



class MainActivity : AppCompatActivity(), AppListeners, BarcodeListener  {
    private lateinit var binding: ActivityMainBinding
    private lateinit var projectAppTextview: TextView

    private val requiredTaps = 4 // Number of taps needed
    private var tapCount = 0 // Current tap count
    private val resetDelay: Long = 2000 // Reset after 2 seconds of inactivity
    private val handler = Handler(Looper.getMainLooper())

    private var apiClient = APIClient(ProjectTracker.database)

    //Barcode scanner
    private var barcodeReader: BarcodeReader? = null
    private var aidcManager: AidcManager? = null

    private val barcodeReceiver: BroadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == "com.honeywell.decode.intent.action.EDIT_DATA") {
                val scannedData = intent.getStringExtra("data")
                println("MainActivity Scanned Data: $scannedData")
                binding.txtCard.setText(scannedData)
            }
        }
    }

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        val view = binding.root
        setContentView(view)
        setupClickListeners()
        lifecycleScope.launch {
            //apiClient.initDatabase(applicationContext)
            syncApp()
        }

        projectAppTextview = findViewById(R.id.textView)
        projectAppTextview.setOnClickListener { registerTap() }

        // Initialize the Honeywell scanner
        AidcManager.create(this) { manager ->
            aidcManager = manager
            barcodeReader = manager.createBarcodeReader()

            barcodeReader?.apply {
                addBarcodeListener(this@MainActivity)
                enable()
            }
        }

        // Register the BroadcastReceiver when the activity starts
        val filter = IntentFilter("com.honeywell.decode.intent.action.EDIT_DATA")

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) { // Android 14+
            ContextCompat.registerReceiver(
                this,
                barcodeReceiver,
                filter,
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
        } else {
            registerReceiver(barcodeReceiver, filter)
        }
    }

    private suspend fun syncApp()
    {
        getAllJobsFromAPI()
        getAllDevices()
    }

    private suspend fun getAllJobsFromAPI() {
        try {
            val jobs = apiClient.fetchJobsFromAPI()  // Fetch jobs using the refactored function

            if (jobs.isNotEmpty()) {
                withContext(Dispatchers.Main) {
                    //showToast("Successfully synced ${jobs.size} jobs")
                }
            }
        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                showError(apiClient.handleSyncError(e))
            }
        }
    }

    private suspend fun getAllDevices() {
        try {
            val devices = apiClient.fetchDevicesFromAPI()  // Fetch devices using the refactored function

            if (devices.isNotEmpty()) {
                withContext(Dispatchers.Main) {
                    //showToast("Successfully synced ${devices.size} devices")
                }
            }
        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                showError(apiClient.handleSyncError(e))
            }
        }
    }

    private fun showError(message: String) {
        runOnUiThread {
            AlertDialog.Builder(this)
                .setTitle("Error")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show()
        }
    }

    private suspend fun initDatabase(context: Context) {
        syncApp()
    }

    //btnIn_Scan

    private fun setupClickListeners() {
        // Employee IN Btn
        binding.btnInScan.setOnClickListener {
            val cardNo = binding.txtCard.text?.toString()?.trim().orEmpty()

            if (cardNo.isNotEmpty()) {
                startActivity(Intent(this, MainActivityJobSelect::class.java).apply {
                    putExtra("cardNo", cardNo)
                })
            } else {
                showToast("Please Scan Your Card First")
            }
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    private fun showMessageDialog(title: String, message: String) {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun registerTap() {
        tapCount++

        // Reset counter if user is inactive for too long
        handler.removeCallbacksAndMessages(null)
        handler.postDelayed({ tapCount = 0 }, resetDelay)

        if (tapCount == requiredTaps) {
            tapCount = 0 // Reset counter
            showPinDialog()
        }
    }

    private fun showPinDialog() {
        val dialogFragment = DevicePinCode()
        dialogFragment.show(supportFragmentManager, "DevicePinCode")
    }

    //Listeners
    // Handle success callback
    override fun onPinSuccess() {
        Toast.makeText(this, "PIN Verified Successfully!", Toast.LENGTH_SHORT).show()
        showDeviceList()
    }

    fun showDeviceList() {

        val intent = Intent(this, DeviceList::class.java)
        startActivity(intent)
    }

    //Barcode Listeners

    // Handle successful scan
    override fun onBarcodeEvent(event: BarcodeReadEvent) {
        runOnUiThread {
            Toast.makeText(this, "Scanned: ${event.barcodeData}", Toast.LENGTH_SHORT).show()
        }
    }

    // Handle scan failure
    override fun onFailureEvent(event: BarcodeFailureEvent) {
        runOnUiThread {
            Toast.makeText(this, "Scan failed!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        barcodeReader?.release()
        aidcManager?.close()
        super.onDestroy()
    }

}