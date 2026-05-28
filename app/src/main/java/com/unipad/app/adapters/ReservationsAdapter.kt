package com.unipad.app.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.unipad.app.R
import com.unipad.app.entities.Listing
import com.unipad.app.entities.Reservation

class ReservationsAdapter(
    private var reservations: List<Pair<Reservation, Listing?>>
) : RecyclerView.Adapter<ReservationsAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_reservation, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(reservations[position])
    }

    override fun getItemCount(): Int = reservations.size

    fun updateReservations(newReservations: List<Pair<Reservation, Listing?>>) {
        reservations = newReservations
        notifyDataSetChanged()
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val cardView: CardView = itemView.findViewById(R.id.cardView)
        private val ivListing: ImageView = itemView.findViewById(R.id.ivListing)
        private val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        private val tvLocation: TextView = itemView.findViewById(R.id.tvLocation)
        private val tvAmount: TextView = itemView.findViewById(R.id.tvAmount)
        private val tvDeposit: TextView = itemView.findViewById(R.id.tvDeposit)
        private val tvReceiptNumber: TextView = itemView.findViewById(R.id.tvReceiptNumber)
        private val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        private val tvMoveInDate: TextView = itemView.findViewById(R.id.tvMoveInDate)
        private val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)
        private val viewReceiptBtn: TextView = itemView.findViewById(R.id.viewReceiptBtn)

        fun bind(data: Pair<Reservation, Listing?>) {
            val reservation = data.first
            val listing = data.second

            // Format the date for display
            val formattedDate = if (reservation.paymentDate.length >= 16) {
                reservation.paymentDate.substring(0, 16)
            } else {
                reservation.paymentDate
            }

            // Display reservation/receipt details
            tvReceiptNumber.text = "🧾 Receipt: ${reservation.receiptNumber}"
            tvDate.text = "📅 Date: $formattedDate"
            tvAmount.text = "💰 Monthly Rent: BWP ${reservation.amount}"
            tvDeposit.text = "💵 Deposit Paid: BWP ${reservation.depositAmount}"
            tvStatus.text = "✅ Status: ${reservation.paymentStatus}"

            // Set status color
            when (reservation.paymentStatus) {
                "PAID" -> tvStatus.setTextColor(android.graphics.Color.parseColor("#4CAF50"))
                "PENDING" -> tvStatus.setTextColor(android.graphics.Color.parseColor("#FF9800"))
                "FAILED" -> tvStatus.setTextColor(android.graphics.Color.parseColor("#F44336"))
                else -> tvStatus.setTextColor(android.graphics.Color.parseColor("#9E9E9E"))
            }

            if (listing != null) {
                // Property details exist
                tvTitle.visibility = View.VISIBLE
                tvLocation.visibility = View.VISIBLE
                tvMoveInDate.visibility = View.VISIBLE
                ivListing.visibility = View.VISIBLE

                tvTitle.text = listing.title
                tvLocation.text = "📍 ${listing.location}"
                tvMoveInDate.text = "📆 Move-in: ${listing.availableDate}"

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
            } else {
                // Listing not found - show placeholder
                tvTitle.visibility = View.VISIBLE
                tvLocation.visibility = View.GONE
                tvMoveInDate.visibility = View.GONE
                ivListing.visibility = View.VISIBLE

                tvTitle.text = "🏠 Property ID: ${reservation.listingId}"
                Glide.with(itemView.context)
                    .load(R.drawable.house_placeholder)
                    .into(ivListing)
            }

            // View full receipt button
            viewReceiptBtn.visibility = View.VISIBLE
            viewReceiptBtn.setOnClickListener {
                showFullReceipt(reservation, listing)
            }

            // Click on the whole card to show receipt
            cardView.setOnClickListener {
                showFullReceipt(reservation, listing)
            }
        }

        private fun showFullReceipt(reservation: Reservation, listing: Listing?) {
            val propertyName = listing?.title ?: "Property ID: ${reservation.listingId}"
            val propertyLocation = listing?.location ?: "Unknown"
            val moveInDate = listing?.availableDate ?: reservation.moveInDate

            val formattedPaymentDate = if (reservation.paymentDate.length >= 16) {
                reservation.paymentDate.substring(0, 16)
            } else {
                reservation.paymentDate
            }

            val formattedReservationDate = if (reservation.reservationDate.length >= 16) {
                reservation.reservationDate.substring(0, 16)
            } else {
                reservation.reservationDate
            }

            AlertDialog.Builder(itemView.context)
                .setTitle("🧾 OFFICIAL RESERVATION RECEIPT")
                .setMessage("""
                    
                    ═══════════════════════════════════════
                          UNIPAD RESERVATION RECEIPT
                    ═══════════════════════════════════════
                    
                    ┌─────────────────────────────────────┐
                    │         RECEIPT INFORMATION         │
                    └─────────────────────────────────────┘
                    
                    Receipt Number: ${reservation.receiptNumber}
                    Transaction Date: $formattedPaymentDate
                    
                    ┌─────────────────────────────────────┐
                    │          PROPERTY DETAILS           │
                    └─────────────────────────────────────┘
                    
                    Property Name: $propertyName
                    Location: $propertyLocation
                    Move-in Date: $moveInDate
                    
                    ┌─────────────────────────────────────┐
                    │           PAYMENT DETAILS           │
                    └─────────────────────────────────────┘
                    
                    Monthly Rent: BWP ${String.format("%.2f", reservation.amount)}
                    Deposit Paid: BWP ${String.format("%.2f", reservation.depositAmount)}
                    Total Amount: BWP ${String.format("%.2f", reservation.depositAmount)}
                    
                    Payment Status: ${reservation.paymentStatus}
                    
                    ┌─────────────────────────────────────┐
                    │          RESERVATION INFO           │
                    └─────────────────────────────────────┘
                    
                    Reservation Date: $formattedReservationDate
                    Reservation ID: ${reservation.id}
                    
                    ═══════════════════════════════════════
                    Thank you for choosing UniPad!
                    Your reservation has been confirmed.
                    ═══════════════════════════════════════
                    
                    Please keep this receipt for your records.
                """.trimIndent())
                .setPositiveButton("Close") { dialog, _ ->
                    dialog.dismiss()
                }
                .setNeutralButton("Share Receipt") { _, _ ->
                    shareReceipt(reservation, propertyName, propertyLocation, moveInDate, formattedPaymentDate)
                }
                .show()
        }

        private fun shareReceipt(reservation: Reservation, propertyName: String, propertyLocation: String, moveInDate: String, paymentDate: String) {
            val shareMessage = """
                🧾 UNIPAD RESERVATION RECEIPT
                
                Receipt Number: ${reservation.receiptNumber}
                Date: $paymentDate
                
                Property: $propertyName
                Location: $propertyLocation
                Move-in Date: $moveInDate
                
                Deposit Paid: BWP ${reservation.depositAmount}
                Monthly Rent: BWP ${reservation.amount}
                Status: ${reservation.paymentStatus}
                
                Thank you for choosing UniPad!
            """.trimIndent()

            val shareIntent = android.content.Intent().apply {
                action = android.content.Intent.ACTION_SEND
                putExtra(android.content.Intent.EXTRA_TEXT, shareMessage)
                type = "text/plain"
            }
            itemView.context.startActivity(android.content.Intent.createChooser(shareIntent, "Share Receipt"))
        }
    }
}