package com.laforest.projecttracker

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.laforest.projecttracker.common.DeviceInfoUtil
import com.laforest.projecttracker.databinding.ActivityJobDetailBinding
import com.laforest.projecttracker.viewmodel.DashViewModel
import com.laforest.projecttracker.viewmodel.DevicesViewModel
import com.laforest.projecttracker.viewmodel.EmployeeViewModel
import com.laforest.projecttracker.viewmodel.JobDetailViewModel
import com.laforest.projecttracker.viewmodel.JobsViewModel
import com.laforest.projecttracker.viewmodel.ScansViewModel
import com.laforest.projecttracker.viewmodel.StageViewModel

class JobDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityJobDetailBinding
    private lateinit var deviceInfo: DeviceInfoUtil

    private val jobViewModel: JobsViewModel by viewModels()
    private val dashViewModel: DashViewModel by viewModels()
    private val stageViewModel: StageViewModel by viewModels()
    private val scanViewModel: ScansViewModel by viewModels()
    private val employeeViewModel: EmployeeViewModel by viewModels()
    private val deviceViewModel: DevicesViewModel by viewModels()
    private val jobDetailVM: JobDetailViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityJobDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)


        deviceInfo = DeviceInfoUtil(this)
        setUIbindings()

    }

    private fun setUIbindings() {
        val userID = intent.getStringExtra("cardNo")
        val stationName = intent.getStringExtra("StationName")
        val jobName = intent.getStringExtra("jobName")
        val dashName = intent.getStringExtra("dashName")
        val stageName = intent.getStringExtra("stageName")

        if (userID != null) {
            employeeViewModel.getEmployeeByCardNo(userID) { employee ->
                if (employee != null) {
                    jobDetailVM.employeeNo = employee.employeeID
                }
            }
        }

        val serial = deviceInfo.getAndroidID(applicationContext)
        deviceViewModel.getDeviceBySerial(serial) { device ->
            if (device != null) {
                jobDetailVM.deviceID = device.id
            }
        }

        binding.txtUser.text = "User Logged: ${userID}"
        binding.txtJobStation.text = stationName
        if (stationName != null) {
            jobDetailVM.stationName = stationName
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

        binding.btnBack.setOnClickListener {
            finish()
        }
    }


}