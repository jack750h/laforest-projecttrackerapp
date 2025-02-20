package com.laforest.projecttracker
import android.content.Intent
import android.widget.Toast
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import com.laforest.projecttracker.api_classes.RetrofitClient
import com.laforest.projecttracker.dao.DashDao
import com.laforest.projecttracker.dao.JobDao
import com.laforest.projecttracker.dao.ScanDao
import com.laforest.projecttracker.dao.StageDao
import com.laforest.projecttracker.database.AppDatabase
import com.laforest.projecttracker.databinding.ActivityMainBinding
import com.laforest.projecttracker.entity.Job
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.google.gson.JsonParseException
import android.accounts.NetworkErrorException
import com.laforest.projecttracker.common.DeviceInfoUtil
import retrofit2.Response

lateinit var dashDao: DashDao
lateinit var jobDao: JobDao
lateinit var stageDao: StageDao
lateinit var scansDao: ScanDao

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        val view = binding.root
        setContentView(view)
        setupClickListeners()
        lifecycleScope.launch {
            initDatabase()
        }

        val db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "app_database"
        ).fallbackToDestructiveMigration().build()

        jobDao = db.jobDao()
    }

    private suspend fun syncApp()
    {
        getAllJobsFromAPI()

    }

    private suspend fun getAllJobsFromAPI() {
        try {
            val jobs = fetchJobsFromAPI()
            if (jobs.isNotEmpty()) {
                //jobDao.insertJobs(jobs) // Use batch insert if supported, otherwise loop
                jobs.forEach { job ->
                    if (jobDao.jobExists(job.JobID)) {
                        jobDao.updateJob(
                            job.JobID,
                            job.JobName,
                            job.ClientName,
                            job.CompletionDate,
                            job.StatusID,
                            job.HoldDate,
                            job.HoldReason,
                            job.OrderSort,
                            job.Deleted
                        )
                    } else {
                        jobDao.insertJob(
                            job.JobID,
                            job.JobName,
                            job.ClientName,
                            job.CompletionDate,
                            job.CreationDate,
                            job.StatusID,
                            job.HoldDate,
                            job.HoldReason,
                            job.OrderSort,
                            job.Deleted
                        )
                    }
                }

                withContext(Dispatchers.Main) {
                    showToast("Successfully synced ${jobs.size} jobs")
                }
            }
        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                handleJobSyncError(e)
            }
        }
    }

    private suspend fun fetchJobsFromAPI(): List<Job> {
        return withContext(Dispatchers.IO) {
            val response = RetrofitClient.apiService.getJobs()
            val rawJson = response.errorBody()?.string() ?: response.body().toString()
            println("fetch jobs response: $rawJson")

            if (!response.isSuccessful) {
                throw handleAPIError(response)
            }
            response.body() ?: throw Exception("Empty response from server")
        }
    }

    private fun handleAPIError(response: Response<List<Job>>): Exception {
        return when (response.code()) {
            404 -> Exception("Jobs not found")
            500 -> Exception("Server error")
            else -> Exception("API call failed: ${response.code()} - ${response.message()}")
        }
    }

    private fun handleJobSyncError(e: Exception) {
        val errorMessage = when (e) {
            is JsonParseException -> "Invalid data format from server"
            is NetworkErrorException -> "Network connection error"
            else -> "Failed to sync jobs: ${e.localizedMessage}"
        }
        showError(errorMessage)
    }

    private fun showError(message: String) {
        runOnUiThread {
            AlertDialog.Builder(this)
                .setTitle("Error")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show()
        }
    }

    private suspend fun initDatabase() {
        withContext(Dispatchers.IO) {
            val appDatabase = Room.databaseBuilder(
                applicationContext,
                AppDatabase::class.java,
                "app_database"
            ).fallbackToDestructiveMigration().build()

            dashDao = appDatabase.dashDao()
            jobDao = appDatabase.jobDao()
            stageDao = appDatabase.stageDao()
            scansDao = appDatabase.scansDao()
        }
        getDeviceInfo()
        syncApp()

    }

    private fun getDeviceInfo() {
        val deviceInfo = DeviceInfoUtil(this)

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

    //btnIn_Scan

    private fun setupClickListeners() {
        // Employee IN Btn
        binding.btnInScan.setOnClickListener {
            val cardNo = binding.txtCard.toString().trim()
            if (cardNo.isNotEmpty())
            {
                val intent = Intent(this, MainActivityJobSelect::class.java)
                // If you need to pass the card number to the next activity
                intent.putExtra("cardNo", cardNo)
                startActivity(intent)
            }
            else
            {
                showToast("Please Scan Your Card First")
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

}