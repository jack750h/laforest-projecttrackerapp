package com.laforest.projecttracker.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.laforest.projecttracker.database.AppDatabase
import com.laforest.projecttracker.entity.Employee
import kotlinx.coroutines.launch

class EmployeeViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val employeeDao = db.employeeDao()
    var employees: List<Employee> = emptyList()
    var employee: Employee? = null

    fun getAllEmployee(callback: (List<Employee>) -> Unit) {
        viewModelScope.launch {
            val employeeList = employeeDao.getAllEmployee()
            employees = employeeList
            callback(employees)
        }
    }

    fun getEmployeeByCardNo(cardNo: String, callback: (Employee?) -> Unit) {
        viewModelScope.launch {
            val mEmployee = employeeDao.getEmployeeByCard(cardNo.toInt())
            employee = mEmployee
            callback(mEmployee)
        }
    }

}