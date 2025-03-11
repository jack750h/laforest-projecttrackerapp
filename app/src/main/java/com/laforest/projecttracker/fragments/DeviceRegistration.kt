package com.laforest.projecttracker.fragments

import android.app.AlertDialog
import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.textfield.TextInputEditText
import com.laforest.projecttracker.ProjectTracker
import com.laforest.projecttracker.R
import com.laforest.projecttracker.api_classes.APIClient
import com.laforest.projecttracker.listeners.AppListeners
import kotlinx.coroutines.launch

class DeviceRegistration: DialogFragment(){
    private var listener: AppListeners? = null
    private lateinit var progressBar: ProgressBar
    private var apiClient = APIClient(ProjectTracker.database)

    override fun onAttach(context: Context) {
        super.onAttach(context)

        // Ensure that the host activity implements the interface
        if (context is AppListeners) {
            listener = context
        } else {
            throw RuntimeException("$context must implement PinVerificationListener")
        }
    }

    companion object {
        fun newInstance(title: String, isEdit: Boolean, deviceId: Int, name: String, serial: String, ip: String): DeviceRegistration {
            val fragment = DeviceRegistration()
            val args = Bundle()
            args.putString("title", title)
            args.putBoolean("isEdit", isEdit)
            args.putInt("deviceId", deviceId)
            args.putString("name", name)
            args.putString("serial", serial)
            args.putString("ip", ip)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {

        val title = arguments?.getString("title")
        val isEdit = arguments?.getBoolean("isEdit")
        val deviceId = arguments?.getInt("deviceId")
        val nameargs = arguments?.getString("name")
        val serialarg = arguments?.getString("serial")
        val iparg = arguments?.getString("ip")

        val dialogBuilder = AlertDialog.Builder(requireContext())

        // Inflate layout
        val dialogView = layoutInflater.inflate(R.layout.device_registration, null)
        dialogBuilder.setView(dialogView)

        progressBar = dialogView.findViewById(R.id.progressBar)

        progressBar.visibility = View.GONE

        val titleView =  dialogView.findViewById<TextView>(R.id.txtViewTitle)
        val name = dialogView.findViewById<TextInputEditText>(R.id.txtName)
        val serial = dialogView.findViewById<TextInputEditText>(R.id.txtSerial)
        val ipaddress = dialogView.findViewById<TextInputEditText>(R.id.txtIPaddress)

        serial.setText(serialarg)
        ipaddress.setText(iparg)
        serial.isEnabled = false
        ipaddress.isEnabled = false


        if (isEdit == true) {
            titleView.setText("Edit Device")
            name.setText(nameargs)
            name.visibility = View.GONE

        } else {
            titleView.setText("Add New Device")
            name.isEnabled = true
            name.visibility = View.VISIBLE
        }

        val submitButton = dialogView.findViewById<Button>(R.id.submitButton)
        val cancelButton = dialogView.findViewById<Button>(R.id.cancelButton)


        submitButton.setOnClickListener {
            progressBar.visibility = View.VISIBLE
            lifecycleScope.launch {
                if (isEdit == true) {
                    val device = deviceId?.let { it1 ->
                        apiClient.requestUpdateDevice(
                            it1,
                            serial.text.toString(), ipaddress.text.toString()
                        )
                    }
                    if (device != null) {
                        listener?.onRegistrationSuccess(device)
                    }
                } else {
                    val device = apiClient.requestCreateNewDevice(name.text.toString(),
                        serial.text.toString(), ipaddress.text.toString()
                    )
                    if (device != null) {
                        listener?.onRegistrationSuccess(device)
                    }
                }

                progressBar.visibility = View.GONE
                dismiss()
            }
        }

        // Handle button clicks inside the dialog
        cancelButton.setOnClickListener {
            dismiss()
        }

        return dialogBuilder.create()
    }

    override fun onDetach() {
        super.onDetach()
        listener = null
    }
}