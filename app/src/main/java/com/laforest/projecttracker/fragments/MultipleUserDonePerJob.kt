package com.laforest.projecttracker.fragments

import android.annotation.SuppressLint
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.TextView
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentActivity
import com.laforest.projecttracker.ProjectTracker
import com.laforest.projecttracker.R
import com.laforest.projecttracker.api_classes.APIClient
import com.laforest.projecttracker.listeners.AppListeners

class MultipleUserDonePerJob : DialogFragment() {
    private var listener: AppListeners? = null
    private lateinit var progressBar: ProgressBar
    private var apiClient = APIClient(ProjectTracker.database)
    private lateinit var tableLayout: TableLayout

    override fun onAttach(context: Context) {
        super.onAttach(context)

        // Ensure that the host activity implements the interface
        if (context is AppListeners) {
            listener = context
        } else {
            throw RuntimeException("$context must implement PinVerificationListener")
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_multiple_user_done_per_job, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tableLayout = view.findViewById<TableLayout>(R.id.tblMultipleUserOut)
        // Add Table Header
        addTableHeader()

    }

    // Function to create table headers
    private fun addTableHeader() {
        val headerRow = TableRow(this.context).apply {
            setBackgroundColor(Color.LTGRAY)
        }
        val headers = listOf("FullName", "Card#","Action")

        for (header in headers) {
            val textView = createTextView(header, isHeader = true)
            headerRow.addView(textView)
        }

        tableLayout.addView(headerRow)
    }

    // Function to add a row dynamically
    @SuppressLint("SetTextI18n")
    private fun addTableRow(id: String, name: String, serial: String, ipaddress: String) {
        val row = TableRow(this.context)

        val idView = createTextView(id, isHeader = false)
        val nameView = createTextView(name, isHeader = false)
        val serialView = createTextView(serial, isHeader = false)
        val ipView = createTextView(ipaddress, isHeader = false)

        // Button for each row

        val actionButton = Button(this.context).apply {
            text = "OUT"
            setOnClickListener {

            }
        }

        row.addView(idView)
        row.addView(nameView)
        row.addView(serialView)
        row.addView(ipView)
        row.addView(actionButton)

        tableLayout.addView(row)
    }

    // Function to create a styled TextView
    private fun createTextView(text: String, isHeader: Boolean): TextView {
        return TextView(this.context).apply {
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

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState)
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        return dialog
    }

    companion object {
        fun showDialog(activity: FragmentActivity) {
            val dialog = MultipleUserOutPerJob()
            dialog.show(activity.supportFragmentManager, "MultipleUserOutPerJob")
        }
    }
}