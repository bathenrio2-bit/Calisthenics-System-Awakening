package com.awakening.calisthenics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun AwakeningSystemFooter(
    cinematicsEnabled: Boolean,
    soundEnabled: Boolean,
    mythicMusicEnabled: Boolean,
    onCinematicsEnabledChange: (Boolean) -> Unit,
    onSoundEnabledChange: (Boolean) -> Unit,
    onMythicMusicEnabledChange: (Boolean) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF101A2D)),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
        ) {
            Row(
                Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Star, null, tint = Blue)
                Spacer(Modifier.padding(end = 12.dp))
                Column {
                    Text(
                        "RÈGLE DU SYSTÈME",
                        color = Blue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    Text(
                        "Les jours de repos prévus et les pauses justifiées pour maladie ou blessure ne doivent pas déclencher de pénalité. La régularité avant l'intensité.",
                        color = Muted,
                        fontSize = 12.sp
                    )
                }
            }
        }
        SettingsCard(
            cinematicsEnabled,
            soundEnabled,
            mythicMusicEnabled,
            onCinematicsEnabledChange,
            onSoundEnabledChange,
            onMythicMusicEnabledChange
        )
        Text(
            "AWAKENING • Un jour à la fois.",
            color = Muted,
            fontSize = 10.sp,
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        )
    }
}
