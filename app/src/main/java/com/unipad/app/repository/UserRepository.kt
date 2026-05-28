package com.unipad.app.repository

import com.unipad.app.dao.UserDao
import com.unipad.app.entities.User

class UserRepository(private val userDao: UserDao) {

    suspend fun register(user: User): Long {
        return userDao.registerUser(user)
    }

    suspend fun login(email: String, password: String): User? {
        return userDao.loginUser(email, password)
    }

    suspend fun getUserByEmail(email: String): User? {
        return userDao.getUserByEmail(email)
    }

    suspend fun getUserById(userId: Int): User? {
        return userDao.getUserById(userId)
    }

    suspend fun updateUser(user: User) {
        userDao.updateUser(user)
    }
}