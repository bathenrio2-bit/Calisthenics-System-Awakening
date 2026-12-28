package com.awakening.calisthenics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun AwakeningHeritageSection(
    completedSessions: Int,
    totalPushups: Int,
    totalSquats: Int,
    totalPlankSeconds: Int,
    totalMobilityMinutes: Int,
    bossCodex: String,
    cinematicsEnabled: Boolean,
    soundEnabled: Boolean,
    mythicMusicEnabled: Boolean,
    onCinematicsEnabledChange: (Boolean) -> Unit,
    onSoundEnabledChange: (Boolean) -> Unit,
    onMythicMusicEnabledChange: (Boolean) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        val strength = (1 + totalPushups / 10 + totalSquats / 20).coerceAtMost(99)
        val endurance = (1 + totalPlankSeconds / 30).coerceAtMost(99)
        val mobility = (1 + totalMobilityMinutes).coerceAtMost(99)
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF142238)),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(18.dp)
        ) {
            Column(
                Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                Text("CARACTÉRISTIQUES PHYSIQUES", color = Color(0xFF8FD6E8), fontSize = 12.sp, fontWeight = FontWeight.Black, letterSpacing = 1.1.sp)
                Text("$completedSessions séance(s) validée(s) • performances cumulées", color = Color(0xFF9AAAC5), fontSize = 10.sp)
                PhysicalAttributeRow("FORCE", strength, "$totalPushups pompes • $totalSquats squats cumulés")
                PhysicalAttributeRow("ENDURANCE", endurance, "$totalPlankSeconds secondes de gainage cumulées")
                PhysicalAttributeRow("MOBILITÉ", mobility, "$totalMobilityMinutes minutes cumulées")
                Text("Les caractéristiques progressent désormais selon tes répétitions et durées réellement enregistrées.", color = Color(0xFF9BAFC6), fontSize = 10.sp)
            }
        }
        AwakeningPhysicalMilestonesCard(
            totalPushups = totalPushups,
            totalSquats = totalSquats,
            totalPlankSeconds = totalPlankSeconds,
            totalMobilityMinutes = totalMobilityMinutes
        )
        if (bossCodex.isNotBlank()) {
            AwakeningBossCodexCard(bossCodex = bossCodex)
        }
        AwakeningSystemFooter(
            cinematicsEnabled = cinematicsEnabled,
            soundEnabled = soundEnabled,
            mythicMusicEnabled = mythicMusicEnabled,
            onCinematicsEnabledChange = onCinematicsEnabledChange,
            onSoundEnabledChange = onSoundEnabledChange,
            onMythicMusicEnabledChange = onMythicMusicEnabledChange
        )
    }
}
