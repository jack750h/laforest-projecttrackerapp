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
        withContext(Dispatchers.IO) {
            try {
                val response = RetrofitClient.apiService.getJobs()
                if (response.isSuccessful) {
                    val responseBody = response.body()
                    when {
                        // If we got a list successfully
                        responseBody != null -> {
                            responseBody.forEach { job ->
                                jobDao.insertJob(
                                    job.JobID,
                                    job.JobName,
                                    job.ClientName,
                                    job.CompletionDate
                                )
                            }
                            withContext(Dispatchers.Main) {
                                showToast("Successfully synced ${responseBody.size} jobs")
                            }
                        }
                        // If response body is null
                        else -> {
                            throw Exception("Empty response from server")
                        }
                    }
                } else {
                    // Handle non-200 responses
                    when (response.code()) {
                        404 -> throw Exception("Jobs not found")
                        500 -> throw Exception("Server error")
                        else -> throw Exception("API call failed: ${response.code()} - ${response.message()}")
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    val errorMessage = when (e) {
                        is JsonParseException -> "Invalid data format from server"
                        is NetworkErrorException -> "Network connection error"
                        else -> "Failed to sync jobs: ${e.localizedMessage}"
                    }
                    showError(errorMessage)
                }
            }
        }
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
        syncApp()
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