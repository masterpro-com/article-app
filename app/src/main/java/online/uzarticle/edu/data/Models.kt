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
