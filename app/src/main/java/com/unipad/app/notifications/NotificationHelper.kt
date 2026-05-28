package com.unipad.app.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.unipad.app.R
import com.unipad.app.activities.LandlordDashboardActivity
import com.unipad.app.activities.MainActivity

class NotificationHelper(private val context: Context) {

    companion object {
        const val PAYMENT_CHANNEL_ID = "unipad_payment_channel"
        const val PAYMENT_CHANNEL_NAME = "UniPad Payment Notifications"
        const val FILTER_CHANNEL_ID = "unipad_filter_channel"
        const val FILTER_CHANNEL_NAME = "UniPad Filter Alerts"
        const val PAYMENT_NOTIFICATION_ID = 2001
        const val FILTER_NOTIFICATION_ID = 3001
    }

    fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Payment Notification Channel
            val paymentChannel = NotificationChannel(
                PAYMENT_CHANNEL_ID,
                PAYMENT_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications when students make payments and reserve your properties"
                enableLights(true)
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 500, 200, 500, 200, 500)
                importance = NotificationManager.IMPORTANCE_HIGH
            }

            // Filter Alert Notification Channel
            val filterChannel = NotificationChannel(
                FILTER_CHANNEL_ID,
                FILTER_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications when new listings match your saved filters"
                enableLights(true)
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 500, 200, 500)
                importance = NotificationManager.IMPORTANCE_HIGH
            }

            val notificationManager = context.getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(paymentChannel)
            notificationManager.createNotificationChannel(filterChannel)
        }
    }

    fun sendPaymentNotification(
        landlordId: Int,
        propertyTitle: String,
        amount: Double,
        receiptNumber: String
    ) {
        val intent = Intent(context, LandlordDashboardActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("navigate_to", "reservations")
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            landlordId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, PAYMENT_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("💰 New Reservation & Payment Received!")
            .setContentText("A student has reserved your property and paid BWP $amount")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("""
                    🏠 Property: $propertyTitle
                    💵 Amount Paid: BWP $amount
                    🧾 Receipt: $receiptNumber
                    
                    Tap to view your reservations.
                """.trimIndent()))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        val notificationManager = context.getSystemService(NotificationManager::class.java)
        notificationManager.notify(PAYMENT_NOTIFICATION_ID + landlordId, notification)
    }

    fun sendPaymentConfirmationToStudent(
        studentId: Int,
        propertyTitle: String,
        amount: Double,
        receiptNumber: String
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("navigate_to", "reservations")
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            studentId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, PAYMENT_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("✅ Payment Confirmed!")
            .setContentText("Your payment for $propertyTitle has been confirmed. Receipt: $receiptNumber")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("""
                    🏠 Property: $propertyTitle
                    💵 Amount Paid: BWP $amount
                    🧾 Receipt Number: $receiptNumber
                    ✅ Status: COMPLETED
                    
                    Tap to view your reservation.
                """.trimIndent()))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        val notificationManager = context.getSystemService(NotificationManager::class.java)
        notificationManager.notify(PAYMENT_NOTIFICATION_ID + studentId + 1000, notification)
    }

    // Smart Filter Alert - When new listings match saved filter
    fun sendFilterMatchNotification(
        filterName: String,
        matchCount: Int,
        listingTitle: String? = null,
        listingPrice: Double? = null
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("open_filters", true)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            filterName.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification: NotificationCompat.Builder

        if (matchCount == 1 && listingTitle != null && listingPrice != null) {
            // Single match - show specific property
            notification = NotificationCompat.Builder(context, FILTER_CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle("🔔 New Listing Matches Your Filter!")
                .setContentText("$listingTitle - BWP $listingPrice matches '$filterName'")
                .setStyle(NotificationCompat.BigTextStyle()
                    .bigText("""
                        🏠 Property: $listingTitle
                        💰 Price: BWP $listingPrice
                        🎯 Filter: $filterName
                        
                        Tap to view this property now!
                    """.trimIndent()))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
        } else {
            // Multiple matches
            notification = NotificationCompat.Builder(context, FILTER_CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle("🔔 New Listings Available!")
                .setContentText("$matchCount new listing(s) match your filter '$filterName'")
                .setStyle(NotificationCompat.BigTextStyle()
                    .bigText("""
                        🎯 Filter: $filterName
                        📊 Found $matchCount new listing(s) matching your preferences!
                        
                        Tap to view them now.
                    """.trimIndent()))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
        }

        val notificationManager = context.getSystemService(NotificationManager::class.java)
        notificationManager.notify(FILTER_NOTIFICATION_ID + filterName.hashCode(), notification.build())
    }

    // Multiple matches summary notification
    fun sendMultipleMatchesNotification(filterName: String, matchCount: Int) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("open_filters", true)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            filterName.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, FILTER_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("🔔 New Listings Available!")
            .setContentText("$matchCount new listing(s) match your filter '$filterName'")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("""
                    🎯 Saved Filter: $filterName
                    📊 Found $matchCount new listing(s) matching your preferences!
                    
                    • Check them out before they're gone
                    • Tap to view all matching properties
                """.trimIndent()))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        val notificationManager = context.getSystemService(NotificationManager::class.java)
        notificationManager.notify(FILTER_NOTIFICATION_ID + filterName.hashCode(), notification)
    }

    // Welcome notification for new users
    fun sendWelcomeNotification(userName: String) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, FILTER_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("🎉 Welcome to UniPad, $userName!")
            .setContentText("Start finding your perfect home today")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("""
                    Welcome to UniPad! Here's how to get started:
                    
                    1️⃣ Browse available properties
                    2️⃣ Filter by price, location, and date
                    3️⃣ Save your favorite filters
                    4️⃣ Get notified when new listings match
                    
                    Happy house hunting! 🏠
                """.trimIndent()))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        val notificationManager = context.getSystemService(NotificationManager::class.java)
        notificationManager.notify(1000, notification)
    }
}