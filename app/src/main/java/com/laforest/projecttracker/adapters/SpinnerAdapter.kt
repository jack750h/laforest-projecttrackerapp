package com.laforest.projecttracker.adapters

import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView

class SpinnerAdapter<T>(
    context: Context,
    private val items: List<T>,
    private val displayText: (T) -> String // Lambda to extract text from object
) : ArrayAdapter<T>(context, android.R.layout.simple_spinner_item, items) {

    init {
        setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = super.getView(position, convertView, parent) as TextView
        view.text = displayText(items[position]) // Use lambda to set text
        return view
    }

    override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = super.getDropDownView(position, convertView, parent) as TextView
        view.text = displayText(items[position]) // Use lambda to set text
        return view
    }
}
