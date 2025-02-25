package com.laforest.projecttracker

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import com.laforest.projecttracker.api_classes.APIClient
import com.laforest.projecttracker.dao.DashDao
import com.laforest.projecttracker.dao.JobDao
import com.laforest.projecttracker.dao.ScanDao
import com.laforest.projecttracker.dao.StageDao
import com.laforest.projecttracker.database.AppDatabase

import com.laforest.projecttracker.databinding.ActivityMainJobSelectBinding
import com.laforest.projecttracker.entity.Dash
import com.laforest.projecttracker.entity.Job
import kotlinx.coroutines.launch
import androidx.activity.viewModels
import com.laforest.projecttracker.adapters.SpinnerAdapter
import com.laforest.projecttracker.viewmodel.JobsViewModel

class MainActivityJobSelect : AppCompatActivity() {
    private lateinit var binding: ActivityMainJobSelectBinding
    private var apiClient = APIClient(ProjectTracker.database)

    private val jobViewModel: JobsViewModel by viewModels()
    private lateinit var jobs: List<Job>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainJobSelectBinding.inflate(layoutInflater)
        //setContentView(R.layout.activity_main_job_select)
        setContentView(binding.root)

        jobViewModel.getJobs { mJobs ->
            jobs = mJobs
            setUIbindings()
        }

        lifecycleScope.launch {
            apiClient.initDatabase(applicationContext)
//            val jobs = jobDao.selectJobs()
//            if (jobs.isNotEmpty()) {
//                val jobList = buildString {
//                    appendLine("All jO:")
//                    jobs.forEach { jobs ->
//                        appendLine("ID: ${jobs.JobID}")
//                        appendLine("Text: ${jobs.JobName}")
//                        appendLine() // Empty line between messages
//                    }
//                }
//                val colors = arrayOf(jobList)
//                //val colors = arrayOf("Blue", "Red", "Green", "Orange", "Black", "Yellow")
//
//                val arrayAdp = ArrayAdapter(
//                    this@MainActivityJobSelect,
//                    android.R.layout.simple_spinner_dropdown_item,
//                    colors
//                )
//
//                spinId.adapter = arrayAdp
//
//                spinId.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
//
//                    override fun onItemSelected(
//                        parent: AdapterView<*>?,
//                        view: View?,
//                        position: Int,
//                        id: Long
//                    ) {
//                        Toast.makeText(
//                            this@MainActivityJobSelect,
//                            "Item is ${colors[position]}",
//                            Toast.LENGTH_LONG
//                        ).show()
//                    }
//
//                    override fun onNothingSelected(parent: AdapterView<*>?) {
//                        Toast.makeText(
//                            this@MainActivityJobSelect,
//                            "Nothing is selected",
//                            Toast.LENGTH_LONG
//                        ).show()
//                    }
//                }
//            }
        }

    }

    private fun setUIbindings() {
        setupJobsDropdown()
    }

    //Jobs Dropdown
    private fun setupJobsDropdown() {
        val adapter = SpinnerAdapter(this, jobs) { it.JobName }
        binding.jobSpinner.adapter = adapter

        binding.jobSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedCategory = jobs[position]
                //setupSecondDropdown(selectedCategory)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

}
