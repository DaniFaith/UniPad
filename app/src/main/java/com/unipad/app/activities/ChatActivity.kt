package com.unipad.app.activities

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.unipad.app.R
import com.unipad.app.database.AppDatabase
import com.unipad.app.entities.Message
import com.unipad.app.entities.User
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class ChatActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var etMessage: EditText
    private lateinit var btnSend: Button
    private lateinit var tvNoMessages: TextView
    private lateinit var spinnerUsers: Spinner
    private lateinit var tvUnreadBadge: TextView

    private lateinit var sharedPreferences: SharedPreferences
    private var currentUserId: Int = 0
    private var currentUserRole: String = ""
    private var selectedUserId: Int = 0
    private var messages = mutableListOf<Message>()
    private lateinit var adapter: MessageAdapter
    private lateinit var usersList: MutableList<User>

    private val handler = Handler(Looper.getMainLooper())
    private var refreshRunnable: Runnable? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)

        // Initialize views
        recyclerView = findViewById(R.id.recyclerViewChat)
        etMessage = findViewById(R.id.etMessage)
        btnSend = findViewById(R.id.btnSend)
        tvNoMessages = findViewById(R.id.tvNoMessages)
        spinnerUsers = findViewById(R.id.spinnerUsers)
        tvUnreadBadge = findViewById(R.id.tvUnreadBadge)

        sharedPreferences = getSharedPreferences("UniPadPrefs", Context.MODE_PRIVATE)
        currentUserId = sharedPreferences.getInt("userId", 0)
        currentUserRole = sharedPreferences.getString("userRole", "") ?: ""

        usersList = mutableListOf()

        setupRecyclerView()
        loadUsers()
        setupSendButton()
        startRealTimeRefresh()
    }

    private fun startRealTimeRefresh() {
        refreshRunnable = object : Runnable {
            override fun run() {
                refreshMessages()
                handler.postDelayed(this, 3000) // Refresh every 3 seconds
            }
        }
        handler.postDelayed(refreshRunnable!!, 3000)
    }

    private fun refreshMessages() {
        if (selectedUserId != 0) {
            loadMessages()
        }
        updateUnreadBadge()
    }

    private fun updateUnreadBadge() {
        lifecycleScope.launch {
            try {
                val messageDao = AppDatabase.getDatabase(this@ChatActivity).messageDao()
                val unreadCount = messageDao.getUnreadCount(currentUserId)

                if (unreadCount > 0) {
                    tvUnreadBadge.visibility = View.VISIBLE
                    tvUnreadBadge.text = if (unreadCount > 99) "99+" else unreadCount.toString()
                } else {
                    tvUnreadBadge.visibility = View.GONE
                }
            } catch (e: Exception) {
                Log.e("ChatActivity", "Error updating badge: ${e.message}")
            }
        }
    }

    private fun setupRecyclerView() {
        adapter = MessageAdapter(currentUserId)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    private fun loadUsers() {
        lifecycleScope.launch {
            try {
                val userDao = AppDatabase.getDatabase(this@ChatActivity).userDao()

                // Get users based on role
                if (currentUserRole == "STUDENT") {
                    usersList.clear()
                    usersList.addAll(userDao.getAllLandlords())
                    Log.d("ChatActivity", "Found ${usersList.size} landlords")
                } else {
                    usersList.clear()
                    usersList.addAll(userDao.getAllStudents())
                    Log.d("ChatActivity", "Found ${usersList.size} students")
                }

                if (usersList.isEmpty()) {
                    tvNoMessages.visibility = View.VISIBLE
                    tvNoMessages.text = "No users available to chat with.\n\nClick 'Seed Database' on login screen."
                    spinnerUsers.visibility = View.GONE
                    etMessage.visibility = View.GONE
                    btnSend.visibility = View.GONE
                    return@launch
                }

                // Setup spinner with user list
                val userNames = usersList.map { "${it.fullName} (${it.email})" }
                val spinnerAdapter = ArrayAdapter(this@ChatActivity, android.R.layout.simple_spinner_item, userNames)
                spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                spinnerUsers.adapter = spinnerAdapter

                spinnerUsers.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                        selectedUserId = usersList[position].id
                        // Mark messages as read when selecting a user
                        markMessagesAsRead()
                        loadMessages()
                    }

                    override fun onNothingSelected(parent: AdapterView<*>) {}
                }

                // Select first user by default
                if (usersList.isNotEmpty()) {
                    selectedUserId = usersList[0].id
                    markMessagesAsRead()
                    loadMessages()
                }

                tvNoMessages.visibility = View.GONE
                spinnerUsers.visibility = View.VISIBLE
                etMessage.visibility = View.VISIBLE
                btnSend.visibility = View.VISIBLE

            } catch (e: Exception) {
                Log.e("ChatActivity", "Error loading users: ${e.message}", e)
                tvNoMessages.visibility = View.VISIBLE
                tvNoMessages.text = "Error loading users: ${e.message}"
            }
        }
    }

    private fun markMessagesAsRead() {
        lifecycleScope.launch {
            try {
                val messageDao = AppDatabase.getDatabase(this@ChatActivity).messageDao()
                messageDao.markMessagesAsRead(currentUserId, selectedUserId)
                updateUnreadBadge()
            } catch (e: Exception) {
                Log.e("ChatActivity", "Error marking messages as read: ${e.message}")
            }
        }
    }

    private fun loadMessages() {
        if (selectedUserId == 0) return

        lifecycleScope.launch {
            try {
                val messageDao = AppDatabase.getDatabase(this@ChatActivity).messageDao()
                messageDao.getConversation(currentUserId, selectedUserId).observe(this@ChatActivity) { newMessages ->
                    messages = newMessages.toMutableList()
                    adapter.updateMessages(messages)
                    if (messages.isNotEmpty()) {
                        tvNoMessages.visibility = View.GONE
                        recyclerView.scrollToPosition(messages.size - 1)
                    } else {
                        tvNoMessages.visibility = View.VISIBLE
                        tvNoMessages.text = "No messages yet. Start a conversation!"
                    }
                }
            } catch (e: Exception) {
                Log.e("ChatActivity", "Error loading messages: ${e.message}", e)
            }
        }
    }

    private fun setupSendButton() {
        btnSend.setOnClickListener {
            val text = etMessage.text.toString().trim()
            if (text.isNotEmpty() && selectedUserId != 0) {
                sendMessage(text)
            } else if (selectedUserId == 0) {
                Toast.makeText(this, "Please select a user first", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun sendMessage(text: String) {
        lifecycleScope.launch {
            try {
                val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
                val message = Message(
                    senderId = currentUserId,
                    receiverId = selectedUserId,
                    text = text,
                    timestamp = timestamp,
                    isRead = false
                )
                val messageDao = AppDatabase.getDatabase(this@ChatActivity).messageDao()
                messageDao.sendMessage(message)
                etMessage.text.clear()

                // Scroll to bottom
                recyclerView.scrollToPosition(adapter.itemCount - 1)

                // Show sent confirmation
                Toast.makeText(this@ChatActivity, "Message sent", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this@ChatActivity, "Failed to send message: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        refreshRunnable?.let { handler.removeCallbacks(it) }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    inner class MessageAdapter(private val currentUserId: Int) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

        private var messages = listOf<Message>()
        private val VIEW_TYPE_SENT = 1
        private val VIEW_TYPE_RECEIVED = 2

        fun updateMessages(newMessages: List<Message>) {
            messages = newMessages
            notifyDataSetChanged()
        }

        override fun getItemViewType(position: Int): Int {
            return if (messages[position].senderId == currentUserId) VIEW_TYPE_SENT else VIEW_TYPE_RECEIVED
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(if (viewType == VIEW_TYPE_SENT) R.layout.item_message_sent else R.layout.item_message_received, parent, false)
            return MessageViewHolder(view)
        }

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            val message = messages[position]
            val viewHolder = holder as MessageViewHolder

            if (holder.itemViewType == VIEW_TYPE_SENT) {
                viewHolder.tvMessage.text = message.text
                viewHolder.tvTime.text = message.timestamp.substring(11, 16)
            } else {
                viewHolder.tvMessage.text = message.text
                viewHolder.tvTime.text = message.timestamp.substring(11, 16)
            }
        }

        override fun getItemCount(): Int = messages.size

        inner class MessageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val tvMessage: TextView = itemView.findViewById(R.id.tvMessage)
            val tvTime: TextView = itemView.findViewById(R.id.tvTime)
        }
    }
}