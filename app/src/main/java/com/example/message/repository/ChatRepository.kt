package com.example.message.repository

import com.example.message.model.Chat
import com.example.message.model.Message
import com.example.message.model.User
import kotlinx.coroutines.flow.Flow

interface ChatRepository {
    fun getChats(): Flow<List<Chat>>
    fun getMessages(chatId: String): Flow<List<Message>>
    suspend fun sendMessage(chatId: String, text: String): Result<Unit>
    fun searchUsers(query: String): Flow<List<User>>
    suspend fun createOrGetChat(participantId: String): Result<String>
}
