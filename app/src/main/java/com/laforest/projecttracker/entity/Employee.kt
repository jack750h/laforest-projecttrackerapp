package com.laforest.projecttracker.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "Employee")
data class Employee(
    @SerializedName("EmployeeID")
    @ColumnInfo("EmployeeID")
    @PrimaryKey(autoGenerate = false)
    val employeeID: Int,

    @SerializedName("FirstName")
    @ColumnInfo("FirstName")
    val firstName: String,

    @SerializedName("LastName")
    @ColumnInfo("LastName")
    val lastName: String,

    @SerializedName("FullName")
    @ColumnInfo("FullName")
    val fullName: String,

    @SerializedName("CardNumber")
    @ColumnInfo("CardNumber")
    val cardNumber: String,

    @SerializedName("Enabled")
    @ColumnInfo("Enabled")
    val enabled: Boolean,
    )