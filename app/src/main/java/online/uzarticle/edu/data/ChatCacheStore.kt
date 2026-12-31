package online.uzarticle.edu.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Lightweight local JSON cache for instant 0ms chat opening and offline reading.
 * Stores rooms list and the latest 120 messages per room inside filesDir/chat_cache/.
 */
object ChatCacheStore {
    private const val MAX_MESSAGES_PER_ROOM = 120

    private fun dir(ctx: Context): File {
        val d = File(ctx.applicationContext.filesDir, "chat_cache")
        if (!d.exists()) d.mkdirs()
        return d
    }

    private fun safeName(roomId: String): String =
        roomId.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(80)

    fun saveRooms(ctx: Context, rooms: List<ChatRoom>) {
        runCatching {
            val arr = JSONArray()
            rooms.forEach { r ->
                arr.put(
                    JSONObject()
                        .put("id", r.id)
                        .put("title", r.title)
                        .put("subtitle", r.subtitle)
                        .put("type", r.type)
                        .put("count", r.count)
                        .put("lastMessage", r.lastMessage)
                        .put("lastTime", r.lastTime)
                )
            }
            File(dir(ctx), "rooms.json").writeText(arr.toString(), Charsets.UTF_8)
        }
    }

    fun loadRooms(ctx: Context): List<ChatRoom> = runCatching {
        val f = File(dir(ctx), "rooms.json")
        if (!f.exists()) return emptyList()
        val arr = JSONArray(f.readText(Charsets.UTF_8))
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            ChatRoom(
                id = o.optString("id"),
                title = o.optString("title"),
                subtitle = o.optString("subtitle"),
                type = o.optString("type", "chat"),
                count = o.optInt("count", 0),
                lastMessage = o.optString("lastMessage"),
                lastTime = o.optString("lastTime")
            )
        }
    }.getOrDefault(emptyList())

    fun saveMessages(ctx: Context, roomId: String, messages: List<ChatMessage>) {
        runCatching {
            val arr = JSONArray()
            messages.takeLast(MAX_MESSAGES_PER_ROOM).forEach { m ->
                arr.put(
                    JSONObject()
                        .put("id", m.id)
                        .put("room", m.room)
                        .put("senderId", m.senderId)
                        .put("senderName", m.senderName)
                        .put("text", m.text)
                        .put("createdAt", m.createdAt)
                        .put("isMine", m.isMine)
                )
            }
            File(dir(ctx), "room_${safeName(roomId)}.json").writeText(arr.toString(), Charsets.UTF_8)
        }
    }

    fun loadMessages(ctx: Context, roomId: String): List<ChatMessage> = runCatching {
        val f = File(dir(ctx), "room_${safeName(roomId)}.json")
        if (!f.exists()) return emptyList()
        val arr = JSONArray(f.readText(Charsets.UTF_8))
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            ChatMessage(
                id = o.optString("id"),
                room = o.optString("room", roomId),
                senderId = o.optString("senderId"),
                senderName = o.optString("senderName"),
                text = o.optString("text"),
                createdAt = o.optString("createdAt"),
                isMine = o.optBoolean("isMine", false)
            )
        }
    }.getOrDefault(emptyList())

    fun clearAll(ctx: Context) {
        runCatching { dir(ctx).listFiles()?.forEach { it.delete() } }
    }
}
