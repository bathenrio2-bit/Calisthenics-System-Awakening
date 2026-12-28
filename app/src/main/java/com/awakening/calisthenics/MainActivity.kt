package com.awakening.calisthenics

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences(AWAKENING_PREFERENCES_NAME, MODE_PRIVATE)
        setContent {
            AwakeningAppContent(prefs)
        }
    }
}
