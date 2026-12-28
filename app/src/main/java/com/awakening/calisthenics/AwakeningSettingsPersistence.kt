package com.awakening.calisthenics

import android.content.SharedPreferences

internal fun saveAwakeningPlayerClass(prefs: SharedPreferences, playerClass: String) {
    prefs.edit().putString("player_class", playerClass).apply()
}

internal fun saveAwakeningEquippedRelic(prefs: SharedPreferences, relicId: String) {
    prefs.edit().putString("equipped_mythic_relic", relicId).apply()
}

internal fun saveAwakeningCinematicsEnabled(prefs: SharedPreferences, enabled: Boolean) {
    prefs.edit().putBoolean("cinematics_enabled", enabled).apply()
}

internal fun saveAwakeningSoundEnabled(prefs: SharedPreferences, enabled: Boolean) {
    prefs.edit().putBoolean("sound_enabled", enabled).apply()
}

internal fun saveAwakeningMythicMusicEnabled(prefs: SharedPreferences, enabled: Boolean) {
    prefs.edit().putBoolean("mythic_music_enabled", enabled).apply()
}
