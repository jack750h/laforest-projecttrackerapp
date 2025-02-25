package com.laforest.projecttracker.fragments

import android.app.AlertDialog
import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import com.laforest.projecttracker.R
import com.laforest.projecttracker.common.Constants
import com.laforest.projecttracker.listeners.AppListeners

class DevicePinCode : DialogFragment() {

    private var listener: AppListeners? = null

    override fun onAttach(context: Context) {
        super.onAttach(context)

        // Ensure that the host activity implements the interface
        if (context is AppListeners) {
            listener = context
        } else {
            throw RuntimeException("$context must implement AppListener")
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialogBuilder = AlertDialog.Builder(requireContext())

        // Inflate layout
        val dialogView = layoutInflater.inflate(R.layout.device_pin, null)
        dialogBuilder.setView(dialogView)

        val pinInput = dialogView.findViewById<EditText>(R.id.pinInput)
        val buttons = listOf(
            dialogView.findViewById<Button>(R.id.btn0),
            dialogView.findViewById(R.id.btn1),
            dialogView.findViewById(R.id.btn2),
            dialogView.findViewById(R.id.btn3),
            dialogView.findViewById(R.id.btn4),
            dialogView.findViewById(R.id.btn5),
            dialogView.findViewById(R.id.btn6),
            dialogView.findViewById(R.id.btn7),
            dialogView.findViewById(R.id.btn8),
            dialogView.findViewById(R.id.btn9)
        )

        val deleteButton = dialogView.findViewById<Button>(R.id.btnDelete)
        val submitButton = dialogView.findViewById<Button>(R.id.submitButton)
        val cancelButton = dialogView.findViewById<Button>(R.id.cancelButton)

        val pinBuilder = StringBuilder()

        buttons.forEach { button ->
            button.setOnClickListener {
                if (pinBuilder.length < 4) {
                    pinBuilder.append(button.text)
                    pinInput.setText("*".repeat(pinBuilder.length))
                }
            }
        }

        deleteButton.setOnClickListener {
            if (pinBuilder.isNotEmpty()) {
                pinBuilder.deleteCharAt(pinBuilder.length - 1)
                pinInput.setText("*".repeat(pinBuilder.length))
            }
        }

        submitButton.setOnClickListener {
            val enteredPin =  pinBuilder.toString().trim()
            if (enteredPin == Constants.DEFAULT_APP_PIN) {
                listener?.onPinSuccess()
                dismiss()
            } else {
                Toast.makeText(requireContext(), "Incorrect PIN", Toast.LENGTH_SHORT).show()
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