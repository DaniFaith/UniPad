package com.unipad.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.unipad.app.R
import com.unipad.app.databinding.ItemListingBinding
import com.unipad.app.entities.Listing

class ListingAdapter(
    private val onItemClick: (Listing) -> Unit
) : RecyclerView.Adapter<ListingAdapter.ListingViewHolder>() {

    private var listings = listOf<Listing>()

    fun submitList(newListings: List<Listing>?) {
        listings = newListings ?: emptyList()
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ListingViewHolder {
        val binding = ItemListingBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ListingViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ListingViewHolder, position: Int) {
        holder.bind(listings[position])
    }

    override fun getItemCount(): Int = listings.size

    inner class ListingViewHolder(private val binding: ItemListingBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(listing: Listing) {
            binding.tvTitle.text = listing.title
            binding.tvLocation.text = listing.location
            binding.tvPrice.text = "BWP ${listing.price}/month"
            binding.tvType.text = listing.type

            // Load first image from the list or placeholder
            val imageUrl = if (listing.imageUrls.isNotEmpty()) {
                listing.imageUrls.first()
            } else {
                null
            }

            Glide.with(binding.root.context)
                .load(imageUrl)
                .placeholder(R.drawable.house_placeholder)
                .error(R.drawable.house_placeholder)
                .into(binding.ivListing)

            if (listing.reserved) {
                binding.tvReserved.visibility = ViewGroup.VISIBLE
                binding.btnReserve.isEnabled = false
                binding.btnReserve.text = "Reserved"
            } else {
                binding.tvReserved.visibility = ViewGroup.GONE
                binding.btnReserve.isEnabled = true
                binding.btnReserve.text = "View Details"
            }

            binding.btnReserve.setOnClickListener {
                onItemClick(listing)
            }

            binding.root.setOnClickListener {
                onItemClick(listing)
            }
        }
    }
}