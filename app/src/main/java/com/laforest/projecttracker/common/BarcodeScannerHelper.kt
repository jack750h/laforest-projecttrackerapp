package com.laforest.projecttracker.common

import android.annotation.SuppressLint
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import com.honeywell.aidc.*
import com.honeywell.aidc.AidcManager
import com.honeywell.aidc.BarcodeFailureEvent
import com.honeywell.aidc.BarcodeReadEvent
import com.honeywell.aidc.BarcodeReader
import com.honeywell.aidc.BarcodeReader.BarcodeListener

object BarcodeScannerHelper : BarcodeListener {

    private var barcodeReader: BarcodeReader? = null
    @SuppressLint("StaticFieldLeak")
    private var aidcManager: AidcManager? = null
    private val handler = Handler(Looper.getMainLooper())
    private var scanCallback: ((String) -> Unit)? = null // Callback for scanned data

    // Initialize scanner (Call this in Application class)
    fun initialize(context: Context) {
        AidcManager.create(context) { manager ->
            aidcManager = manager
            barcodeReader = manager.createBarcodeReader()

            barcodeReader?.let {
                it.addBarcodeListener(this)
                it.claim()
                configureScanner()
            } ?: run {
                Toast.makeText(context, "Scanner initialization failed!", Toast.LENGTH_LONG).show()
            }
        }
    }

    // Set a callback function to handle scanned data
    fun setScanCallback(callback: (String) -> Unit) {
        scanCallback = callback
    }

    // Start scanning
    fun startScanning() {
        barcodeReader?.release()
        barcodeReader?.claim()
        handler.postDelayed({ barcodeReader?.softwareTrigger(true) }, 500)
    }

    // Stop scanning
    fun stopScanning() {
        barcodeReader?.release()
    }

    // Barcode scan event
    override fun onBarcodeEvent(event: BarcodeReadEvent) {
        val scannedData = event.barcodeData
        scanCallback?.invoke(scannedData) // Send data to callback

        // Restart scanning automatically
        handler.postDelayed({ startScanning() }, 800)
    }

    override fun onFailureEvent(event: BarcodeFailureEvent) {
        handler.postDelayed({ startScanning() }, 800)
    }

    private fun configureScanner() {
        val properties = mapOf(
            BarcodeReader.PROPERTY_CODE_128_ENABLED to true,
            BarcodeReader.PROPERTY_EAN_13_ENABLED to true
        )
        barcodeReader?.setProperties(properties)
    }

    // Cleanup resources
    fun release() {
        handler.removeCallbacksAndMessages(null)
        barcodeReader?.release()
        aidcManager?.close()
    }
}
