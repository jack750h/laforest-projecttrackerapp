package com.laforest.projecttracker
import MainViewModel
import android.content.Intent
import android.widget.Toast
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.laforest.projecttracker.databinding.ActivityMainBinding
import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.IntentFilter
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.TextView
import androidx.activity.viewModels
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.laforest.projecttracker.common.DeviceInfoUtil
import com.laforest.projecttracker.fragments.DevicePinCode
import com.laforest.projecttracker.listeners.AppListeners
import com.laforest.projecttracker.entity.Devices
import com.laforest.projecttracker.viewmodel.DevicesViewModel
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.laforest.projecttracker.common.BarcodeScannerHelper
import com.laforest.projecttracker.common.Constants
import com.laforest.projecttracker.common.Utils
import com.laforest.projecttracker.entity.ScanStatus
import com.laforest.projecttracker.entity.ScanWithEmployee
import com.laforest.projecttracker.fragments.DeviceRegistration
import com.laforest.projecttracker.fragments.DialogSignIn
import com.laforest.projecttracker.fragments.JobSelectDialogFragment
import com.laforest.projecttracker.viewmodel.EmployeeViewModel
import com.laforest.projecttracker.viewmodel.ScansViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Locale


class MainActivity : AppCompatActivity(), AppListeners  {
    private lateinit var binding: ActivityMainBinding
    private lateinit var projectAppTextview: TextView

    private val requiredTaps = 4 // Number of taps needed
    private var tapCount = 0 // Current tap count
    private val resetDelay: Long = 2000 // Reset after 2 seconds of inactivity
    private val handler = Handler(Looper.getMainLooper())

    private val deviceViewModel: DevicesViewModel by viewModels()
    private val employeeViewModel: EmployeeViewModel by viewModels()
    private val scansViewModel: ScansViewModel by viewModels()
    private lateinit var mainVM: MainViewModel

    private var stationDevice: Devices? = null
    private var stationName: String = ""
    private lateinit var deviceInfo: DeviceInfoUtil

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

        // Get the ViewModel that is shared across activities
        mainVM = ViewModelProvider(this)[MainViewModel::class.java]

        if (intent.getBooleanExtra("executeMethod", false)) {
            CoroutineScope(Dispatchers.Main).launch {
                scansViewModel.clearScansTable()
            }
        }

        //local broadcast receiver
        // Register receiver using LocalBroadcastManager
        LocalBroadcastManager.getInstance(this).registerReceiver(syncReceiver, IntentFilter("DEVICES_SYNC_COMPLETED"))

        binding.btnMainAction.visibility =
            if (Constants.isSideViewLogin) View.GONE else View.VISIBLE

        binding.scanRightView.visibility = if (Constants.isSideViewLogin) View.VISIBLE else View.GONE

        // Set a callback to receive scanned data
        if (Constants.isSideViewLogin) {

            BarcodeScannerHelper.setScanCallback { scannedData ->
                runOnUiThread {
                    binding.txtCard.setText(scannedData)
                }
            }
        }

        // Start scanning
        BarcodeScannerHelper.startScanning()
        updateScreen()

