package com.laforest.projecttracker.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import androidx.recyclerview.widget.RecyclerView
import com.laforest.projecttracker.R
import com.laforest.projecttracker.entity.Devices


class DeviceListAdapter(private val dataList: List<Devices>) : RecyclerView.Adapter<DeviceListAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val name: EditText = itemView.findViewById(R.id.DeviceName)
        val serialNo: EditText = itemView.findViewById(R.id.SerialNo)
        val ipAddress: EditText = itemView.findViewById(R.id.IPAddress)
        val buttonEdit: Button = itemView.findViewById(R.id.buttonEdit)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_table_row, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
//        val item = dataList[position]
//        holder.editTextColumn1.setText(item.column1)
//        holder.editTextColumn2.setText(item.column2)
//
//        holder.buttonEdit.setOnClickListener {
//            item.column1 = holder.editTextColumn1.text.toString()
//            item.column2 = holder.editTextColumn2.text.toString()
//            notifyItemChanged(position)
//        }
    }

    override fun getItemCount(): Int {
        return dataList.size
    }
}