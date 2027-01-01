package online.uzarticle.edu.data

import android.content.Context
import android.content.SharedPreferences

/**
 * Durable (non-cache) state store for the IELTS Speaking Part 2 Exam Simulator.
 * Stored in private SharedPreferences so active timers, notes, and transcripts
 * survive low-RAM process termination and cache cleanups.
 */
data class SpeakingSimSnapshot(
    val active: Boolean = false,
    val phase: Int = 0, // 0 = idle, 1 = prep (1:00), 2 = speak (2:00), 3 = complete/review
    val endAtMs: Long = 0L,
    val speakStartedAtMs: Long = 0L,
    val speakDurationSec: Int = 0,
    val promptId: String = "",
    val promptTopic: String = "",
    val notes: String = "",
    val transcript: String = "",
    val updatedAtMs: Long = 0L
) {
    fun remainingSeconds(nowMs: Long = System.currentTimeMillis()): Int {
        if (endAtMs <= 0L) return 0
        val diff = endAtMs - nowMs
        return if (diff <= 0L) 0 else ((diff + 999L) / 1000L).toInt()
    }
}

object SpeakingSimStore {
    private const val PREF_NAME = "article_edu_speaking_sim"
    private const val K_ACTIVE = "active"
    private const val K_PHASE = "phase"
    private const val K_END_AT = "end_at_ms"
    private const val K_SPEAK_START = "speak_started_at_ms"
    private const val K_SPEAK_DUR = "speak_duration_sec"
    private const val K_PROMPT_ID = "prompt_id"
    private const val K_PROMPT_TOPIC = "prompt_topic"
    private const val K_NOTES = "notes"
    private const val K_TRANSCRIPT = "transcript"
    private const val K_UPDATED_AT = "updated_at_ms"

    private fun prefs(ctx: Context): SharedPreferences =
        ctx.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun save(ctx: Context, s: SpeakingSimSnapshot) {
        prefs(ctx).edit()
            .putBoolean(K_ACTIVE, s.active)
            .putInt(K_PHASE, s.phase)
            .putLong(K_END_AT, s.endAtMs)
            .putLong(K_SPEAK_START, s.speakStartedAtMs)
            .putInt(K_SPEAK_DUR, s.speakDurationSec)
            .putString(K_PROMPT_ID, s.promptId)
            .putString(K_PROMPT_TOPIC, s.promptTopic)
            .putString(K_NOTES, s.notes)
            .putString(K_TRANSCRIPT, s.transcript)
            .putLong(K_UPDATED_AT, System.currentTimeMillis())
            .apply()
    }

    fun load(ctx: Context): SpeakingSimSnapshot {
        val p = prefs(ctx)
        return SpeakingSimSnapshot(
            active = p.getBoolean(K_ACTIVE, false),
            phase = p.getInt(K_PHASE, 0),
            endAtMs = p.getLong(K_END_AT, 0L),
            speakStartedAtMs = p.getLong(K_SPEAK_START, 0L),
            speakDurationSec = p.getInt(K_SPEAK_DUR, 0),
            promptId = p.getString(K_PROMPT_ID, "").orEmpty(),
            promptTopic = p.getString(K_PROMPT_TOPIC, "").orEmpty(),
            notes = p.getString(K_NOTES, "").orEmpty(),
            transcript = p.getString(K_TRANSCRIPT, "").orEmpty(),
            updatedAtMs = p.getLong(K_UPDATED_AT, 0L)
        )
    }

    fun clear(ctx: Context) {
        prefs(ctx).edit().clear().apply()
    }
}
