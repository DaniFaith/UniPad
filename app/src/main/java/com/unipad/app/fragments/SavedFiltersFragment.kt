package com.unipad.app.fragments

import android.app.AlertDialog
import android.app.Dialog
import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.unipad.app.R
import com.unipad.app.database.AppDatabase
import com.unipad.app.entities.SavedFilter
import kotlinx.coroutines.launch

class SavedFiltersFragment : DialogFragment() {

    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var recyclerView: RecyclerView
    private lateinit var tvEmpty: TextView
    private var userId: Int = 0
    private lateinit var adapter: SavedFiltersAdapter
    private var onFilterSelected: ((SavedFilter) -> Unit)? = null

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val builder = AlertDialog.Builder(requireContext())
        val inflater = LayoutInflater.from(context)
        val view = inflater.inflate(R.layout.fragment_saved_filters, null)

        sharedPreferences = requireContext().getSharedPreferences("UniPadPrefs", Context.MODE_PRIVATE)
        userId = sharedPreferences.getInt("userId", 0)

        recyclerView = view.findViewById(R.id.recyclerViewFilters)
        tvEmpty = view.findViewById(R.id.tvEmpty)

        setupRecyclerView()
        loadSavedFilters()

        builder.setView(view)
            .setTitle("Saved Filters")
            .setPositiveButton("Close") { _, _ -> dismiss() }

        return builder.create()
    }

    private fun setupRecyclerView() {
        adapter = SavedFiltersAdapter { filter ->
            onFilterSelected?.invoke(filter)
            dismiss()
        }
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter
    }

    private fun loadSavedFilters() {
        lifecycleScope.launch {
            try {
                val filterDao = AppDatabase.getDatabase(requireContext()).savedFilterDao()
                val filters = filterDao.getFiltersByUser(userId)

                if (filters.isEmpty()) {
                    tvEmpty.visibility = View.VISIBLE
                    recyclerView.visibility = View.GONE
                } else {
                    tvEmpty.visibility = View.GONE
                    recyclerView.visibility = View.VISIBLE
                    adapter.updateFilters(filters)
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error loading filters: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun setOnFilterSelectedListener(listener: (SavedFilter) -> Unit) {
        onFilterSelected = listener
    }

    inner class SavedFiltersAdapter(
        private val onItemClick: (SavedFilter) -> Unit
    ) : RecyclerView.Adapter<SavedFiltersAdapter.ViewHolder>() {

        private var filters = listOf<SavedFilter>()

        fun updateFilters(newFilters: List<SavedFilter>) {
            filters = newFilters
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_saved_filter, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            holder.bind(filters[position])
        }

        override fun getItemCount(): Int = filters.size

        inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val tvFilterName: TextView = itemView.findViewById(R.id.tvFilterName)
            private val tvFilterDetails: TextView = itemView.findViewById(R.id.tvFilterDetails)
            private val btnApply: TextView = itemView.findViewById(R.id.btnApply)
            private val btnDelete: TextView = itemView.findViewById(R.id.btnDelete)

            fun bind(filter: SavedFilter) {
                tvFilterName.text = filter.filterName

                val details = mutableListOf<String>()
                filter.minPrice?.let { details.add("Min: BWP $it") }
                filter.maxPrice?.let { details.add("Max: BWP $it") }
                filter.location?.let { details.add("📍 $it") }
                filter.propertyType?.let { details.add("🏠 $it") }
                filter.availableFromDate?.let { details.add("📅 From: $it") }

                tvFilterDetails.text = if (details.isEmpty()) "No filters set" else details.joinToString(" • ")

                btnApply.setOnClickListener {
                    onItemClick(filter)
                }

                btnDelete.setOnClickListener {
                    showDeleteConfirmation(filter)
                }
            }

            private fun showDeleteConfirmation(filter: SavedFilter) {
                AlertDialog.Builder(itemView.context)
                    .setTitle("Delete Filter")
                    .setMessage("Are you sure you want to delete '${filter.filterName}'?")
                    .setPositiveButton("Delete") { _, _ ->
                        lifecycleScope.launch {
                            try {
                                val filterDao = AppDatabase.getDatabase(itemView.context).savedFilterDao()
                                filterDao.deleteFilter(filter)
                                updateFilters(filters.filter { it.id != filter.id })
                                Toast.makeText(itemView.context, "Filter deleted", Toast.LENGTH_SHORT).show()
                            } catch (e: Exception) {
                                Toast.makeText(itemView.context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
        }
    }
}