        // Add Table Header
        addTableHeader()
    }

    override fun onStart() {
        super.onStart()
        if (Constants.isSideViewLogin) {
            binding.txtCard.setText("")
        }

    }

    override fun onResume() {
        super.onResume()
        getListOfUsersSignIn()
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

    private fun getListOfUsersSignIn() {
        val serial = deviceInfo.getAndroidID(applicationContext)
        deviceViewModel.getDeviceBySerial(serial) { device ->
            if (device != null) {
                refreshTableLayout(binding.tblUserLoggedList, emptyList())
                lifecycleScope.launch {
                     mainVM.getUsersCurrentlySignedIn(device.id)
                    for (item in mainVM.employeeList) {
                        addTableRow(item.scan.CardNo.toString(),
                            item.employee.fullName, item.JobName,
                            item.DashName,
                            item.StageName)
                    }
                }
           }
        }
    }

    //btnIn_Scan

    private fun setupClickListeners() {
        // Employee IN Btn
        if (Constants.isSideViewLogin) {
            binding.btnTimeIn.setOnClickListener {
                verifyDevice(ScanStatus.IN, binding.txtCard.text?.toString()?.trim().orEmpty())
            }

            binding.btnTimeOut.setOnClickListener {
                verifyDevice(ScanStatus.OUT,binding.txtCard.text?.toString()?.trim().orEmpty())
            }

            binding.btnComplete.setOnClickListener {
                verifyDevice(ScanStatus.COMPLETE,binding.txtCard.text?.toString()?.trim().orEmpty())
            }
        } else {
            binding.btnMainAction.setOnClickListener {
                //check if job has multiple user involved
                val dialogFragment = DialogSignIn()
                dialogFragment.show(supportFragmentManager, "DialogSignIn")
            }
        }
    }

    private fun verifyDevice(scanStatus: ScanStatus, cardNo: String) {
        //validate if user exist in the employee table
        val serial = deviceInfo.getAndroidID(applicationContext)
        CoroutineScope(Dispatchers.Main).launch {
            val serialExist =  deviceViewModel.deviceExistBySerial(serial)
            if (serialExist) {
                if (cardNo.isNotEmpty()) {
                    //scansViewModel.clearScansTable()
                    //showJobSelectDialog(cardNo)
                    showJobSelect(cardNo, scanStatus)
                } else {
                    showToast(getString(R.string.enter_number_error))

                }
            } else {
                showToast(getString(R.string.device_not_register))
            }
        }
    }

    private fun showJobSelectDialog(cardNo: String) {
        employeeViewModel.getEmployeeByCardNo(cardNo) { employee ->
            if (employee != null) {
                val dialog = JobSelectDialogFragment.newInstance(cardNo, employee.employeeID)
                dialog.show(supportFragmentManager, "JobSelectDialogFragment")
            } else {
                showToast(getString(R.string.employee_not_found))
            }
        }
    }

    private fun showJobSelect(cardNo: String, action: ScanStatus) {
        val intent = Intent(this, MainActivityJobSelect::class.java).apply {
            putExtra("cardNo", cardNo)
            putExtra("StationName", stationName)
            putExtra("scanStatus", action.toString())
        }

        scansViewModel.getScanDetailsOfUser(cardNo, ScanStatus.IN.toString()) { scan ->
            if (scan != null) {
                intent.putExtra("scanDetails", scan)
                startActivity(intent)
            } else {
                handleEmployeeNotFound(cardNo, action, intent)
            }
        }
    }

    private fun handleEmployeeNotFound(cardNo: String, action: ScanStatus, intent: Intent) {
        employeeViewModel.getEmployeeByCardNo(cardNo) { employee ->
            if (employee != null) {
                startActivity(intent)
            } else {
                showToast(getString(R.string.employee_not_found))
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

    override fun onScanUser(status: ScanStatus, cardNo: String) {
        verifyDevice(status, cardNo)
    }

    private fun showDeviceList() {

        val intent = Intent(this, DeviceList::class.java)
        startActivity(intent)
    }

    override fun onDestroy() {
        BarcodeScannerHelper.stopScanning()
        LocalBroadcastManager.getInstance(this).unregisterReceiver(syncReceiver)
        super.onDestroy()
    }

    //Table List methods

    private fun addTableHeader() {
        val headerRow = TableRow(this).apply {
            setBackgroundColor(Color.LTGRAY)
        }
        val headers = listOf("Card #", "Name", "Job", "Dash", "Stage")

        for (header in headers) {
            val textView = createTextView(header, isHeader = true)
            headerRow.addView(textView)
        }

        binding.tblUserLoggedList.addView(headerRow)
    }

    // Function to add a row dynamically
    private fun addTableRow(id: String, name: String, job: String, dash: String, stage: String) {
        val row = TableRow(this)

        val idView = createTextView(id, isHeader = false)
        val nameView = createTextView(name, isHeader = false)
        val jobName = createTextView(job, isHeader = false)
        val dashName = createTextView(dash, isHeader = false)
        val stageName = createTextView(stage, isHeader = false)

        row.addView(idView)
        row.addView(nameView)
        row.addView(jobName)
        row.addView(dashName)
        row.addView(stageName)

        binding.tblUserLoggedList.addView(row)
    }

    private fun refreshTableLayout(tableLayout: TableLayout, dataList: List<ScanWithEmployee>) {
        tableLayout.removeAllViews() // Remove old rows
        addTableHeader()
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

}