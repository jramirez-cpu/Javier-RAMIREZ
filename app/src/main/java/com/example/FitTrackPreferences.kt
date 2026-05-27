package com.example

import android.content.Context
import android.content.SharedPreferences
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

class FitTrackPreferences(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("ft_preferences", Context.MODE_PRIVATE)
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    // Adapters
    private val profileAdapter = moshi.adapter(UserProfile::class.java)
    private val rpStateAdapter = moshi.adapter(RPGUpgradeState::class.java)
    private val mealListAdapter = moshi.adapter<List<MealItem>>(Types.newParameterizedType(List::class.java, MealItem::class.java))
    private val logListAdapter = moshi.adapter<List<WorkoutSession>>(Types.newParameterizedType(List::class.java, WorkoutSession::class.java))
    private val weightListAdapter = moshi.adapter<List<WeightRecord>>(Types.newParameterizedType(List::class.java, WeightRecord::class.java))
    private val muscleMapAdapter = moshi.adapter<Map<String, Int>>(Types.newParameterizedType(Map::class.java, String::class.java, Int::class.javaObjectType))

    // Profile (ft-profile)
    fun getProfile(): UserProfile {
        val json = prefs.getString("ft_profile", null) ?: return UserProfile()
        return try {
            profileAdapter.fromJson(json) ?: UserProfile()
        } catch (e: Exception) {
            UserProfile()
        }
    }

    fun saveProfile(profile: UserProfile) {
        try {
            val json = profileAdapter.toJson(profile)
            prefs.edit().putString("ft_profile", json).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // RPG XP and Level (ft-xp)
    fun getRpgState(): RPGUpgradeState {
        val totalXp = prefs.getInt("ft_xp_total", 0)
        val currentLevel = prefs.getInt("ft_xp_level", 1)
        val activeOutfitId = prefs.getString("ft_active_outfit", "ov_basic_shirt") ?: "ov_basic_shirt"
        return RPGUpgradeState(totalXp, currentLevel, activeOutfitId)
    }

    fun saveRpgState(state: RPGUpgradeState) {
        prefs.edit()
            .putInt("ft_xp_total", state.totalXp)
            .putInt("ft_xp_level", state.currentLevel)
            .putString("ft_active_outfit", state.activeOutfitId)
            .apply()
    }

    // Workout Logs (ft-logs)
    fun getWorkoutLogs(): List<WorkoutSession> {
        val json = prefs.getString("ft_logs", null) ?: return emptyList()
        return try {
            logListAdapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveWorkoutLogs(logs: List<WorkoutSession>) {
        try {
            val json = logListAdapter.toJson(logs)
            prefs.edit().putString("ft_logs", json).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Muscle Volume (ft_muscle_series)
    // Map of muscle groups to accumulated series done
    fun getMuscleVolumes(): Map<String, Int> {
        val json = prefs.getString("ft_muscle_series", null) ?: return emptyMap()
        return try {
            muscleMapAdapter.fromJson(json) ?: emptyMap()
        } catch (e: Exception) {
            emptyMap()
        }
    }

    fun saveMuscleVolumes(volumes: Map<String, Int>) {
        try {
            val json = muscleMapAdapter.toJson(volumes)
            prefs.edit().putString("ft_muscle_series", json).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Meallist per date (ft-meals-{DATE})
    fun getMealsForDate(dateString: String): List<MealItem> {
        val json = prefs.getString("ft_meals_$dateString", null) ?: return emptyList()
        return try {
            mealListAdapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveMealsForDate(dateString: String, meals: List<MealItem>) {
        try {
            val json = mealListAdapter.toJson(meals)
            prefs.edit().putString("ft_meals_$dateString", json).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Weight logs (ft-wh and current weight ft-bw)
    fun getWeightHistory(): List<WeightRecord> {
        val json = prefs.getString("ft_wh", null) ?: return emptyList()
        return try {
            weightListAdapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveWeightHistory(history: List<WeightRecord>) {
        try {
            val json = weightListAdapter.toJson(history)
            prefs.edit().putString("ft_wh", json).apply()
            
            // Mirror current weight tag
            if (history.isNotEmpty()) {
                val lastWeight = history.last().weightKg
                prefs.edit().putFloat("ft_bw", lastWeight.toFloat()).apply()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Day of Rest Chosen (Settings - ft-rest-day)
    fun getRestDayChoice(): String {
        return prefs.getString("ft_rest_day", "Domingo") ?: "Domingo"
    }

    fun saveRestDayChoice(day: String) {
        prefs.edit().putString("ft_rest_day", day).apply()
    }

    // Cycle State (ft-cycle)
    fun getCycleCompletedDays(): Int {
        return prefs.getInt("ft_cycle_completed_days", 0)
    }

    fun saveCycleCompletedDays(days: Int) {
        prefs.edit().putInt("ft_cycle_completed_days", days).apply()
    }

    // Sound & TTS Toggles
    fun getSoundEnabled(): Boolean {
        return prefs.getBoolean("ft_sound_enabled", true)
    }

    fun saveSoundEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("ft_sound_enabled", enabled).apply()
    }

    fun getTtsEnabled(): Boolean {
        return prefs.getBoolean("ft_tts_enabled", true)
    }

    fun saveTtsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("ft_tts_enabled", enabled).apply()
    }

    // Splash Once A Day Logger
    fun getLastSplashDate(): String {
        return prefs.getString("ft_last_splash", "") ?: ""
    }

    fun saveLastSplashDate(date: String) {
        prefs.edit().putString("ft_last_splash", date).apply()
    }

    // Hydration Intake Logger
    fun getWaterIntake(dateString: String): Int {
        return prefs.getInt("ft_water_$dateString", 0)
    }

    fun saveWaterIntake(dateString: String, ml: Int) {
        prefs.edit().putInt("ft_water_$dateString", ml).apply()
    }

    // Reset All Data
    fun resetAll() {
        prefs.edit().clear().apply()
    }
}
