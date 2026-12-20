package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import com.example.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.nawashefDataStore: DataStore<Preferences> by preferencesDataStore(name = "nawashef_settings")

data class LocalAppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val language: AppLanguage = AppLanguage.ARABIC,
    val reducedMotion: Boolean = false
)

data class OnboardingDraft(
    val step: Int = 0,
    val detailedGoal: String = "",
    val nutritionGoal: String = "EAT_HEALTHY",
    val dietaryStyle: String = "BALANCED",
    val allergies: List<String> = emptyList(),
    val noKnownAllergies: Boolean = false,
    val favoriteFoods: List<String> = emptyList(),
    val dislikedFoods: List<String> = emptyList(),
    val preferredCuisines: List<String> = emptyList(),
    val activityLevel: String = "MODERATE",
    val age: String = "",
    val heightCm: String = "",
    val weightKg: String = "",
    val gender: String = "UNSPECIFIED",
    val conditionsText: String = "",
    val allowHealthDataInAi: Boolean = false
)

class UserPreferencesStore(private val context: Context) {
    private val themeKey = stringPreferencesKey("theme_mode")
    private val languageKey = stringPreferencesKey("app_language")
    private val reducedMotionKey = booleanPreferencesKey("reduced_motion")
    private val recentSearchesKey = stringPreferencesKey("recent_searches_json")

    private fun draftKey(uid: String) = stringPreferencesKey("onboarding_draft_${uid.take(64)}")
    private fun onboardingCompletedKey(uid: String) = booleanPreferencesKey("onboarding_completed_${uid.take(64)}")

    val settingsFlow: Flow<LocalAppSettings> = context.nawashefDataStore.data.map { prefs ->
        val theme = ThemeMode.entries.firstOrNull { it.name == prefs[themeKey] } ?: ThemeMode.SYSTEM
        val lang = AppLanguage.entries.firstOrNull { it.name == prefs[languageKey] } ?: AppLanguage.ARABIC
        val reduced = prefs[reducedMotionKey] ?: false
        LocalAppSettings(themeMode = theme, language = lang, reducedMotion = reduced)
    }

