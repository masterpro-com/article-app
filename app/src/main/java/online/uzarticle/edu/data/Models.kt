package online.uzarticle.edu.data

data class ArticleItem(
    val id: String,
    val slug: String,
    val title: String,
    val excerpt: String,
    val body: String,
    val level: String,
    val createdAt: String
)

data class MediaItem(
    val id: String,
    val title: String,
    val description: String,
    val mediaUrl: String,
    val mediaType: String,
    val level: String,
    val authorName: String,
    val viewsCount: Int
)

data class AppUpdateInfo(
    val latestCode: Int,
    val latestName: String,
    val notes: String,
    val apkUrl: String
)

data class AuthUser(
    val id: String,
    val name: String,
    val username: String,
    val phone: String,
    val role: String
)

data class ChatRoom(
    val id: String,
    val title: String,
    val subtitle: String,
    val type: String,
    val count: Int,
    val lastMessage: String,
    val lastTime: String
)

data class ChatMessage(
    val id: String,
    val room: String,
    val senderId: String,
    val senderName: String,
    val isMine: Boolean,
    val text: String,
    val createdAt: String
)
