package com.example.message.model

data class User(
    val userId: String = "",
    val username: String = "",
    val email: String = "",
    val profilePictureUrl: String = "",
    val isOnline: Boolean = false,
    val lastSeen: Long = 0L
)
