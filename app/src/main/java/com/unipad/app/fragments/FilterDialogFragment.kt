package com.unipad.app.fragments

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.app.Dialog
import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.*
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import com.unipad.app.R
import com.unipad.app.database.AppDatabase
import com.unipad.app.entities.SavedFilter
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class FilterDialogFragment : DialogFragment() {

    private lateinit var sharedPreferences: SharedPreferences
    private var userId: Int = 0
    private var onFilterApplied: ((minPrice: Double?, maxPrice: Double?, location: String?, propertyType: String?, availableDate: String?) -> Unit)? = null
    private lateinit var etMinPrice: EditText
    private lateinit var etMaxPrice: EditText
    private lateinit var etLocation: EditText
    private lateinit var spinnerPropertyType: Spinner
    private lateinit var etAvailableDate: EditText
    private lateinit var cbSaveFilter: CheckBox
    private lateinit var etFilterName: EditText
    private lateinit var layoutFilterName: LinearLayout

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val builder = AlertDialog.Builder(requireContext())
        val inflater = LayoutInflater.from(context)
        val view = inflater.inflate(R.layout.dialog_filter, null)

        sharedPreferences = requireContext().getSharedPreferences("UniPadPrefs", Context.MODE_PRIVATE)
        userId = sharedPreferences.getInt("userId", 0)

        initViews(view)
        setupSpinner()
        setupDatePicker()

        builder.setView(view)
            .setTitle("Filter Listings")
            .setPositiveButton("Apply") { _, _ -> applyFilters() }
            .setNegativeButton("Clear") { _, _ -> clearFilters() }
            .setNeutralButton("Save Filter") { _, _ -> saveFilter() }

        return builder.create()
    }

    private fun initViews(view: View) {
        etMinPrice = view.findViewById(R.id.etMinPrice)
        etMaxPrice = view.findViewById(R.id.etMaxPrice)
        etLocation = view.findViewById(R.id.etLocation)
        spinnerPropertyType = view.findViewById(R.id.spinnerPropertyType)
        etAvailableDate = view.findViewById(R.id.etAvailableDate)
        cbSaveFilter = view.findViewById(R.id.cbSaveFilter)
        etFilterName = view.findViewById(R.id.etFilterName)
        layoutFilterName = view.findViewById(R.id.layoutFilterName)

        cbSaveFilter.setOnCheckedChangeListener { _, isChecked ->
            layoutFilterName.visibility = if (isChecked) View.VISIBLE else View.GONE
        }
    }

    private fun setupSpinner() {
        val propertyTypes = arrayOf("All", "Single Room", "Studio", "1 Bedroom", "2 Bedroom", "3 Bedroom", "Apartment", "Townhouse")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, propertyTypes)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerPropertyType.adapter = adapter
    }

    private fun setupDatePicker() {
        etAvailableDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            val datePickerDialog = DatePickerDialog(
                requireContext(),
                { _: DatePicker, year: Int, month: Int, dayOfMonth: Int ->
                    val date = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth)
                    etAvailableDate.setText(date)
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            datePickerDialog.show()
        }
    }

    private fun applyFilters() {
        val minPrice = etMinPrice.text.toString().toDoubleOrNull()
        val maxPrice = etMaxPrice.text.toString().toDoubleOrNull()
        val location = etLocation.text.toString().takeIf { it.isNotEmpty() }
        val propertyType = spinnerPropertyType.selectedItem.toString().takeIf { it != "All" }
        val availableDate = etAvailableDate.text.toString().takeIf { it.isNotEmpty() }

        onFilterApplied?.invoke(minPrice, maxPrice, location, propertyType, availableDate)

        if (cbSaveFilter.isChecked) {
            saveFilter()
        }

        dismiss()
    }

    private fun clearFilters() {
        onFilterApplied?.invoke(null, null, null, null, null)
        dismiss()
    }

    private fun saveFilter() {
        val filterName = etFilterName.text.toString()
        if (filterName.isEmpty()) {
            Toast.makeText(requireContext(), "Please enter a filter name", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                val savedFilter = SavedFilter(
                    userId = userId,
                    filterName = filterName,
                    minPrice = etMinPrice.text.toString().toDoubleOrNull(),
                    maxPrice = etMaxPrice.text.toString().toDoubleOrNull(),
                    location = etLocation.text.toString().takeIf { it.isNotEmpty() },
                    propertyType = spinnerPropertyType.selectedItem.toString().takeIf { it != "All" },
                    availableFromDate = etAvailableDate.text.toString().takeIf { it.isNotEmpty() },
                    createdAt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date()),
                    notifyWhenAvailable = true
                )

                val filterDao = AppDatabase.getDatabase(requireContext()).savedFilterDao()
                filterDao.saveFilter(savedFilter)

                Toast.makeText(requireContext(), "Filter saved: $filterName", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error saving filter: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun setOnFilterAppliedListener(listener: (minPrice: Double?, maxPrice: Double?, location: String?, propertyType: String?, availableDate: String?) -> Unit) {
        onFilterApplied = listener
    }
}