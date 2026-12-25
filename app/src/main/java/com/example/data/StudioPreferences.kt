package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.studioDataStore by preferencesDataStore(name = "faltu_studio_prefs")

data class UserProfileState(
    val displayName: String = "Studio Creator",
    val artistHandle: String = "@neon_producer",
    val credits: Int = 45,
    val activePlanId: String = SubscriptionPlan.FREE.id,
    val defaultLanguage: String = "Hinglish",
    val audioQuality: String = "44.1 kHz / 16-bit WAV",
    val autoMasterEnabled: Boolean = true,
    val neonGlowEnabled: Boolean = true
)

class StudioPreferences(private val context: Context) {
    private object Keys {
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val ARTIST_HANDLE = stringPreferencesKey("artist_handle")
        val CREDITS = intPreferencesKey("credits")
        val ACTIVE_PLAN = stringPreferencesKey("active_plan")
        val DEFAULT_LANG = stringPreferencesKey("default_language")
        val AUDIO_QUALITY = stringPreferencesKey("audio_quality")
        val AUTO_MASTER = booleanPreferencesKey("auto_master")
        val NEON_GLOW = booleanPreferencesKey("neon_glow")
    }

    val profileFlow: Flow<UserProfileState> = context.studioDataStore.data.map { prefs ->
        UserProfileState(
            displayName = prefs[Keys.DISPLAY_NAME] ?: "Studio Creator",
            artistHandle = prefs[Keys.ARTIST_HANDLE] ?: "@neon_producer",
            credits = prefs[Keys.CREDITS] ?: 45,
            activePlanId = prefs[Keys.ACTIVE_PLAN] ?: SubscriptionPlan.FREE.id,
            defaultLanguage = prefs[Keys.DEFAULT_LANG] ?: "Hinglish",
            audioQuality = prefs[Keys.AUDIO_QUALITY] ?: "44.1 kHz / 16-bit WAV",
            autoMasterEnabled = prefs[Keys.AUTO_MASTER] ?: true,
            neonGlowEnabled = prefs[Keys.NEON_GLOW] ?: true
        )
    }

    suspend fun updateProfile(displayName: String, handle: String, language: String, quality: String) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.DISPLAY_NAME] = displayName.trim().ifBlank { "Studio Creator" }
            prefs[Keys.ARTIST_HANDLE] = handle.trim().ifBlank { "@neon_producer" }
            prefs[Keys.DEFAULT_LANG] = language
            prefs[Keys.AUDIO_QUALITY] = quality
        }
    }

    suspend fun setCredits(newCredits: Int) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.CREDITS] = newCredits.coerceAtLeast(0)
        }
    }

    suspend fun deductCredits(amount: Int): Boolean {
        var success = false
        context.studioDataStore.edit { prefs ->
            val current = prefs[Keys.CREDITS] ?: 45
            if (current >= amount) {
                prefs[Keys.CREDITS] = current - amount
                success = true
            }
        }
        return success
    }

    suspend fun applyPlan(plan: SubscriptionPlan) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.ACTIVE_PLAN] = plan.id
            val current = prefs[Keys.CREDITS] ?: 45
            prefs[Keys.CREDITS] = current + plan.creditsIncluded
        }
    }

    suspend fun setToggles(autoMaster: Boolean, neonGlow: Boolean) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.AUTO_MASTER] = autoMaster
            prefs[Keys.NEON_GLOW] = neonGlow
        }
    }
}
