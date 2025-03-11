package com.laforest.projecttracker.common

import android.content.Intent
import android.widget.Toast
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.laforest.projecttracker.ProjectTracker
import com.laforest.projecttracker.api_classes.APIClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object DataSync {
    private var apiClient = APIClient(ProjectTracker.database)

    suspend fun syncronizeData() {
        withContext(Dispatchers.IO) {
            try {
                withContext(Dispatchers.Main) {
                    Toast.makeText(ProjectTracker.instance.applicationContext, "Downloading data...", Toast.LENGTH_SHORT).show()
                }

                //Sync Devices
                val devices = apiClient.fetchDevicesFromAPI()
                println("devices size : ${devices.size}")

                //Sync employees
                apiClient.fetchEmployeesFromAPI()

                // Sync Jobs
                apiClient.fetchJobsFromAPI()

                // Sync Dashes
                apiClient.fetchDashesFromAPI()

                // Sync Stages
                apiClient.fetchStagesFromAPI()

                //Sync JobsQueue
                val deviceInfo = DeviceInfoUtil(ProjectTracker.instance.applicationContext)
                val serial = deviceInfo.getAndroidID(ProjectTracker.instance.applicationContext)
                val device = devices.find { it.DeviceSerialNo == serial }

                if (device != null) {
                    apiClient.fetchJobQueFromAPI(device.id)
                }

                //Sync scan Data
                apiClient.syncScanData()

                withContext(Dispatchers.Main) {
                    Toast.makeText(ProjectTracker.instance.applicationContext, "Sync completed successfully", Toast.LENGTH_SHORT).show()
                    if (devices.isNotEmpty()) {
                        val intent = Intent("DEVICES_SYNC_COMPLETED")
                        intent.putExtra("device_sync", "Success") // Add extra data
                        LocalBroadcastManager.getInstance(ProjectTracker.instance.applicationContext).sendBroadcast(intent)
                    }
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    println("Sync failed: ${e.message}")
                    Toast.makeText(ProjectTracker.instance.applicationContext, "Sync failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    suspend fun syncScans() {
        apiClient.syncScanData()
    }
}