    val recentSearchesFlow: Flow<List<String>> = context.nawashefDataStore.data.map { prefs ->
        val raw = prefs[recentSearchesKey] ?: return@map emptyList()
        try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { idx ->
                arr.optString(idx).trim().takeIf { it.isNotBlank() }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun addRecentSearch(query: String) {
        val clean = query.trim().take(80)
        if (clean.length < 2) return
        context.nawashefDataStore.edit { prefs ->
            val current = try {
                val arr = JSONArray(prefs[recentSearchesKey] ?: "[]")
                (0 until arr.length()).mapNotNull { arr.optString(it).trim().takeIf { s -> s.isNotBlank() } }
            } catch (_: Exception) {
                emptyList()
            }
            val updated = listOf(clean) + current.filterNot { it.equals(clean, ignoreCase = true) }
            prefs[recentSearchesKey] = JSONArray(updated.take(10)).toString()
        }
    }

    suspend fun removeRecentSearch(query: String) {
        context.nawashefDataStore.edit { prefs ->
            val current = try {
                val arr = JSONArray(prefs[recentSearchesKey] ?: "[]")
                (0 until arr.length()).mapNotNull { arr.optString(it).trim().takeIf { s -> s.isNotBlank() } }
            } catch (_: Exception) {
                emptyList()
            }
            val updated = current.filterNot { it.equals(query.trim(), ignoreCase = true) }
            prefs[recentSearchesKey] = JSONArray(updated).toString()
        }
    }

    suspend fun clearRecentSearches() {
        context.nawashefDataStore.edit { prefs ->
            prefs.remove(recentSearchesKey)
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.nawashefDataStore.edit { prefs ->
            prefs[themeKey] = mode.name
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.nawashefDataStore.edit { prefs ->
            prefs[languageKey] = language.name
        }
    }

    suspend fun setReducedMotion(enabled: Boolean) {
        context.nawashefDataStore.edit { prefs ->
            prefs[reducedMotionKey] = enabled
        }
    }

    suspend fun loadOnboardingDraft(uid: String): OnboardingDraft? {
        if (uid.isBlank()) return null
        val raw = context.nawashefDataStore.data.first()[draftKey(uid)] ?: return null
        return try {
            val obj = JSONObject(raw)
            fun jsonList(name: String): List<String> {
                val arr = obj.optJSONArray(name) ?: return emptyList()
                return (0 until arr.length()).mapNotNull { i ->
                    arr.optString(i).takeIf { it.isNotBlank() }
                }
            }
            OnboardingDraft(
                step = obj.optInt("step", 0).coerceIn(0, 7),
                detailedGoal = obj.optString("detailedGoal", ""),
                nutritionGoal = obj.optString("nutritionGoal", "EAT_HEALTHY"),
                dietaryStyle = obj.optString("dietaryStyle", "BALANCED"),
                allergies = jsonList("allergies"),
                noKnownAllergies = obj.optBoolean("noKnownAllergies", false),
                favoriteFoods = jsonList("favoriteFoods"),
                dislikedFoods = jsonList("dislikedFoods"),
                preferredCuisines = jsonList("preferredCuisines"),
                activityLevel = obj.optString("activityLevel", "MODERATE"),
                age = obj.optString("age", ""),
                heightCm = obj.optString("heightCm", ""),
                weightKg = obj.optString("weightKg", ""),
                gender = obj.optString("gender", "UNSPECIFIED"),
                conditionsText = obj.optString("conditionsText", ""),
                allowHealthDataInAi = obj.optBoolean("allowHealthDataInAi", false)
            )
        } catch (_: Exception) {
            null
        }
    }

    suspend fun saveOnboardingDraft(uid: String, draft: OnboardingDraft) {
        if (uid.isBlank()) return
        val obj = JSONObject().apply {
            put("step", draft.step)
            put("detailedGoal", draft.detailedGoal)
            put("nutritionGoal", draft.nutritionGoal)
            put("dietaryStyle", draft.dietaryStyle)
            put("allergies", JSONArray(draft.allergies))
            put("noKnownAllergies", draft.noKnownAllergies)
            put("favoriteFoods", JSONArray(draft.favoriteFoods))
            put("dislikedFoods", JSONArray(draft.dislikedFoods))
            put("preferredCuisines", JSONArray(draft.preferredCuisines))
            put("activityLevel", draft.activityLevel)
            put("age", draft.age)
            put("heightCm", draft.heightCm)
            put("weightKg", draft.weightKg)
            put("gender", draft.gender)
            put("conditionsText", draft.conditionsText)
            put("allowHealthDataInAi", draft.allowHealthDataInAi)
        }
        context.nawashefDataStore.edit { prefs ->
            prefs[draftKey(uid)] = obj.toString()
        }
    }

    suspend fun clearOnboardingDraft(uid: String) {
        if (uid.isBlank()) return
        context.nawashefDataStore.edit { prefs ->
            prefs.remove(draftKey(uid))
        }
    }

    private fun completedSnapshotKey(uid: String) = stringPreferencesKey("completed_prefs_snapshot_${uid.take(64)}")

    suspend fun saveCompletedPreferencesSnapshot(uid: String, draft: OnboardingDraft) {
        if (uid.isBlank()) return
        val obj = JSONObject().apply {
            put("detailedGoal", draft.detailedGoal)
            put("nutritionGoal", draft.nutritionGoal)
            put("dietaryStyle", draft.dietaryStyle)
            put("allergies", JSONArray(draft.allergies))
            put("noKnownAllergies", draft.noKnownAllergies)
            put("favoriteFoods", JSONArray(draft.favoriteFoods))
            put("dislikedFoods", JSONArray(draft.dislikedFoods))
            put("preferredCuisines", JSONArray(draft.preferredCuisines))
            put("activityLevel", draft.activityLevel)
            put("age", draft.age)
            put("heightCm", draft.heightCm)
            put("weightKg", draft.weightKg)
            put("gender", draft.gender)
            put("conditionsText", draft.conditionsText)
            put("allowHealthDataInAi", draft.allowHealthDataInAi)
        }
        context.nawashefDataStore.edit { prefs ->
            prefs[completedSnapshotKey(uid)] = obj.toString()
        }
    }

    suspend fun loadCompletedPreferencesSnapshot(uid: String): OnboardingDraft? {
        if (uid.isBlank()) return null
        val raw = context.nawashefDataStore.data.first()[completedSnapshotKey(uid)] ?: return null
        return try {
            val obj = JSONObject(raw)
            fun jsonList(name: String): List<String> {
                val arr = obj.optJSONArray(name) ?: return emptyList()
                return (0 until arr.length()).mapNotNull { i ->
                    arr.optString(i).takeIf { it.isNotBlank() }
                }
            }
            OnboardingDraft(
                step = 7,
                detailedGoal = obj.optString("detailedGoal", ""),
                nutritionGoal = obj.optString("nutritionGoal", "EAT_HEALTHY"),
                dietaryStyle = obj.optString("dietaryStyle", "BALANCED"),
                allergies = jsonList("allergies"),
                noKnownAllergies = obj.optBoolean("noKnownAllergies", false),
                favoriteFoods = jsonList("favoriteFoods"),
                dislikedFoods = jsonList("dislikedFoods"),
                preferredCuisines = jsonList("preferredCuisines"),
                activityLevel = obj.optString("activityLevel", "MODERATE"),
                age = obj.optString("age", ""),
                heightCm = obj.optString("heightCm", ""),
                weightKg = obj.optString("weightKg", ""),
                gender = obj.optString("gender", "UNSPECIFIED"),
                conditionsText = obj.optString("conditionsText", ""),
                allowHealthDataInAi = obj.optBoolean("allowHealthDataInAi", false)
            )
        } catch (_: Exception) {
            null
        }
    }

    suspend fun clearCompletedPreferencesSnapshot(uid: String) {
        if (uid.isBlank()) return
        context.nawashefDataStore.edit { prefs ->
            prefs.remove(completedSnapshotKey(uid))
        }
    }

    fun isOnboardingCompletedFlow(uid: String): Flow<Boolean> =
        context.nawashefDataStore.data.map { prefs ->
            if (uid.isBlank()) false else prefs[onboardingCompletedKey(uid)] ?: false
        }

    suspend fun setOnboardingCompleted(uid: String, completed: Boolean) {
        if (uid.isBlank()) return
        context.nawashefDataStore.edit { prefs ->
            prefs[onboardingCompletedKey(uid)] = completed
        }
    }
}

