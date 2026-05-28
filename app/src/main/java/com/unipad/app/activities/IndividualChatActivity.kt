package com.unipad.app.activities

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.unipad.app.adapters.MessageAdapter
import com.unipad.app.databinding.ActivityIndividualChatBinding
import com.unipad.app.database.AppDatabase
import com.unipad.app.entities.Message
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class IndividualChatActivity : AppCompatActivity() {

    private lateinit var binding: ActivityIndividualChatBinding
    private lateinit var messageAdapter: MessageAdapter
    private lateinit var sharedPreferences: SharedPreferences
    private var currentUserId: Int = 0
    private var partnerId: Int = 0
    private var partnerName: String = ""
    private var partnerRole: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityIndividualChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sharedPreferences = getSharedPreferences("UniPadPrefs", Context.MODE_PRIVATE)
        currentUserId = sharedPreferences.getInt("userId", 0)
        partnerId = intent.getIntExtra("partner_id", 0)
        partnerName = intent.getStringExtra("partner_name") ?: "User"
        partnerRole = intent.getStringExtra("partner_role") ?: ""

        supportActionBar?.title = partnerName
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        setupRecyclerView()
        loadMessages()
        setupSendButton()

        // Mark messages as read
        markMessagesAsRead()
    }

    private fun setupRecyclerView() {
        messageAdapter = MessageAdapter(currentUserId)
        binding.recyclerViewChat.apply {
            layoutManager = LinearLayoutManager(this@IndividualChatActivity)
            adapter = messageAdapter
        }
    }

    private fun loadMessages() {
        lifecycleScope.launch {
            val messageDao = AppDatabase.getDatabase(this@IndividualChatActivity).messageDao()
            messageDao.getConversation(currentUserId, partnerId).observe(this@IndividualChatActivity) { messages ->
                messageAdapter.submitList(messages)
                if (messages.isNotEmpty()) {
                    binding.recyclerViewChat.scrollToPosition(messages.size - 1)
                }
            }
        }
    }

    private fun markMessagesAsRead() {
        lifecycleScope.launch {
            val messageDao = AppDatabase.getDatabase(this@IndividualChatActivity).messageDao()
            messageDao.markMessagesAsRead(currentUserId, partnerId)
        }
    }

    private fun setupSendButton() {
        binding.btnSend.setOnClickListener {
            val text = binding.etMessage.text?.toString()?.trim() ?: ""
            if (text.isNotEmpty()) {
                sendMessage(text)
            }
        }
    }

    private fun sendMessage(text: String) {
        lifecycleScope.launch {
            try {
                val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
                val message = Message(
                    senderId = currentUserId,
                    receiverId = partnerId,
                    text = text,
                    timestamp = timestamp,
                    isRead = false
                )
                val messageDao = AppDatabase.getDatabase(this@IndividualChatActivity).messageDao()
                messageDao.sendMessage(message)
                binding.etMessage.text?.clear()
            } catch (e: Exception) {
                Toast.makeText(this@IndividualChatActivity, "Failed to send message", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}