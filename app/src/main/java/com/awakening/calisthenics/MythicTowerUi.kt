package com.awakening.calisthenics

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

private val TowerPanel = Color(0xFF111B31)
private val TowerMuted = Color(0xFF9AAAC5)

@Composable
internal fun MythicTowerDialog(
    progress: String,
    divineSeals: String,
    onDismiss: () -> Unit,
    onEnter: (String, Int) -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.94f).fillMaxHeight(0.88f),
            shape = RoundedCornerShape(22.dp),
            color = Color(0xFF0D121D),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF8F7048))
        ) {
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("LES TOURS MYTHIQUES", color = Color(0xFFE2C18A), fontSize = 18.sp, fontWeight = FontWeight.Black)
                        Text("12 panthéons • 144 divinités • accès libre", color = TowerMuted, fontSize = 10.sp)
                        Text("SCEAUX DIVINS : ${divineSealIds(divineSeals).size} / 12 • BONUS PASSIFS ACTIFS", color = Color(0xFFD8B6FF), fontSize = 9.sp, fontWeight = FontWeight.Black)
                    }
                    TextButton(onClick = onDismiss) { Text("FERMER", color = Color(0xFFD5B47D), fontSize = 10.sp) }
                }
                Text("Choisis une mythologie, puis le dieu ou la déesse de l'étage que tu souhaites défier. Aucun niveau minimum n'est requis.", color = Color(0xFFD0D2D8), fontSize = 11.sp)
                mythicTowers.forEach { tower ->
                    val towerAccent = when (tower.theme) {
                        "classical" -> Color(0xFFFFC56E)
                        "egypt" -> Color(0xFFE7B85C)
                        "nordic" -> Color(0xFF8CC9F0)
                        "east_asian" -> Color(0xFFEF8D83)
                        "celtic" -> Color(0xFF8CCB91)
                        "gothic" -> Color(0xFFB49AE8)
                        "indian" -> Color(0xFFE9A0C2)
                        "ancient_east" -> Color(0xFFD5A66F)
                        "mesoamerican" -> Color(0xFFE0C46C)
                        "african" -> Color(0xFFD99A68)
                        "tropical" -> Color(0xFF6FD4CF)
                        else -> Color(0xFFC5B38D)
                    }
                    Card(
                        modifier = Modifier.fillMaxWidth().border(1.dp, towerAccent.copy(alpha = 0.42f), RoundedCornerShape(18.dp)),
                        colors = CardDefaults.cardColors(containerColor = towerAccent.copy(alpha = 0.075f)),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            val cleared = towerClearedFloors(progress, tower.id)
                            Box(
                                Modifier.fillMaxWidth().background(
                                    Brush.linearGradient(listOf(towerAccent.copy(alpha = 0.22f), Color(0xFF111827), towerAccent.copy(alpha = 0.08f))),
                                    RoundedCornerShape(14.dp)
                                ).padding(horizontal = 13.dp, vertical = 13.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        Modifier.size(58.dp).background(towerAccent.copy(alpha = 0.15f), RoundedCornerShape(17.dp))
                                            .border(1.dp, towerAccent.copy(alpha = 0.48f), RoundedCornerShape(17.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(tower.symbol, fontSize = 31.sp)
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(tower.culture.uppercase(), color = towerAccent, fontSize = 8.sp, fontWeight = FontWeight.Black, letterSpacing = 1.1.sp)
                                        Text(tower.name, color = Color(0xFFF2E5CF), fontSize = 14.sp, fontWeight = FontWeight.Black)
                                        Text("12 DIVINITÉS • 12 ÉPREUVES", color = TowerMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("$cleared / 12", color = if (cleared == 12) Color(0xFFB8DDAA) else towerAccent, fontSize = 14.sp, fontWeight = FontWeight.Black)
                                        Text(if (cleared == 12) "CONQUIS" else "PROGRESSION", color = TowerMuted, fontSize = 7.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            LinearProgressIndicator(
                                progress = { cleared / 12f },
                                modifier = Modifier.fillMaxWidth().height(6.dp),
                                color = towerAccent,
                                trackColor = Color(0xFF303A49)
                            )
                            if (tower.id in divineSealIds(divineSeals)) {
                                Text("✦ SCEAU OBTENU • ${divineSealPassive(tower.id)}", color = towerAccent, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            } else {
                                Text("Sceau verrouillé • vaincre la divinité du 12e étage", color = TowerMuted, fontSize = 8.sp)
                            }
                            if (towerClearedFloors(progress, tower.id) == 12) {
                                Text("✦ PANTHÉON MAÎTRISÉ • RÉCOMPENSE DE 500 XP DÉJÀ OBTENUE", color = Color(0xFFB8DDAA), fontSize = 8.sp, fontWeight = FontWeight.Black)
                            } else {
                                Text("Premier succès par étage : +60 XP • conquête des 12 étages : +500 XP", color = TowerMuted, fontSize = 8.sp)
                            }
                            Row(
                                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                tower.deities.forEachIndexed { index, deity ->
                                    val floor = index + 1
                                    val wins = towerWins(progress, tower.id, floor)
                                    OutlinedButton(
                                        onClick = { onEnter(tower.id, floor) },
                                        modifier = Modifier.width(116.dp).height(126.dp),
                                        contentPadding = PaddingValues(horizontal = 7.dp, vertical = 8.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = towerAccent.copy(alpha = if (wins > 0) 0.13f else 0.055f),
                                            contentColor = if (wins > 0) Color(0xFFB8DDAA) else Color(0xFFE0D5C4)
                                        ),
                                        border = androidx.compose.foundation.BorderStroke(
                                            1.dp,
                                            if (wins > 0) Color(0xFF83B77A) else towerAccent.copy(alpha = 0.42f)
                                        ),
                                        shape = RoundedCornerShape(15.dp)
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text("ÉTAGE $floor", color = towerAccent, fontSize = 7.sp, fontWeight = FontWeight.Black, letterSpacing = 0.8.sp)
                                            Box(
                                                Modifier.size(43.dp)
                                                    .background(towerAccent.copy(alpha = 0.14f), CircleShape)
                                                    .border(1.dp, towerAccent.copy(alpha = 0.48f), CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(deity.third, fontSize = 23.sp)
                                            }
                                            Text(deity.first, fontSize = 10.sp, fontWeight = FontWeight.Black, maxLines = 1)
                                            Text(if (wins > 0) "✓ $wins VICTOIRE(S)" else "DÉFI LIBRE", color = if (wins > 0) Color(0xFFB8DDAA) else TowerMuted, fontSize = 7.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
