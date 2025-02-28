package com.laforest.projecttracker
import android.content.Intent
import android.widget.Toast
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.laforest.projecttracker.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.IntentFilter
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.widget.TextView
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import com.laforest.projecttracker.api_classes.APIClient
import com.laforest.projecttracker.common.DeviceInfoUtil
import com.laforest.projecttracker.fragments.DevicePinCode
import com.laforest.projecttracker.listeners.AppListeners
import com.honeywell.aidc.AidcManager
import com.honeywell.aidc.BarcodeFailureEvent
import com.honeywell.aidc.BarcodeReadEvent
import com.honeywell.aidc.BarcodeReader
import com.honeywell.aidc.BarcodeReader.BarcodeListener
import com.laforest.projecttracker.entity.Devices
import com.laforest.projecttracker.viewmodel.DevicesViewModel
import java.lang.Compiler.enable
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.laforest.projecttracker.common.Constants.SCANNER_INTENT


class MainActivity : AppCompatActivity(), AppListeners, BarcodeListener  {
    private lateinit var binding: ActivityMainBinding
    private lateinit var projectAppTextview: TextView

    private val requiredTaps = 4 // Number of taps needed
    private var tapCount = 0 // Current tap count
    private val resetDelay: Long = 2000 // Reset after 2 seconds of inactivity
    private val handler = Handler(Looper.getMainLooper())

    //Barcode scanner
    private var barcodeReader: BarcodeReader? = null
    private var aidcManager: AidcManager? = null

    private val deviceViewModel: DevicesViewModel by viewModels()
    private var stationDevice: Devices? = null
    private var stationName: String = ""
    private lateinit var deviceInfo: DeviceInfoUtil

    private val barcodeReceiver: BroadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == SCANNER_INTENT) {
                val scannedData = intent.getStringExtra("data")
                println("MainActivity Scanned Data: $scannedData")
                binding.txtCard.setText(scannedData)
            }
        }
    }

    private val syncReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            println("✅ Local Broadcast Received!")
            println("🔍 Intent Action: ${intent?.action}")

            // Get extra data if available
            val syncStatus = intent?.getStringExtra("device_sync")
            println("📢 Sync Status: $syncStatus")

            if (syncStatus.equals("Success")) {
                updateScreen()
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
        deviceInfo = DeviceInfoUtil(this)

        projectAppTextview = findViewById(R.id.txtStation)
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

        //local broadcast receiver
        // Register receiver using LocalBroadcastManager
        LocalBroadcastManager.getInstance(this).registerReceiver(syncReceiver, IntentFilter("DEVICES_SYNC_COMPLETED"))

        // Register the BroadcastReceiver when the activity starts
        val filter = IntentFilter(SCANNER_INTENT)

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

    private fun updateScreen() {
        val serial = deviceInfo.getAndroidID(applicationContext)
        deviceViewModel.getDeviceBySerial(serial) { device ->
            if (device != null) {
                stationDevice = device
                stationName = device.Name
                binding.txtStation.text = device.Name
            }
        }
    }

    //btnIn_Scan

    private fun setupClickListeners() {
        // Employee IN Btn
        binding.btnInScan.setOnClickListener {
            val cardNo = binding.txtCard.text?.toString()?.trim().orEmpty()

            if (cardNo.isNotEmpty()) {
                startActivity(Intent(this, MainActivityJobSelect::class.java).apply {
                    putExtra("cardNo", cardNo)
                    putExtra("StationName", stationName)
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

    private fun showDeviceList() {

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
        LocalBroadcastManager.getInstance(this).unregisterReceiver(syncReceiver)
        super.onDestroy()
    }

}