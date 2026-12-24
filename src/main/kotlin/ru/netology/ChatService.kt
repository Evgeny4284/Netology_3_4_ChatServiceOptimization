package ru.netology

object ChatService {
    private val chats = mutableListOf<Chat>()
    private var nextMessageId = 1

    fun addMessage(companionId: Int, text: String): Message {
        val message = Message(id = nextMessageId++, text = text)
        val chat = chats.find { it.companionId == companionId }

        if (chat == null) {
            chats.add(
                Chat(
                    companionId = companionId,
                    messages = mutableListOf(message)
                )
            )
        } else {
            chat.messages.add(message)
        }

        return message
    }

    fun getChats(): List<Chat> = chats.toList()

    fun getUnreadChatsCount(): Int =
        chats.asSequence()
            .count { chat ->
                chat.messages.any { message -> !message.isRead }
            }

    fun getLastMessages(): List<String> =
        chats.asSequence()
            .map { chat ->
                chat.messages.lastOrNull()?.text ?: "нет сообщений"
            }
            .toList()

    fun getMessages(companionId: Int, count: Int): List<Message> {
        if (count <= 0) {
            throw IllegalArgumentException(
                "Количество сообщений должно быть больше нуля"
            )
        }

        val chat = getChat(companionId)
        val selectedMessages = chat.messages.takeLast(count)

        val readMessages = selectedMessages.asSequence()
            .map { message ->
                message.copy(isRead = true)
            }
            .toList()

        readMessages.forEach { readMessage ->
            val index = chat.messages.indexOfFirst { message ->
                message.id == readMessage.id
            }
            chat.messages[index] = readMessage
        }

        return readMessages
    }

    fun editMessage(
        companionId: Int,
        messageId: Int,
        newText: String
    ): Message {
        val chat = getChat(companionId)
        val index = chat.messages.indexOfFirst { message ->
            message.id == messageId
        }

        if (index == -1) {
            throw NoSuchElementException(
                "Сообщение с ID $messageId не найдено"
            )
        }

        val editedMessage = chat.messages[index].copy(text = newText)
        chat.messages[index] = editedMessage

        return editedMessage
    }

    fun deleteMessage(companionId: Int, messageId: Int): Message {
        val chat = getChat(companionId)
        val index = chat.messages.indexOfFirst { message ->
            message.id == messageId
        }

        if (index == -1) {
            throw NoSuchElementException(
                "Сообщение с ID $messageId не найдено"
            )
        }

        return chat.messages.removeAt(index)
    }

    fun deleteChat(companionId: Int): Chat {
        val chat = getChat(companionId)
        chats.remove(chat)
        return chat
    }

    fun clear() {
        chats.clear()
        nextMessageId = 1
    }

    private fun getChat(companionId: Int): Chat =
        chats.find { chat -> chat.companionId == companionId }
            ?: throw NoSuchElementException(
                "Чат с собеседником $companionId не найден"
            )
}