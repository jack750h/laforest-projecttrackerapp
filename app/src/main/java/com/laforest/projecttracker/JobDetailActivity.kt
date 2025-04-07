package com.laforest.projecttracker

import MainViewModel
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.view.WindowInsetsController
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.laforest.projecttracker.common.DeviceInfoUtil
import com.laforest.projecttracker.common.Utils
import com.laforest.projecttracker.databinding.ActivityJobDetailBinding
import com.laforest.projecttracker.entity.Devices
import com.laforest.projecttracker.entity.JobQueue
import com.laforest.projecttracker.entity.ScanStatus
import com.laforest.projecttracker.fragments.DialogSignIn
import com.laforest.projecttracker.listeners.AppListeners
import com.laforest.projecttracker.viewmodel.DevicesViewModel
import com.laforest.projecttracker.viewmodel.EmployeeViewModel
import com.laforest.projecttracker.viewmodel.JobDetailViewModel
import com.laforest.projecttracker.viewmodel.ScansViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Locale

class JobDetailActivity : AppCompatActivity(), AppListeners {

    private lateinit var binding: ActivityJobDetailBinding
    private lateinit var deviceInfo: DeviceInfoUtil

    private lateinit var viewModel: MainViewModel

    private val scanViewModel: ScansViewModel by viewModels()
    private val employeeViewModel: EmployeeViewModel by viewModels()
    private val deviceViewModel: DevicesViewModel by viewModels()
    private val jobDetailVM: JobDetailViewModel by viewModels()
    private lateinit var tableLayout: TableLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityJobDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Get reference to the TableLayout in XML
        tableLayout = findViewById(R.id.tblJobQueues)

        // Add Table Header
        addTableHeader()

        viewModel = ViewModelProvider(this)[MainViewModel::class.java]

        lifecycleScope.launch {
            jobDetailVM.getAllJobQueue { jobQues ->

                if (jobQues.isNotEmpty()) {
                    // Add Table Rows
                    for (jobQue in jobQues) {
                        addTableRow(jobQue.JobName, jobQue.DashName, jobQue.StageName)
                    }
                }

            }
        }

