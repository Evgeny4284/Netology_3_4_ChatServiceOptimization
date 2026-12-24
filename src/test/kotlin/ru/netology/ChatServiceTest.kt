package ru.netology

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ChatServiceTest {

    @Before
    fun setUp() {
        ChatService.clear()
    }

    @Test
    fun addMessage_shouldCreateChat() {
        val message = ChatService.addMessage(
            companionId = 1,
            text = "Первое сообщение"
        )

        val chats = ChatService.getChats()

        assertEquals(1, chats.size)
        assertEquals(1, chats.first().companionId)
        assertEquals(listOf(message), chats.first().messages)
    }

    @Test
    fun addMessage_shouldAddToExistingChat() {
        ChatService.addMessage(companionId = 1, text = "Первое")
        ChatService.addMessage(companionId = 1, text = "Второе")
        ChatService.addMessage(companionId = 2, text = "Другой чат")

        val chats = ChatService.getChats()
        val firstChat = chats.first { chat -> chat.companionId == 1 }

        assertEquals(2, chats.size)
        assertEquals(2, firstChat.messages.size)
        assertEquals("Второе", firstChat.messages.last().text)
    }

    @Test
    fun getChats_shouldReturnAllChats() {
        ChatService.addMessage(companionId = 1, text = "Чат 1")
        ChatService.addMessage(companionId = 2, text = "Чат 2")

        val companionIds = ChatService.getChats().map { chat ->
            chat.companionId
        }

        assertEquals(listOf(1, 2), companionIds)
    }

    @Test
    fun getUnreadChatsCount_shouldCountOnlyUnreadChats() {
        ChatService.addMessage(companionId = 1, text = "Непрочитанное")
        ChatService.addMessage(companionId = 1, text = "Ещё одно")
        ChatService.addMessage(companionId = 2, text = "Другой чат")

        assertEquals(2, ChatService.getUnreadChatsCount())

        ChatService.getMessages(companionId = 1, count = 2)

        assertEquals(1, ChatService.getUnreadChatsCount())
    }

    @Test
    fun getLastMessages_shouldReturnLastTextFromEachChat() {
        ChatService.addMessage(companionId = 1, text = "Первое")
        ChatService.addMessage(companionId = 1, text = "Последнее")
        ChatService.addMessage(companionId = 2, text = "Другой чат")

        val result = ChatService.getLastMessages()

        assertEquals(listOf("Последнее", "Другой чат"), result)
    }

    @Test
    fun getLastMessages_shouldReturnPlaceholderWhenChatIsEmpty() {
        val message = ChatService.addMessage(
            companionId = 1,
            text = "Единственное сообщение"
        )

        ChatService.deleteMessage(
            companionId = 1,
            messageId = message.id
        )

        assertEquals(
            listOf("нет сообщений"),
            ChatService.getLastMessages()
        )
    }

    @Test
    fun getMessages_shouldReturnLastMessagesAndMarkThemRead() {
        ChatService.addMessage(companionId = 1, text = "Первое")
        ChatService.addMessage(companionId = 1, text = "Второе")
        ChatService.addMessage(companionId = 1, text = "Третье")

        val result = ChatService.getMessages(companionId = 1, count = 2)
        val messagesInChat = ChatService.getChats().first().messages

        assertEquals("Второе", result[0].text)
        assertEquals("Третье", result[1].text)

        assertTrue(result[0].isRead)
        assertTrue(result[1].isRead)

        assertFalse(messagesInChat[0].isRead)
        assertTrue(messagesInChat[1].isRead)
        assertTrue(messagesInChat[2].isRead)

        assertEquals(1, ChatService.getUnreadChatsCount())
    }

    @Test(expected = NoSuchElementException::class)
    fun getMessages_shouldThrowIfChatNotFound() {
        ChatService.getMessages(companionId = 999, count = 1)
    }

    @Test(expected = IllegalArgumentException::class)
    fun getMessages_shouldThrowIfCountNotPositive() {
        ChatService.addMessage(companionId = 1, text = "Сообщение")

        ChatService.getMessages(companionId = 1, count = 0)
    }

    @Test
    fun editMessage_shouldChangeText() {
        val message = ChatService.addMessage(
            companionId = 1,
            text = "Старый текст"
        )

        val result = ChatService.editMessage(
            companionId = 1,
            messageId = message.id,
            newText = "Новый текст"
        )

        assertEquals("Новый текст", result.text)
        assertEquals(
            "Новый текст",
            ChatService.getChats().first().messages.first().text
        )
    }

    @Test(expected = NoSuchElementException::class)
    fun editMessage_shouldThrowIfMessageNotFound() {
        ChatService.addMessage(companionId = 1, text = "Сообщение")

        ChatService.editMessage(
            companionId = 1,
            messageId = 999,
            newText = "Новый текст"
        )
    }

    @Test
    fun deleteMessage_shouldRemoveMessage() {
        val first = ChatService.addMessage(companionId = 1, text = "Первое")
        val second = ChatService.addMessage(companionId = 1, text = "Второе")

        val deleted = ChatService.deleteMessage(
            companionId = 1,
            messageId = first.id
        )

        assertEquals(first, deleted)
        assertEquals(
            listOf(second),
            ChatService.getChats().first().messages
        )
    }

    @Test(expected = NoSuchElementException::class)
    fun deleteMessage_shouldThrowIfMessageNotFound() {
        ChatService.addMessage(companionId = 1, text = "Сообщение")

        ChatService.deleteMessage(companionId = 1, messageId = 999)
    }

    @Test
    fun deleteChat_shouldRemoveWholeChat() {
        ChatService.addMessage(companionId = 1, text = "Первый чат")
        ChatService.addMessage(companionId = 2, text = "Второй чат")

        ChatService.deleteChat(companionId = 1)

        assertEquals(1, ChatService.getChats().size)
        assertEquals(2, ChatService.getChats().first().companionId)
    }

    @Test(expected = NoSuchElementException::class)
    fun deleteChat_shouldThrowIfChatNotFound() {
        ChatService.deleteChat(companionId = 999)
    }
}