package com.laforest.projecttracker

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import com.laforest.projecttracker.dao.DashDao
import com.laforest.projecttracker.dao.JobDao
import com.laforest.projecttracker.dao.ScanDao
import com.laforest.projecttracker.dao.StageDao
import com.laforest.projecttracker.database.AppDatabase

import com.laforest.projecttracker.databinding.ActivityMainJobSelectBinding
import com.laforest.projecttracker.entity.Job
import kotlinx.coroutines.launch

class MainActivityJobSelect : AppCompatActivity() {
    private lateinit var binding: ActivityMainJobSelectBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainJobSelectBinding.inflate(layoutInflater)
        //setContentView(R.layout.activity_main_job_select)
        setContentView(binding.root)



        enableEdgeToEdge()
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets}

        val db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "app_database"
        ).fallbackToDestructiveMigration().build()

        jobDao = db.jobDao()

        val spinId = binding.SpinId


        lifecycleScope.launch {
            val jobs = jobDao.selectJobs()
            if (jobs.isNotEmpty()) {
                val jobList = buildString {
                    appendLine("All jO:")
                    jobs.forEach { jobs ->
                        appendLine("ID: ${jobs.JobID}")
                        appendLine("Text: ${jobs.JobName}")
                        appendLine() // Empty line between messages
                    }
                }
                val colors = arrayOf(jobList)
                //val colors = arrayOf("Blue", "Red", "Green", "Orange", "Black", "Yellow")

                val arrayAdp = ArrayAdapter(
                    this@MainActivityJobSelect,
                    android.R.layout.simple_spinner_dropdown_item,
                    colors
                )

                spinId.adapter = arrayAdp

                spinId.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {

                    override fun onItemSelected(
                        parent: AdapterView<*>?,
                        view: View?,
                        position: Int,
                        id: Long
                    ) {
                        Toast.makeText(
                            this@MainActivityJobSelect,
                            "Item is ${colors[position]}",
                            Toast.LENGTH_LONG
                        ).show()
                    }

                    override fun onNothingSelected(parent: AdapterView<*>?) {
                        Toast.makeText(
                            this@MainActivityJobSelect,
                            "Nothing is selected",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }

}

    }
