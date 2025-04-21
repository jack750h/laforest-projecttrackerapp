package com.laforest.projecttracker

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import androidx.appcompat.app.AppCompatActivity
import com.laforest.projecttracker.databinding.ActivityMainJobSelectBinding
import com.laforest.projecttracker.entity.Job
import androidx.activity.viewModels
import com.laforest.projecttracker.adapters.ScanDetails
import com.laforest.projecttracker.adapters.SpinnerAdapter
import com.laforest.projecttracker.common.DeviceInfoUtil
import com.laforest.projecttracker.common.Utils
import com.laforest.projecttracker.entity.Dash
import com.laforest.projecttracker.entity.DashAndStageDetails
import com.laforest.projecttracker.entity.JobWithDetails
import com.laforest.projecttracker.entity.ScanStatus
import com.laforest.projecttracker.viewmodel.DashViewModel
import com.laforest.projecttracker.viewmodel.DevicesViewModel
import com.laforest.projecttracker.viewmodel.EmployeeViewModel
import com.laforest.projecttracker.viewmodel.JobSelectViewModel
import com.laforest.projecttracker.viewmodel.JobsViewModel
import com.laforest.projecttracker.viewmodel.ScansViewModel
import com.laforest.projecttracker.viewmodel.StageViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivityJobSelect : AppCompatActivity() {
    private lateinit var binding: ActivityMainJobSelectBinding
    private lateinit var deviceInfo: DeviceInfoUtil

    private val jobViewModel: JobsViewModel by viewModels()
    private val dashViewModel: DashViewModel by viewModels()
    private val stageViewModel: StageViewModel by viewModels()
    private val scanViewModel: ScansViewModel by viewModels()
    private val employeeViewModel: EmployeeViewModel by viewModels()
    private val deviceViewModel: DevicesViewModel by viewModels()
    private val jobSelectVM: JobSelectViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainJobSelectBinding.inflate(layoutInflater)
        setContentView(binding.root)

        deviceInfo = DeviceInfoUtil(this)

        val serial = deviceInfo.getAndroidID(applicationContext)

        println("serial number : $serial")
        deviceViewModel.getDeviceBySerial(serial) { device ->
            if (device != null) {
                println("DEVICES OBJECT : $device")
                scanViewModel.deviceID = device.id
                jobSelectVM.device_id = device.id
                jobViewModel.getJobs(jobSelectVM.device_id) {
                    setUIbindings()
                }
            }
        }
    }

    private fun setUIbindings() {
        val userID = intent.getStringExtra("cardNo")

        if (userID != null) {
            scanViewModel.cardNo = userID.toInt()
            jobSelectVM.cardNo = userID.toInt()
            employeeViewModel.getEmployeeByCardNo(userID) { employee ->
                if (employee != null) {
                    scanViewModel.employeeNo = employee.employeeID
                    jobSelectVM.employeeNo = employee.employeeID
                }
            }
        }


        val stationName = intent.getStringExtra("StationName")
        binding.txtUser.text = "User Logged: ${userID}"
        binding.txtJobStation.text = stationName
        if (stationName != null) {
            scanViewModel.stationName = stationName
        }

        jobSelectVM.status = intent.getStringExtra("scanStatus").toString()

        binding.txtAction.text =  String.format("%s %s", "Action: ", intent.getStringExtra("scanStatus").toString())

        // Use the new method with class parameter
        val scanDetails = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra("scanDetails", ScanDetails::class.java)
        } else {
            intent.getParcelableExtra("scanDetails")
        }

        if (scanDetails != null) {
            jobSelectVM.userJobNo = scanDetails.JobNo
            jobSelectVM.userDashNo = scanDetails.DashNo
            jobSelectVM.userStageNo = scanDetails.StageNo
        }

        setupJobsDropdown()

