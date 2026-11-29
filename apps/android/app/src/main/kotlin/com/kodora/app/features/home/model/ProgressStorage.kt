package com.kodora.app.features.home.model

import android.content.Context
import com.kodora.app.features.auth.model.TargetLanguage
import org.json.JSONArray
import org.json.JSONObject

/**
 * Registro persistido com o progresso do usuário em todas as linguagens, XP, sequência e dias ativos.
 */
data class UserProgressRecord(
    val completedByLanguage: Map<TargetLanguage, Set<String>>,
    val totalXp: Int,
    val streakDays: Int,
    val activeWeekDays: Set<Int>,
)

interface ProgressStorage {
    fun loadProgress(userId: String): UserProgressRecord?
    fun saveProgress(userId: String, progress: UserProgressRecord)
}

/**
 * Implementação em memória para testes unitários e sessões sem persistência em disco.
 */
class InMemoryProgressStorage : ProgressStorage {
    private val records = mutableMapOf<String, UserProgressRecord>()

    override fun loadProgress(userId: String): UserProgressRecord? {
        val stored = records[userId] ?: return null
        return UserProgressRecord(
            completedByLanguage = stored.completedByLanguage.mapValues { (_, ids) -> ids.toSet() },
            totalXp = stored.totalXp,
            streakDays = stored.streakDays,
            activeWeekDays = stored.activeWeekDays.toSet(),
        )
    }

    override fun saveProgress(userId: String, progress: UserProgressRecord) {
        records[userId] = UserProgressRecord(
            completedByLanguage = progress.completedByLanguage.mapValues { (_, ids) -> ids.toSet() },
            totalXp = progress.totalXp,
            streakDays = progress.streakDays,
            activeWeekDays = progress.activeWeekDays.toSet(),
        )
    }
}

/**
 * Persiste o progresso de cada aluno em SharedPreferences usando JSON indexado por userId.
 */
class SharedPreferencesProgressStorage(context: Context) : ProgressStorage {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun loadProgress(userId: String): UserProgressRecord? {
        val raw = prefs.getString(keyFor(userId), null) ?: return null
        return runCatching {
            val root = JSONObject(raw)
            val totalXp = root.optInt("totalXp", 0).coerceAtLeast(0)
            val streakDays = root.optInt("streakDays", 1).coerceAtLeast(1)

            val weekDaysArray = root.optJSONArray("activeWeekDays")
            val activeWeekDays = buildSet {
                if (weekDaysArray != null) {
                    for (index in 0 until weekDaysArray.length()) {
                        if (weekDaysArray.isNull(index)) continue
                        val day = weekDaysArray.optInt(index, -1)
                        if (day in 0..6) add(day)
                    }
                }
            }

            val completedObj = root.optJSONObject("completedByLanguage")
            val completedByLanguage = buildMap<TargetLanguage, Set<String>> {
                if (completedObj != null) {
                    val keys = completedObj.keys()
                    while (keys.hasNext()) {
                        val langName = keys.next()
                        val language = TargetLanguage.entries.firstOrNull { it.name == langName }
                            ?: continue
                        val idsArray = completedObj.optJSONArray(langName) ?: continue
                        val ids = buildSet {
                            for (index in 0 until idsArray.length()) {
                                if (idsArray.isNull(index)) continue
                                val id = idsArray.optString(index, "").trim()
                                if (id.isNotEmpty()) add(id)
                            }
                        }
                        put(language, ids)
                    }
                }
            }

            UserProgressRecord(
                completedByLanguage = completedByLanguage,
                totalXp = totalXp,
                streakDays = streakDays,
                activeWeekDays = activeWeekDays,
            )
        }.getOrNull()
    }

    override fun saveProgress(userId: String, progress: UserProgressRecord) {
        val completedObj = JSONObject()
        progress.completedByLanguage.forEach { (language, ids) ->
            val idsArray = JSONArray()
            ids.forEach { idsArray.put(it) }
            completedObj.put(language.name, idsArray)
        }

        val weekDaysArray = JSONArray()
        progress.activeWeekDays
            .filter { it in 0..6 }
            .sorted()
            .forEach { weekDaysArray.put(it) }

        val root = JSONObject()
            .put("totalXp", progress.totalXp)
            .put("streakDays", progress.streakDays)
            .put("activeWeekDays", weekDaysArray)
            .put("completedByLanguage", completedObj)

        prefs.edit().putString(keyFor(userId), root.toString()).apply()
    }

    private fun keyFor(userId: String): String = "$KEY_PREFIX$userId"

    private companion object {
        const val PREFS_NAME = "kodora_progress_prefs"
        const val KEY_PREFIX = "progress_"
    }
}
