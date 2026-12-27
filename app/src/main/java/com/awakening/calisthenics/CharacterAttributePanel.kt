package com.awakening.calisthenics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight

@Composable
internal fun CharacterAttributePanel(
    level: Int,
    strength: Int,
    endurance: Int,
    agility: Int,
    onAllocate: (CharacterAttribute) -> Unit
) {
    val earned = earnedAttributePoints(level)
    val spent = strength + endurance + agility
    val remaining = (earned - spent).coerceAtLeast(0)
    val accent = Color(0xFFB88CFF)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF151B2B))
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("ATTRIBUTS DU HÉROS", color = accent, fontSize = 12.sp, fontWeight = FontWeight.Black)
                    Text("Personnalise ton style de combat", color = Color(0xFFB7C2D4), fontSize = 10.sp)
                }
                Text("$remaining POINTS", color = if (remaining > 0) Color(0xFFFFD166) else Color(0xFF9AAAC5), fontSize = 10.sp, fontWeight = FontWeight.Black)
            }
            Text("NIVEAU $level • $spent / $earned points dépensés", color = Color(0xFFD8C9F0), fontSize = 9.sp, fontWeight = FontWeight.Bold)
            AttributeRow("FORCE", "+0,75 % de dégâts par point (20 max)", strength, remaining > 0 && strength < 20) { onAllocate(CharacterAttribute.STRENGTH) }
            AttributeRow("ENDURANCE", "+3 PV maximum par point (20 max)", endurance, remaining > 0 && endurance < 20) { onAllocate(CharacterAttribute.ENDURANCE) }
            AttributeRow("AGILITÉ", "+0,005 m d'esquive par point (20 max)", agility, remaining > 0 && agility < 20) { onAllocate(CharacterAttribute.AGILITY) }
            Text("Deux points sont gagnés à chaque niveau. Tes choix sont sauvegardés automatiquement.", color = Color(0xFF8F9BB0), fontSize = 9.sp)
        }
    }
}

@Composable
private fun AttributeRow(label: String, description: String, value: Int, canAllocate: Boolean, onAllocate: () -> Unit) {
    Row(Modifier.fillMaxWidth().background(Color(0xFF20283A), RoundedCornerShape(12.dp)).padding(11.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text("$label  •  $value", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(description, color = Color(0xFF9EABC0), fontSize = 9.sp)
        }
        TextButton(onClick = onAllocate, enabled = canAllocate) {
            Text("+1", color = if (canAllocate) Color(0xFFB88CFF) else Color(0xFF667085), fontWeight = FontWeight.Black)
        }
    }
}
