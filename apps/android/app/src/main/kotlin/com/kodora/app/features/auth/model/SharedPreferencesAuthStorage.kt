package com.kodora.app.features.auth.model

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class SharedPreferencesAuthStorage(context: Context) : AuthStorage {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun getUsers(): List<StoredUser> {
        val raw = prefs.getString(KEY_USERS, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (index in 0 until array.length()) {
                    val obj = array.getJSONObject(index)
                    add(
                        StoredUser(
                            profile = UserProfile(
                                id = obj.getString("id"),
                                name = obj.getString("name"),
                                email = obj.getString("email"),
                                age = obj.getInt("age"),
                                occupation = Occupation.valueOf(obj.getString("occupation")),
                                occupationDetail = obj.optString("occupationDetail").ifBlank { null },
                                discoverySource = DiscoverySource.valueOf(obj.getString("discoverySource")),
                                techArea = TechArea.valueOf(obj.getString("techArea")),
                                targetLanguage = TargetLanguage.valueOf(obj.getString("targetLanguage")),
                                languageLevel = LanguageLevel.valueOf(obj.getString("languageLevel")),
                                learningGoal = LearningGoal.valueOf(obj.getString("learningGoal")),
                                dailyStudyMinutes = obj.getInt("dailyStudyMinutes"),
                            ),
                            password = obj.getString("password"),
                        ),
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    override fun saveUsers(users: List<StoredUser>) {
        val array = JSONArray()
        users.forEach { stored ->
            val p = stored.profile
            val obj = JSONObject()
                .put("id", p.id)
                .put("name", p.name)
                .put("email", p.email)
                .put("password", stored.password)
                .put("age", p.age)
                .put("occupation", p.occupation.name)
                .put("occupationDetail", p.occupationDetail.orEmpty())
                .put("discoverySource", p.discoverySource.name)
                .put("techArea", p.techArea.name)
                .put("targetLanguage", p.targetLanguage.name)
                .put("languageLevel", p.languageLevel.name)
                .put("learningGoal", p.learningGoal.name)
                .put("dailyStudyMinutes", p.dailyStudyMinutes)
            array.put(obj)
        }
        prefs.edit().putString(KEY_USERS, array.toString()).apply()
    }

    override fun getSessionUserId(): String? = prefs.getString(KEY_SESSION_USER_ID, null)

    override fun saveSessionUserId(userId: String?) {
        val editor = prefs.edit()
        if (userId == null) {
            editor.remove(KEY_SESSION_USER_ID)
        } else {
            editor.putString(KEY_SESSION_USER_ID, userId)
        }
        editor.apply()
    }

    private companion object {
        const val PREFS_NAME = "kodora_auth_prefs"
        const val KEY_USERS = "users"
        const val KEY_SESSION_USER_ID = "session_user_id"
    }
}
