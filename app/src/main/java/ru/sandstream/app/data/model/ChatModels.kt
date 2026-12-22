package ru.sandstream.app.data.model

/**
 * Диалог, возвращаемый API /api/messaging/conversations/.
 * Идентификаторы соответствуют типам Django: conversation — Int, listing — UUID String.
 */
data class ChatConversation(
    val id: Int,
    val listing_id: String,
    val listing_title: String,
    val other_user: ChatUser,
    val last_message: ChatLastMessage?,
    val unread_count: Int,
    val created_at: String?,
    val updated_at: String?,
    val last_message_at: String?
)

data class ChatUser(
    val id: Int,
    val first_name: String,
    val last_name: String
)

data class ChatLastMessage(
    val id: Int,
    val author_id: Int,
    val text: String,
    val created_at: String
)

/** Сообщение из истории или результат отправки. */
data class ChatMessage(
    val id: Int,
    val conversation: Int,
    val author_id: Int,
    val author_first_name: String,
    val author_last_name: String,
    val text: String,
    val created_at: String,
    val read_at: String?
)

data class ChatReadReceipt(
    val marked_read: Int
)

data class PushDeviceRequest(
    val token: String,
    val platform: String = "android"
)
