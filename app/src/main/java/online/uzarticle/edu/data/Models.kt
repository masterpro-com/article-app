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
    val apkUrl: String,
    val sha256: String = ""
)

@Immutable
data class RemoteFlags(
    val gameEnabled: Boolean = true,
    val pdfEnabled: Boolean = true,
    val mediaEnabled: Boolean = true,
    val walletEnabled: Boolean = true,
    val chatEnabled: Boolean = true,
    val maintenanceMode: Boolean = false
)

@Immutable
data class RemoteAnnouncement(
    val enabled: Boolean = false,
    val title: String = "",
    val body: String = ""
)

@Immutable
data class RemoteAppConfig(
    val update: AppUpdateInfo? = null,
    val flags: RemoteFlags = RemoteFlags(),
    val announcement: RemoteAnnouncement = RemoteAnnouncement()
)

@Immutable
data class DeviceSession(
    val id: String,
    val deviceName: String,
    val osVersion: String,
    val location: String,
    val createdAt: String,
    val isCurrent: Boolean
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
data class ListeningQuestion(
    val q: String,
    val options: List<String>,
    val answerIndex: Int
)

@Immutable
data class ListeningItem(
    val id: String,
    val title: String,
    val level: String,
    val description: String,
    val audioUrl: String,
    val duration: String = "",
    val transcript: String = "",
    val questions: List<ListeningQuestion> = emptyList()
)

@Immutable
data class SpeakingPromptItem(
    val id: String,
    val part: String,
    val topic: String,
    val level: String = "B1–B2",
    val prompt: String,
    val bullets: List<String> = emptyList(),
    val tip: String = ""
)

@Immutable
data class FlashcardItem(
    val id: String,
    val word: String,
    val meaning: String,
    val example: String
)


@Immutable
data class ProfileAchievement(
    val id: String,
    val title: String,
    val subtitle: String
)

@Immutable
data class PublicProfileData(
    val id: String,
    val name: String,
    val username: String,
    val avatarUrl: String = "",
    val bio: String = "",
    val status: String = "",
    val badge: String = "none",
    val verified: Boolean = false,
    val isPremium: Boolean = false,
    val createdAt: String = "",
    val mediaCount: Int = 0,
    val viewsCount: Int = 0,
    val xp: Int = 0,
    val streak: Int = 0,
    val focusSessions: Int = 0,
    val achievements: List<ProfileAchievement> = emptyList()
)
