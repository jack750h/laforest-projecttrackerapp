package com.laforest.projecttracker

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.view.ViewGroup
import android.widget.Button
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.laforest.projecttracker.api_classes.APIClient
import com.laforest.projecttracker.common.DeviceInfoUtil
import com.laforest.projecttracker.databinding.ActivityDeviceListBinding
import com.laforest.projecttracker.entity.Devices
import com.laforest.projecttracker.fragments.DeviceRegistration
import com.laforest.projecttracker.listeners.AppListeners
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch



class DeviceList : AppCompatActivity(), AppListeners {
    private lateinit var binding: ActivityDeviceListBinding
    private var apiClient = APIClient(ProjectTracker.database)
    private lateinit var dataList: List<Devices>
    private lateinit var tableLayout: TableLayout
    private lateinit var deviceInfo: DeviceInfoUtil

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        binding = ActivityDeviceListBinding.inflate(layoutInflater)
        val view = binding.root
        setContentView(view)

        deviceInfo = DeviceInfoUtil(this)

        setupClickListeners()
        // Get reference to the TableLayout in XML
        tableLayout = findViewById(R.id.tblDeviceList)

        // Add Table Header
        addTableHeader()
        getDeviceInfo()


        lifecycleScope.launch {
            //apiClient.initDatabase(applicationContext)
            dataList = apiClient.fetchDevicesFromAPI()

            if (dataList.isNotEmpty()) {
                // Add Table Rows
                for (device in dataList) {
                    addTableRow(device.id.toString(), device.Name, device.DeviceSerialNo, device.IP)
                }
            }
        }
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener {
            val intent = Intent("DEVICES_SYNC_COMPLETED")
            intent.putExtra("device_sync", "Success") // Add extra data
            LocalBroadcastManager.getInstance(ProjectTracker.instance.applicationContext).sendBroadcast(intent)
            finish()
        }

        binding.btnAddDevice.setOnClickListener{
            //Edited: Sept. 22, 2025
            //Replace to have a hybrid combination of deviceID
//            val dialogFragment = DeviceRegistration.newInstance("Add New Device", false,
//                 -1, "", deviceInfo.getAndroidID(applicationContext),
//                deviceInfo.getIPAddress())
            val dialogFragment = DeviceRegistration.newInstance("Add New Device", false,
                -1, "", deviceInfo.getAndroidID(applicationContext),
                deviceInfo.getIPAddress())
            dialogFragment.show(supportFragmentManager, "DeviceRegistration")
        }

        binding.btnRefresh.setOnClickListener {
            CoroutineScope(Dispatchers.IO).launch {
                val devices = apiClient.fetchDevicesFromAPI()
                runOnUiThread {
                    refreshTableLayout(findViewById(R.id.tblDeviceList), devices)
                }
            }
        }
    }

    private fun getDeviceInfo() {
        val info = """
            ${deviceInfo.getBasicDeviceInfo()}
            
            ${deviceInfo.getCPUInfo()}
            CPU Cores: ${deviceInfo.getNumberOfCores()}
            CPU Frequency: ${deviceInfo.getCPUFrequency()}
            
            RAM: ${deviceInfo.getTotalRAM()} GB
            Storage: ${deviceInfo.getTotalStorage()} GB
            
            Screen: ${deviceInfo.getScreenResolution()}
            GPU: ${deviceInfo.getGPUInfo()}
            
            MAC Address: ${deviceInfo.getMacAddress()}
            IP Address: ${deviceInfo.getIPAddress()}
            
            ${deviceInfo.getSensorList()}
            
            ${deviceInfo.getBatteryInfo()}
            
            Number of Cameras: ${deviceInfo.getNumberOfCameras()}
        """.trimIndent()
        println("DEVICE INFO: $info")
    }

    // Function to create table headers
    private fun addTableHeader() {
        val headerRow = TableRow(this).apply {
            setBackgroundColor(Color.LTGRAY)
        }
        val headers = listOf("ID", "Name", "Serial", "IP", "Action")

        for (header in headers) {
            val textView = createTextView(header, isHeader = true)
            headerRow.addView(textView)
        }

        tableLayout.addView(headerRow)
    }

    // Function to add a row dynamically
    private fun addTableRow(id: String, name: String, serial: String, ipaddress: String) {
        val row = TableRow(this)

        val idView = createTextView(id, isHeader = false)
        val nameView = createTextView(name, isHeader = false)
        val serialView = createTextView(serial, isHeader = false)
        val ipView = createTextView(ipaddress, isHeader = false)

        // Button for each row

        val actionButton = Button(this).apply {
            text = "Edit"
            setOnClickListener {
                val dialogFragment = DeviceRegistration.newInstance("Edit Device", true, id.toInt(),
                    name, deviceInfo.getAndroidID(applicationContext),
                    deviceInfo.getIPAddress())
                dialogFragment.show(supportFragmentManager, "DeviceRegistration")
            }
        }

        row.addView(idView)
        row.addView(nameView)
        row.addView(serialView)
        row.addView(ipView)
        row.addView(actionButton)

        tableLayout.addView(row)
    }

    private fun refreshTableLayout(tableLayout: TableLayout, dataList: List<Devices>) {
        tableLayout.removeAllViews() // Remove old rows
        addTableHeader()

        if (dataList.isNotEmpty()) {
            // Add Table Rows
            for (device in dataList) {
                addTableRow(device.id.toString(), device.Name, device.DeviceSerialNo, device.IP)
            }
        }
    }

    // Function to create a styled TextView
    private fun createTextView(text: String, isHeader: Boolean): TextView {
        return TextView(this).apply {
            this.text = text
            setPadding(16, 16, 16, 16)
            layoutParams = TableRow.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f
            )
            if (isHeader) {
                setTextColor(Color.BLACK)
                setBackgroundColor(Color.LTGRAY)
            }
        }
    }

    override fun onPinSuccess() {}

    override suspend fun onRegistrationSuccess(device: Devices) {
        CoroutineScope(Dispatchers.IO).launch {
            val devices = apiClient.fetchDevicesFromAPI()
            runOnUiThread {
                refreshTableLayout(findViewById(R.id.tblDeviceList), devices)
            }
        }
    }
}