package com.awakening.calisthenics

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun AwakeningPageHeader(selectedTab: Int) {
    val pageTitle = when (selectedTab) {
        0 -> "LE SANCTUAIRE"
        1 -> "LA VOIE DE L'EFFORT"
        2 -> "L'ARSENAL DES ÉVEILLÉS"
        3 -> "LES TOURS MYTHIQUES"
        else -> "L'HÉRITAGE"
    }
    val pageSubtitle = when (selectedTab) {
        0 -> "Ton aventure prend forme ici."
        1 -> "Chaque répétition forge ta progression."
        2 -> "Affûte ton corps et équipe tes reliques."
        3 -> "Affronte les épreuves et grave ta légende."
        else -> "Tes exploits deviennent ton histoire."
    }
    val pageGlyph = when (selectedTab) {
        0 -> "⌂"
        1 -> "⚒"
        2 -> "✦"
        3 -> "♜"
        else -> "♛"
    }
    val pageTint = when (selectedTab) {
        0 -> Color(0xFF8FD6E8)
        1 -> Color(0xFFFFB45C)
        2 -> Color(0xFFB88CFF)
        3 -> Color(0xFF68D6C7)
        else -> Color(0xFFD8BC86)
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            Modifier.fillMaxWidth().background(
                Brush.linearGradient(
                    listOf(Color(0xFF17243A), Color(0xFF101522), pageTint.copy(alpha = 0.16f))
                )
            ).border(1.dp, pageTint.copy(alpha = 0.38f), RoundedCornerShape(22.dp))
                .padding(horizontal = 18.dp, vertical = 17.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(
                    Modifier.size(48.dp).background(pageTint.copy(alpha = 0.13f), RoundedCornerShape(15.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(pageGlyph, color = pageTint, fontSize = 25.sp, fontWeight = FontWeight.Black)
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(pageTitle, color = pageTint, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
                    Text(pageSubtitle, color = Color(0xFFD2D8E2), fontSize = 12.sp)
                }
                Text("0${selectedTab + 1}", color = pageTint.copy(alpha = 0.8f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
