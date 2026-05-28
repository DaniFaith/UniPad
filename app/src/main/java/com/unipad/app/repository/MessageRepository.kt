package com.unipad.app.repository

import androidx.lifecycle.LiveData
import com.unipad.app.dao.MessageDao
import com.unipad.app.entities.Message

class MessageRepository(private val messageDao: MessageDao) {

    suspend fun sendMessage(message: Message): Long {
        return messageDao.sendMessage(message)
    }

    fun getConversation(userId: Int, otherUserId: Int): LiveData<List<Message>> {
        return messageDao.getConversation(userId, otherUserId)
    }

    suspend fun getUnreadMessages(userId: Int): List<Message> {
        return messageDao.getUnreadMessages(userId)
    }

    suspend fun markMessagesAsRead(userId: Int, otherUserId: Int) {
        messageDao.markMessagesAsRead(userId, otherUserId)
    }
}