package com.unipad.app.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.unipad.app.R
import com.unipad.app.entities.Listing

class LandlordListingsAdapter(
    private var listings: List<Listing>,
    private val onItemClick: (Listing) -> Unit
) : RecyclerView.Adapter<LandlordListingsAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_landlord_listing, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(listings[position])
    }

    override fun getItemCount(): Int = listings.size

    fun updateListings(newListings: List<Listing>) {
        listings = newListings
        notifyDataSetChanged()
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val cardView: CardView = itemView.findViewById(R.id.cardView)
        private val ivListing: ImageView = itemView.findViewById(R.id.ivListing)
        private val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        private val tvLocation: TextView = itemView.findViewById(R.id.tvLocation)
        private val tvPrice: TextView = itemView.findViewById(R.id.tvPrice)
        private val tvType: TextView = itemView.findViewById(R.id.tvType)
        private val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)
        private val btnEdit: TextView = itemView.findViewById(R.id.btnEdit)

        fun bind(listing: Listing) {
            tvTitle.text = listing.title
            tvLocation.text = "📍 ${listing.location}"
            tvPrice.text = "💰 BWP ${listing.price}/month"
            tvType.text = "🏠 ${listing.type}"

            if (listing.reserved) {
                tvStatus.visibility = View.VISIBLE
                tvStatus.text = "🔴 RESERVED"
                tvStatus.setTextColor(android.graphics.Color.parseColor("#F44336"))
            } else {
                tvStatus.visibility = View.GONE
            }

            // Load image
            val imageUrl = if (listing.imageUrls.isNotEmpty()) {
                listing.imageUrls.first()
            } else {
                null
            }

            Glide.with(itemView.context)
                .load(imageUrl)
                .placeholder(R.drawable.house_placeholder)
                .error(R.drawable.house_placeholder)
                .into(ivListing)

            btnEdit.setOnClickListener {
                onItemClick(listing)
            }

            cardView.setOnClickListener {
                onItemClick(listing)
            }
        }
    }
}