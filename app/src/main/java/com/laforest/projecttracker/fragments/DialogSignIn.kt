package com.laforest.projecttracker.fragments

import BlockNavigationService
import android.app.AlertDialog
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.laforest.projecttracker.R
import com.laforest.projecttracker.common.BarcodeScannerHelper
import com.laforest.projecttracker.common.Utils
import com.laforest.projecttracker.entity.ScanStatus
import com.laforest.projecttracker.entity.ScanStatusNew
import com.laforest.projecttracker.listeners.AppListeners
import com.laforest.projecttracker.viewmodel.EmployeeViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume

class DialogSignIn : DialogFragment() {

    private var listener: AppListeners? = null
    private val employeeViewModel: EmployeeViewModel by viewModels()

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
        val dialogView = layoutInflater.inflate(R.layout.fragment_dialog_sign_in, null)
        dialogBuilder.setView(dialogView)

        val scanInput = dialogView.findViewById<EditText>(R.id.txtUserCard)
        val submitButton = dialogView.findViewById<Button>(R.id.btnIn)
        val cancelButton = dialogView.findViewById<Button>(R.id.btnSignOut)

        val txtSwitchTitle = dialogView.findViewById<TextView>(R.id.txtSwitchUserTitle)
        val switchScanInput = dialogView.findViewById<EditText>(R.id.txtSwitchUser)

        txtSwitchTitle.visibility = View.GONE
        switchScanInput.visibility = View.GONE


        BarcodeScannerHelper.setScanCallback { scannedData ->
            activity?.runOnUiThread  {
                scanInput.setText(scannedData)
            }
        }

        // Start scanning
        BarcodeScannerHelper.startScanning()

        var selectedStatus = ScanStatus.IN

        //action spinner
        val spinner: Spinner = dialogView.findViewById(R.id.statusSpinner)
        val scanStatusList = ScanStatus.entries.map { it.name }.toList()

        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, scanStatusList)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter
        // Handle selection
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                selectedStatus = ScanStatus.entries[position]

//                when (selectedStatus) {
//                    ScanStatus.IN, ScanStatus.OUT, ScanStatus.DONE  -> {
//                        txtSwitchTitle.visibility = View.GONE
//                        switchScanInput.visibility = View.GONE
//                    }
//                    ScanStatus.SWITCH -> {
//                        txtSwitchTitle.visibility = View.VISIBLE
//                        switchScanInput.visibility = View.VISIBLE
//                    }
//
//                    ScanStatus.COMPLETE -> TODO()
//                }

                // Handle selection change
                println("Selected ScanStatus: $selectedStatus")
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                // Optional: Handle case when nothing is selected
            }
        }

        submitButton.setOnClickListener {
            val cardNo = scanInput.text?.toString()?.trim().orEmpty()
            listener?.onScanUser(selectedStatus, cardNo)
            dismiss()
            /*val cardNo = scanInput.text?.toString()?.trim().orEmpty()
            val cardNo2 =  switchScanInput.text?.toString()?.trim().orEmpty()

            when (selectedStatus) {
                ScanStatus.IN, ScanStatus.OUT, ScanStatus.DONE  -> {
                    if (cardNo.isNotEmpty()) {
                        employeeViewModel.getEmployeeByCardNo(cardNo) { employee ->
                            if (employee != null) {
                                CoroutineScope(Dispatchers.Main).launch {
                                    listener?.signInCallBack("", selectedStatus.toString(),
                                        employee.cardNumber.toInt(),
                                        employee.employeeID,
                                        null,
                                        null)
                                    dismiss()
                                }
                            } else {
                                Utils.showToast(getString(R.string.employee_not_found))
                            }
                        }
                    } else {
                        Utils.showToast(getString(R.string.enter_number_error))
                    }
                }
                ScanStatus.SWITCH -> {
                    if (cardNo.isNotEmpty() && cardNo2.isNotEmpty()) {
                        CoroutineScope(Dispatchers.Main).launch {
                            val (user1, emplId1) = getEmployeeIdByCardNo(cardNo)
                            val (user2, emplId2)= getEmployeeIdByCardNo(cardNo2)

                            if (user1 == null || emplId1 == null || user2 == null || emplId2 == null) {
                                Utils.showToast(getString(R.string.user_not_found, cardNo.takeIf { user1 == null } ?: cardNo2))
                            } else {
                                listener?.signInCallBack("", selectedStatus.toString(), user1,emplId1, user2, emplId2)
                                dismiss()
                            }
                        }
                    } else {
                        Utils.showToast(getString(R.string.enter_number_both_error))
                    }
                }

                ScanStatus.COMPLETE -> TODO()
            }*/
        }

        // Handle button clicks inside the dialog
        cancelButton.setOnClickListener {
            dismiss()
        }

        return dialogBuilder.create()
    }

    private fun startBlockService() {
        val intent = Intent(requireContext(), BlockNavigationService::class.java)
        requireContext().startService(intent)
    }

    private fun stopBlockService() {
        val intent = Intent(requireContext(), BlockNavigationService::class.java)
        requireContext().stopService(intent)
    }

    private suspend fun getEmployeeIdByCardNo(cardNo: String): Pair<Int?, Int?> =
        withContext(Dispatchers.IO) {
            suspendCancellableCoroutine { continuation ->
                employeeViewModel.getEmployeeByCardNo(cardNo) { employee ->
                    if (employee != null) {
                        continuation.resume(Pair(employee.cardNumber.toInt(),
                            employee.employeeID
                        ))
                    } else {
                        continuation.resume(Pair(null, null))
                    }
                }
            }
        }


    override fun onDetach() {
        BarcodeScannerHelper.stopScanning()
        super.onDetach()
        listener = null
    }

    override fun onDestroy() {
        BarcodeScannerHelper.stopScanning()
        super.onDestroy()
    }

}