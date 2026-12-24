package ru.netology

data class Message(
    val id: Int,
    val text: String,
    val isRead: Boolean = false
)

data class Chat(
    val companionId: Int,
    val messages: MutableList<Message> = mutableListOf()
)