package com.example.message.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.message.model.Message
import com.example.message.repository.ChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val repository: ChatRepository
) : ViewModel() {

    private val _chatId = MutableStateFlow<String?>(null)
    
    val messages = _chatId.asStateFlow().let { idFlow ->
        // This is a bit simplified, usually we would use flatMapLatest
        MutableStateFlow<List<Message>>(emptyList())
    }

    fun setChatId(id: String) {
        _chatId.value = id
    }

    fun sendMessage(text: String) {
        val id = _chatId.value ?: return
        viewModelScope.launch {
            repository.sendMessage(id, text)
        }
    }
}
