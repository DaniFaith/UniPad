package com.unipad.app.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.unipad.app.entities.Message

@Dao
interface MessageDao {

    @Insert
    suspend fun sendMessage(message: Message): Long

    @Query("SELECT * FROM messages WHERE (senderId = :userId AND receiverId = :otherUserId) OR (senderId = :otherUserId AND receiverId = :userId) ORDER BY timestamp ASC")
    fun getConversation(userId: Int, otherUserId: Int): LiveData<List<Message>>

    @Query("SELECT * FROM messages WHERE receiverId = :userId AND isRead = false")
    suspend fun getUnreadMessages(userId: Int): List<Message>

    @Update
    suspend fun updateMessage(message: Message)

    @Query("UPDATE messages SET isRead = true WHERE receiverId = :userId AND senderId = :otherUserId")
    suspend fun markMessagesAsRead(userId: Int, otherUserId: Int)

    @Query("SELECT DISTINCT senderId FROM messages WHERE receiverId = :userId UNION SELECT DISTINCT receiverId FROM messages WHERE senderId = :userId")
    suspend fun getChatPartners(userId: Int): List<Int>

    @Query("SELECT COUNT(*) FROM messages WHERE receiverId = :userId AND isRead = 0")
    suspend fun getUnreadCount(userId: Int): Int
}