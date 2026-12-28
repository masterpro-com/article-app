package online.uzarticle.edu.data

import androidx.compose.runtime.Immutable

@Immutable
data class ArticleItem(
    val id: String,
    val slug: String,
    val title: String,
    val excerpt: String,
    val body: String,
    val level: String,
    val createdAt: String
)

@Immutable
data class MediaItem(
    val id: String,
    val title: String,
    val description: String,
    val mediaUrl: String,
    val mediaType: String,
    val level: String,
    val authorName: String,
    val viewsCount: Int,
    val thumbnailUrl: String = ""
)

@Immutable
data class AppUpdateInfo(
    val latestCode: Int,
    val latestName: String,
    val notes: String,
    val apkUrl: String
)

@Immutable
data class AuthUser(
    val id: String,
    val name: String,
    val username: String,
    val phone: String,
    val role: String,
    val verified: Boolean = false,
    val isPremium: Boolean = false
)

@Immutable
data class ChatRoom(
    val id: String,
    val title: String,
    val subtitle: String,
    val type: String,
    val count: Int,
    val lastMessage: String,
    val lastTime: String
)

@Immutable
data class ChatMessage(
    val id: String,
    val room: String,
    val senderId: String,
    val senderName: String,
    val isMine: Boolean,
    val text: String,
    val createdAt: String
)

@Immutable
data class GrammarItem(
    val id: String,
    val title: String,
    val level: String,
    val summary: String,
    val body: String
)

@Immutable
data class ListeningItem(
    val id: String,
    val title: String,
    val level: String,
    val description: String,
    val audioUrl: String
)

@Immutable
data class FlashcardItem(
    val id: String,
    val word: String,
    val meaning: String,
    val example: String
)
