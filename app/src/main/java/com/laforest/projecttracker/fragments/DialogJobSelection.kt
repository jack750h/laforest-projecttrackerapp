package com.laforest.projecttracker.fragments

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import androidx.activity.viewModels
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.laforest.projecttracker.R
import com.laforest.projecttracker.adapters.SpinnerAdapter
import com.laforest.projecttracker.common.DeviceInfoUtil
import com.laforest.projecttracker.common.Utils
import com.laforest.projecttracker.databinding.FragmentDialogJobSelectionBinding
import com.laforest.projecttracker.entity.Job
import com.laforest.projecttracker.entity.Dash
import com.laforest.projecttracker.entity.JobWithDetails
import com.laforest.projecttracker.entity.ScanStatus
import com.laforest.projecttracker.viewmodel.DashViewModel
import com.laforest.projecttracker.viewmodel.DevicesViewModel
import com.laforest.projecttracker.viewmodel.EmployeeViewModel
import com.laforest.projecttracker.viewmodel.ScansViewModel
import com.laforest.projecttracker.viewmodel.JobsViewModel
import com.laforest.projecttracker.viewmodel.StageViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class JobSelectDialogFragment : DialogFragment() {
    private lateinit var binding: FragmentDialogJobSelectionBinding
    private val jobViewModel: JobsViewModel by activityViewModels()
    private val dashViewModel: DashViewModel by activityViewModels()
    private val scanViewModel: ScansViewModel by activityViewModels()
    private val employeeViewModel: EmployeeViewModel by activityViewModels()
    private val deviceViewModel: DevicesViewModel by activityViewModels()

    private lateinit var deviceInfo: DeviceInfoUtil
    private var cardNo: String? = null
    private var userId: Int? = null

    companion object {
        private const val ARG_CARD_NO = "card_no"
        private const val ARG_USER_ID = "user_id"

        fun newInstance(cardNo: String, userId: Int): JobSelectDialogFragment {
            val fragment = JobSelectDialogFragment()
            val args = Bundle().apply {
                putString(ARG_CARD_NO, cardNo)
                putInt(ARG_USER_ID, userId)
            }
            fragment.arguments = args
            return fragment
        }
    }

    override fun onStart() {
        super.onStart()
        dialog?.let {
            val width = (resources.displayMetrics.widthPixels * 0.8).toInt()  // 80% width
            val height = (resources.displayMetrics.heightPixels * 0.8).toInt()

            it.window?.setLayout(width, height)

        }
        setupUI()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentDialogJobSelectionBinding.inflate(inflater, container, false)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        deviceInfo = DeviceInfoUtil(requireContext())
        // Load jobs asynchronously
        lifecycleScope.launch {
            // Handle job fetching, user identification, and device information
//            jobViewModel.getJobs {
//                setupUI()
//            }
        }
    }

    private fun setupUI() {
        // Assuming 'userID' and 'stationName' are passed as arguments or bundled
        val cardNo = arguments?.getString("card_no")
        val userId = arguments?.getInt("user_id")

        binding.txtUser.text = "User Logged: $cardNo"

        if (cardNo != null) {
            scanViewModel.cardNo = cardNo.toInt()

            employeeViewModel.getEmployeeByCardNo(cardNo) { employee ->
                if (employee != null) {
                    scanViewModel.employeeNo = employee.employeeID
                }
            }
        }

        val serial = deviceInfo.getAndroidID(requireContext())
        var device_id = 0
        println("serial number : $serial")
        deviceViewModel.getDeviceBySerial(serial) { device ->
            if (device != null) {
                println("DEVICES OBJECT : $device")
                scanViewModel.deviceID = device.id
                device_id = device.id
            }
        }

        binding.btnIn.setOnClickListener {
            CoroutineScope(Dispatchers.Main).launch {
                if (scanViewModel.scanExist(ScanStatus.IN.toString())) {
                    Utils.showToast(getString(R.string.something_went_wrong))
                } else {
                    scanViewModel.saveScan(scanViewModel.cardNo,
                        scanViewModel.employeeNo,
                        scanViewModel.jobNo,
                        scanViewModel.dashNo,
                        0,
                        ScanStatus.IN.toString(),
                        device_id,
                        inCharge = 0) { scan ->
                        if (scan != null) {
                            showJobDetails()
                        } else {
                            Utils.showToast(getString(R.string.something_went_wrong))
                        }
                    }
                }
            }
        }

        setupJobsDropdown()
    }
    // Jobs Dropdown
    private fun setupJobsDropdown() {
        val adapter = SpinnerAdapter(requireContext(), jobViewModel.jobs) { it.JobName }
        binding.jobSpinner.adapter = adapter

        binding.jobSpinner.setSelection(-1, true)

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
        dashViewModel.getDashByJob(
            job.JobID,
            device = scanViewModel.deviceID
        ) { dashes ->
            val adapter = SpinnerAdapter(requireContext(), dashes) { it.DashName }
            binding.DashSpinner.adapter = adapter

            binding.txtDash.visibility = View.VISIBLE
            binding.DashSpinner.visibility = View.VISIBLE

            binding.DashSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                    val selectedCategory = dashes[position]
                    scanViewModel.dashNo = selectedCategory.DashID
                    scanViewModel.dashName = selectedCategory.DashName
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }
        }
    }

    private fun showJobDetails() {
        // Handle job detail transition, same as activity but with fragment context
    }
}
