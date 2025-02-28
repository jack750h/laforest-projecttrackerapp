package com.laforest.projecttracker

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import androidx.appcompat.app.AppCompatActivity
import com.laforest.projecttracker.databinding.ActivityMainJobSelectBinding
import com.laforest.projecttracker.entity.Job
import androidx.activity.viewModels
import com.laforest.projecttracker.adapters.SpinnerAdapter
import com.laforest.projecttracker.common.DeviceInfoUtil
import com.laforest.projecttracker.entity.Dash
import com.laforest.projecttracker.viewmodel.DashViewModel
import com.laforest.projecttracker.viewmodel.DevicesViewModel
import com.laforest.projecttracker.viewmodel.EmployeeViewModel
import com.laforest.projecttracker.viewmodel.JobsViewModel
import com.laforest.projecttracker.viewmodel.ScansViewModel
import com.laforest.projecttracker.viewmodel.StageViewModel

class MainActivityJobSelect : AppCompatActivity() {
    private lateinit var binding: ActivityMainJobSelectBinding
    private lateinit var deviceInfo: DeviceInfoUtil

    private val jobViewModel: JobsViewModel by viewModels()
    private val dashViewModel: DashViewModel by viewModels()
    private val stageViewModel: StageViewModel by viewModels()
    private val scanViewModel: ScansViewModel by viewModels()
    private val employeeViewModel: EmployeeViewModel by viewModels()
    private val deviceViewModel: DevicesViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainJobSelectBinding.inflate(layoutInflater)
        setContentView(binding.root)

        deviceInfo = DeviceInfoUtil(this)

        jobViewModel.getJobs {
            setUIbindings()
        }

    }

    private fun setUIbindings() {
        val userID = intent.getStringExtra("cardNo")

        if (userID != null) {
            scanViewModel.cardNo = userID.toInt()
            employeeViewModel.getEmployeeByCardNo(userID) { employee ->
                if (employee != null) {
                    scanViewModel.employeeNo = employee.employeeID
                }
            }
        }

        val serial = deviceInfo.getAndroidID(applicationContext)
        deviceViewModel.getDeviceBySerial(serial) { device ->
            if (device != null) {
                scanViewModel.deviceID = device.id
            }
        }

        val stationName = intent.getStringExtra("StationName")
        binding.txtUser.text = "User Logged: ${userID}"
        binding.txtJobStation.text = stationName
        if (stationName != null) {
            scanViewModel.stationName = stationName
        }
        setupJobsDropdown()

        binding.btnIn.setOnClickListener {
            //scanViewModel.saveScan("IN")
            showJobDetails()
        }

        binding.btnOut.setOnClickListener {
            //scanViewModel.saveScan("OUT")
        }

        binding.btnDone.setOnClickListener {
            //scanViewModel.saveScan("DONE")
        }

        binding.btnBack.setOnClickListener {
            finish()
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

    private fun setUpDashDropdown(job: Job) {
        dashViewModel.getDashByJob(job.JobID) { dashes ->
            val adapter = SpinnerAdapter(this, dashes) { it.dashName }
            binding.DashSpinner.adapter = adapter

            binding.txtDash.visibility = View.VISIBLE
            binding.DashSpinner.visibility = View.VISIBLE

            binding.DashSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                    val selectedCategory = dashes[position]
                    scanViewModel.dashNo = selectedCategory.dashId
                    scanViewModel.dashName = selectedCategory.dashName
                    setUpStageDropdown(selectedCategory)
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }
        }
    }

    private fun setUpStageDropdown(dash: Dash) {
        stageViewModel.getStageByDash(dash.dashId) { stages ->
            val adapter = SpinnerAdapter(this, stages) { it.stageName }
            binding.StageSpinner.adapter = adapter

            binding.txtStage.visibility = View.VISIBLE
            binding.StageSpinner.visibility = View.VISIBLE

            binding.StageSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                    val selectedCategory = stages[position]
                    scanViewModel.stageNo = selectedCategory.stageId
                    scanViewModel.stageName = selectedCategory.stageName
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
            putExtra("jobNo", scanViewModel.jobNo)
            putExtra("jobName", scanViewModel.jobName)
            putExtra("dashNo", scanViewModel.dashNo)
            putExtra("dashName", scanViewModel.dashName)
            putExtra("stageNo", scanViewModel.stageNo)
            putExtra("stageName", scanViewModel.stageName)
            putExtra("employeeNo", scanViewModel.employeeNo)
        })
    }

}