//        binding.btnIn.setOnClickListener {
//            CoroutineScope(Dispatchers.Main).launch {
//                //make sure it has an IN status with the selected Job/Dash/Stage
//                if (status == ScanStatus.IN.toString()) {
//                    //need to check if it already exist
//                    if (scanViewModel.scanExist(status)) {
//                        Utils.showToast(getString(R.string.existing_record))
//                    } else {
//                        saveScan()
//                    }
//                } else {
//                    //make sure it has an IN status with the selected Job/Dash/Stage
//                    if (scanViewModel.scanExist(ScanStatus.IN.toString())) {
//                        saveScan()
//                    } else {
//                        Utils.showToast(getString(R.string.no_scan_record_found))
//                    }
//                }
//            }
//        }

        binding.btnIn.setOnClickListener {
            CoroutineScope(Dispatchers.Main).launch {
                val isInStatus = jobSelectVM.status == ScanStatus.IN.toString()
                val scanExists = scanViewModel.scanExist(ScanStatus.IN.toString())

                when {
                    isInStatus && scanViewModel.scanExist(jobSelectVM.status) ->
                        Utils.showToast(getString(R.string.existing_record))

                    isInStatus || scanExists ->
                        saveScan()

                    else ->
                        Utils.showToast(getString(R.string.no_scan_record_found))
                }
            }
        }


        binding.btnOut.setOnClickListener {

        }

        binding.btnDone.setOnClickListener {

        }

        binding.btnBack.setOnClickListener {
            finish()
        }
    }

    private fun saveScan() {
        //check if the current logged user previous login job/dash/stage is the same
        scanViewModel.saveScan(scanViewModel.cardNo,
            scanViewModel.employeeNo,
            scanViewModel.jobNo,
            scanViewModel.dashNo,
            scanViewModel.stageNo,
            jobSelectVM.status,
            jobSelectVM.device_id,
            inCharge = 0) { scan ->
            if (scan != null) {
                if (jobSelectVM.status == ScanStatus.OUT.toString() || jobSelectVM.status == ScanStatus.COMPLETE.toString()) {
                    scanViewModel.deleteScanRecordOfUser(scan.CardNo,
                        scan.JobNo,
                        scan.DashNo,
                        scan.StageNo)
                }
                finish()
            } else {
                Utils.showToast(getString(R.string.something_went_wrong))
            }
        }
    }

    //Jobs Dropdown
    private fun setupJobsDropdown() {
        val adapter = SpinnerAdapter(this, jobViewModel.jobs) { it.JobName }
        binding.jobSpinner.adapter = adapter

        binding.jobSpinner.setSelection(-1, true)  // <- This prevents the first item from being auto-selected

        binding.jobSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedCategory = jobViewModel.jobs[position]
                scanViewModel.jobNo = selectedCategory.JobID
                scanViewModel.jobName = selectedCategory.JobName
                setUpDashDropdown(selectedCategory)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

    }

    private fun setUpDashDropdown(job: JobWithDetails) {
        dashViewModel.getDashByJob(job.JobID, jobSelectVM.device_id) { dashes ->
            val adapter = SpinnerAdapter(this, dashes) { it.DashName }
            binding.DashSpinner.adapter = adapter

            binding.txtDash.visibility = View.VISIBLE
            binding.DashSpinner.visibility = View.VISIBLE

            binding.DashSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                    val selectedCategory = dashes[position]
                    scanViewModel.dashNo = selectedCategory.DashID
                    scanViewModel.dashName = selectedCategory.DashName

                    setUpStageDropdown(selectedCategory)
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }
        }
    }

    private fun setUpStageDropdown(dash: DashAndStageDetails) {
        stageViewModel.getStageByDash(dash.DashID, jobSelectVM.device_id) { stages ->
            val adapter = SpinnerAdapter(this, stages) { it.StageName }
            binding.StageSpinner.adapter = adapter

            binding.txtStage.visibility = View.VISIBLE
            binding.StageSpinner.visibility = View.VISIBLE

            binding.StageSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                    val selectedCategory = stages[position]
                    scanViewModel.stageNo = selectedCategory.StageID
                    scanViewModel.stageName = selectedCategory.StageName
                    binding.btnIn.visibility = View.VISIBLE
                }
                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }
        }
    }

    private fun showJobDetails() {
        startActivity(Intent(this, JobDetailActivity::class.java).apply {
            putExtra("cardNo", scanViewModel.cardNo.toString())
            putExtra("StationName", scanViewModel.stationName)
            putExtra("deviceID", scanViewModel.deviceID)
            putExtra("jobNo", scanViewModel.jobNo.toString())
            putExtra("jobName", scanViewModel.jobName)
            putExtra("dashNo", scanViewModel.dashNo.toString())
            putExtra("dashName", scanViewModel.dashName)
            putExtra("stageNo", scanViewModel.stageNo.toString())
            putExtra("stageName", scanViewModel.stageName)
            putExtra("employeeNo", scanViewModel.employeeNo)
        })
    }
}