        deviceInfo = DeviceInfoUtil(this)
        setUIbindings()

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                // Do nothing or show a message
            }
        })

        //hideSystemUI()
    }

    //tableView

    // Function to create table headers
    private fun addTableHeader() {
        val headerRow = TableRow(this).apply {
            setBackgroundColor(Color.LTGRAY)
        }
        val headers = listOf("Job", "Dash", "Stage")

        for (header in headers) {
            val textView = createTextView(header, isHeader = true)
            headerRow.addView(textView)
        }

        tableLayout.addView(headerRow)
    }

    // Function to add a row dynamically
    private fun addTableRow(job: String, dash: String, stage: String) {
        val row = TableRow(this)

        val jobView = createTextView(job, isHeader = false)
        val dashView = createTextView(dash, isHeader = false)
        val stageView = createTextView(stage, isHeader = false)

        // Button for each row

        row.addView(jobView)
        row.addView(dashView)
        row.addView(stageView)

        tableLayout.addView(row)
    }

    fun refreshTableLayout(tableLayout: TableLayout, jobQueList: List<JobQueue>) {
        tableLayout.removeAllViews() // Remove old rows
        addTableHeader()

        if (jobQueList.isNotEmpty()) {
            // Add Table Rows
            for (job in jobQueList) {
                addTableRow(job.JobName, job.DashName, job.StageName)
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

    private fun setUIbindings() {
        val userID = intent.getStringExtra("cardNo")
        val stationName = intent.getStringExtra("StationName")
        val jobName = intent.getStringExtra("jobName")
        val dashName = intent.getStringExtra("dashName")
        val stageName = intent.getStringExtra("stageName")
        val jobNo = intent.getStringExtra("jobNo")
        val dashNo = intent.getStringExtra("dashNo")
        val stageNo = intent.getStringExtra("stageNo")

        //job no
        if (jobNo != null) {
            scanViewModel.jobNo = jobNo.toInt()
            jobDetailVM.jobNo = jobNo.toInt()
        }

        //dash no
        if (dashNo != null) {
            scanViewModel.dashNo = dashNo.toInt()
            jobDetailVM.dashNo = dashNo.toInt()
        }

        //stage no
        if (stageNo != null) {
            scanViewModel.stageNo = stageNo.toInt()
            jobDetailVM.stageNo = stageNo.toInt()
        }

        if (userID != null) {
            jobDetailVM.cardNo = userID.toInt()
            scanViewModel.cardNo = userID.toInt()
            employeeViewModel.getEmployeeByCardNo(userID) { employee ->
                if (employee != null) {
                    binding.txtUser.text = "In Charge: ${employee.fullName}"
                    jobDetailVM.employeeNo = employee.employeeID
                    scanViewModel.employeeNo = employee.employeeID
                }
            }
        }

        val serial = deviceInfo.getAndroidID(applicationContext)
        deviceViewModel.getDeviceBySerial(serial) { device ->
            if (device != null) {
                jobDetailVM.deviceID = device.id
                scanViewModel.deviceID = device.id
            }
        }

        binding.txtUser.text = "User Logged: ${userID}"
        if (stationName != null) {
            jobDetailVM.stationName = stationName
            binding.txtJobStation.text = stationName
        }

        if (jobName != null) {
            binding.txtJobDetails.text = "Job : $jobName"
        }

        if (dashName != null) {
            binding.txtJobDash.text = "Dash : $dashName"
        }

        if (stageName != null) {
            binding.txtJobStage.text = "Stage : $stageName"
        }

        binding.btnSwitchUser.setOnClickListener {

        }

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnOut.setOnClickListener {

        }

        binding.btnDone.setOnClickListener {
            //check if job has multiple user involved
            val dialogFragment = DialogSignIn()
            dialogFragment.show(supportFragmentManager, "DialogSignIn")
        }
    }

    private fun goToMainView() {
        lifecycleScope.launch {
            scanViewModel.syncScans()
        }
        val intent = Intent(this, MainActivity::class.java)
        intent.putExtra("executeMethod", true)
        startActivity(intent)
        finish()
    }

    private fun updateJobActivity(cardNo: String) {
        jobDetailVM.cardNo = cardNo.toInt()
        scanViewModel.cardNo = cardNo.toInt()
        employeeViewModel.getEmployeeByCardNo(cardNo) { employee ->
            if (employee != null) {
                binding.txtUser.text = "In Charge: ${employee.fullName}"
                jobDetailVM.employeeNo = employee.employeeID
                scanViewModel.employeeNo = employee.employeeID
            }
        }
    }

    override fun onStart() {
        super.onStart()
        //hideSystemUI()
    }

    private fun hideSystemUI() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val insetsController = window.insetsController
            insetsController?.apply {
                hide(android.view.WindowInsets.Type.systemBars())
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    systemBarsBehavior = WindowInsetsController.BEHAVIOR_DEFAULT
                }
            }
        } else {
            window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        or View.SYSTEM_UI_FLAG_FULLSCREEN
                        or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                )
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            //hideSystemUI()
        }
    }

    private fun showConfirmationDialog(status: String, user: Int) {
        Utils.showConfirmationDialog(this,
            getString(R.string.confirmation),
            getString(R.string.confirmation_job, status),
            getString(R.string.yes),
            getString(R.string.no), onYes = {
                CoroutineScope(Dispatchers.Main).launch {
                    val stat = scanViewModel.batchInsertScans(
                        jobDetailVM.jobNo,
                        jobDetailVM.dashNo,
                        jobDetailVM.stageNo,
                        status
                    )
                    if (stat) {
                        scanViewModel.updateScanIncharge(
                            user,
                            jobDetailVM.jobNo,
                            jobDetailVM.dashNo,
                            jobDetailVM.stageNo,
                            ScanStatus.IN.toString(),0)

                        Handler(Looper.getMainLooper()).postDelayed({
                            goToMainView()
                        }, 2000)
                    }
                }
            }, onNo = {

            })
    }

    //App listeners
    override fun updateUI() {

    }

    override fun onPinSuccess() {

    }
    override suspend fun onRegistrationSuccess(device: Devices) {

    }

    override suspend fun signInCallBack(msg: String,
                                        status: String,
                                        user1: Int?,
                                        emplNo1: Int?,
                                        user2: Int?,
                                        emplNo2: Int?) {

        lifecycleScope.launch {
            if (user1 != null) {
                //save employee number to scan
                val exist = scanViewModel.isScanExistForEmployee(user1,status)
                val signInExist = scanViewModel.isScanExistForEmployee(user1,ScanStatus.IN.toString())
                val inCharge = scanViewModel.isEmployeeInCharge(user1)
                val hasMoreUserToThisJob = scanViewModel.hasMoreUserLoggedIn()

                when (status) {
                    ScanStatus.IN.toString() -> {
                        when(exist) {
                            true -> {
                                Utils.showToast(getString(R.string.record_check, "logged in"))
                            }
                            false -> {
                                if (emplNo1 != null) {
                                    scanViewModel.saveScan(user1,
                                        emplNo1,
                                        jobDetailVM.jobNo,
                                        jobDetailVM.dashNo,
                                        jobDetailVM.stageNo,
                                        status,
                                        jobDetailVM.deviceID) {
                                        Utils.showToast(getString(R.string.record_add, "logged in"))
                                    }
                                } else {
                                    Utils.showToast(getString(R.string.employee_not_found))
                                }
                            }
                        }

                    }
                    ScanStatus.OUT.toString() -> {
                        when(inCharge && hasMoreUserToThisJob) {
                            true -> {
                                showConfirmationDialog(status, user1)
                            }
                            false -> {
                                //check if sign in record exist
                                when(signInExist){
                                    true -> {
                                        if (emplNo1 != null) {
                                            scanViewModel.saveScan(user1,
                                                emplNo1,
                                                jobDetailVM.jobNo,
                                                jobDetailVM.dashNo,
                                                jobDetailVM.stageNo,
                                                status,
                                                jobDetailVM.deviceID) {
                                                Utils.showToast(getString(R.string.record_add, "logged out"))
                                                if (inCharge) {
                                                        scanViewModel.updateScanIncharge(
                                                            user1,
                                                            jobDetailVM.jobNo,
                                                            jobDetailVM.dashNo,
                                                            jobDetailVM.stageNo,
                                                            ScanStatus.IN.toString(),0)

                                                    Handler(Looper.getMainLooper()).postDelayed({
                                                        goToMainView()
                                                    }, 2000)
                                                }
                                            }
                                        } else {
                                            Utils.showToast(getString(R.string.employee_not_found))
                                        }
                                    }
                                    false -> {
                                        Utils.showToast(getString(R.string.user_not_sign_in))
                                    }
                                }
                            }
                        }
                    }
//                    ScanStatus.DONE.toString() -> {
//                        when(inCharge && hasMoreUserToThisJob) {
//                            true -> {
//                                showConfirmationDialog(status, user1)
//                            }
//                            false -> {
//                                //check if sign in record exist
//                                when(signInExist){
//                                    true -> {
//                                        if (emplNo1 != null) {
//                                            scanViewModel.saveScan(user1,
//                                                emplNo1,
//                                                jobDetailVM.jobNo,
//                                                jobDetailVM.dashNo,
//                                                jobDetailVM.stageNo,
//                                                status,
//                                                jobDetailVM.deviceID) {
//                                                Utils.showToast(getString(R.string.record_add, status.lowercase(
//                                                    Locale.getDefault())))
//                                                if (inCharge) {
//                                                    scanViewModel.updateScanIncharge(
//                                                        user1,
//                                                        jobDetailVM.jobNo,
//                                                        jobDetailVM.dashNo,
//                                                        jobDetailVM.stageNo,
//                                                        ScanStatus.IN.toString(),0)
//                                                    Handler(Looper.getMainLooper()).postDelayed({
//                                                        goToMainView()
//                                                    }, 2000)
//
//                                                }
//                                            }
//                                        } else {
//                                            Utils.showToast(getString(R.string.employee_not_found))
//                                        }
//
//                                    }
//                                    false -> {
//                                        Utils.showToast(getString(R.string.user_not_sign_in))
//                                    }
//                                }
//                            }
//                        }
//                    }
//                    ScanStatus.SWITCH.toString() -> {
//                        when(inCharge) {
//                            true -> {
//                                if (user2 != null && emplNo2 != null && emplNo1 != null && user1 != user2){
//                                    scanViewModel.saveScan(user1,
//                                        emplNo1,
//                                        jobDetailVM.jobNo,
//                                        jobDetailVM.dashNo,
//                                        jobDetailVM.stageNo,
//                                        ScanStatus.SWITCH.toString(),
//                                        jobDetailVM.deviceID) {
//                                        //update the InCharge of this user
//
//                                        scanViewModel.updateScanIncharge(
//                                            user1,
//                                            jobDetailVM.jobNo,
//                                            jobDetailVM.dashNo,
//                                            jobDetailVM.stageNo,
//                                            ScanStatus.IN.toString(),0)
//                                    }
//
//                                    scanViewModel.saveScan(user2,
//                                        emplNo2,
//                                        jobDetailVM.jobNo,
//                                        jobDetailVM.dashNo,
//                                        jobDetailVM.stageNo,
//                                        ScanStatus.IN.toString(),
//                                        jobDetailVM.deviceID, 1) {
//                                        Utils.showToast(getString(R.string.record_add, status.lowercase(Locale.getDefault())))
//                                        updateJobActivity(user2.toString())
//                                    }
//
//                                } else {
//                                    if (user1 == user2) {
//                                        Utils.showToast(getString(R.string.switch_error_same_user))
//                                    }
//                                }
//                            }
//                            false -> {
//                                Utils.showToast(getString(R.string.switch_error))
//                            }
//                        }
//                    }
                    else -> {
                        //else here
                        Utils.showToast(getString(R.string.employee_not_found))
                    }
                }
            } else {
                Utils.showToast(getString(R.string.employee_not_found))
            }
        }

    }
}