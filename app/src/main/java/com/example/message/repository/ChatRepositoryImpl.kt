package com.example.message.repository

import com.example.message.model.Chat
import com.example.message.model.Message
import com.example.message.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class ChatRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : ChatRepository {

    override fun getChats(): Flow<List<Chat>> = callbackFlow {
        val currentUserId = auth.currentUser?.uid ?: return@callbackFlow
        val listener = firestore.collection("chats")
            .whereArrayContains("participantIds", currentUserId)
            .orderBy("lastMessageTimestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                val chats = snapshot?.documents?.mapNotNull { it.toObject(Chat::class.java) } ?: emptyList()
                trySend(chats)
            }
        awaitClose { listener.remove() }
    }

    override fun getMessages(chatId: String): Flow<List<Message>> = callbackFlow {
        val listener = firestore.collection("chats").document(chatId)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                val messages = snapshot?.documents?.mapNotNull { it.toObject(Message::class.java) } ?: emptyList()
                trySend(messages)
            }
        awaitClose { listener.remove() }
    }

    override suspend fun sendMessage(chatId: String, text: String): Result<Unit> {
        return try {
            val currentUserId = auth.currentUser?.uid ?: throw Exception("Not logged in")
            val message = Message(
                senderId = currentUserId,
                text = text,
                timestamp = System.currentTimeMillis()
            )
            firestore.collection("chats").document(chatId)
                .collection("messages").add(message).await()
            
            firestore.collection("chats").document(chatId).update(
                "lastMessage", text,
                "lastMessageTimestamp", message.timestamp
            ).await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun searchUsers(query: String): Flow<List<User>> = callbackFlow {
        val listener = firestore.collection("users")
            .whereGreaterThanOrEqualTo("username", query)
            .whereLessThanOrEqualTo("username", query + "\uf8ff")
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                val users = snapshot?.documents?.mapNotNull { it.toObject(User::class.java) } ?: emptyList()
                trySend(users)
            }
        awaitClose { listener.remove() }
    }

    override suspend fun createOrGetChat(participantId: String): Result<String> {
        return try {
            val currentUserId = auth.currentUser?.uid ?: throw Exception("Not logged in")
            val chatIds = listOf(currentUserId, participantId).sorted()
            
            val existingChat = firestore.collection("chats")
                .whereEqualTo("participantIds", chatIds)
                .get().await()
            
            if (!existingChat.isEmpty) {
                Result.success(existingChat.documents[0].id)
            } else {
                val chat = Chat(
                    chatId = firestore.collection("chats").document().id,
                    participantIds = chatIds
                )
                firestore.collection("chats").document(chat.chatId).set(chat).await()
                Result.success(chat.chatId)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
