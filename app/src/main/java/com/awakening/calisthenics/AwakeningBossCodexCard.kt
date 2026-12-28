package com.awakening.calisthenics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun AwakeningBossCodexCard(bossCodex: String) {
    val codexEntries = bossCodexEntries(bossCodex).sortedByDescending { it.second }
    val totalBossWins = codexEntries.sumOf { it.second }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B202B)),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Text(
                "CODEX DES BOSS • ${codexEntries.size} / 10 ARCHÉTYPES",
                color = Color(0xFFD5B47D),
                fontWeight = FontWeight.Black,
                fontSize = 12.sp,
                letterSpacing = 1.sp
            )
            Text(
                bossCodexTitle(totalBossWins),
                color = Color(0xFFFFD166),
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            )
            Text(
                "$totalBossWins victoire(s) mythique(s) enregistrée(s)",
                color = Muted,
                fontSize = 10.sp
            )
            LinearProgressIndicator(
                progress = { (codexEntries.size / 10f).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(4.dp),
                color = Color(0xFFD5B47D),
                trackColor = Color(0xFF343944)
            )
            codexEntries.forEach { (name, wins) ->
                Column(
                    Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            name,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            "×$wins",
                            color = Color(0xFFFFD166),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            bossMasteryLabel(wins),
                            color = Color(0xFFD5B47D),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            "PRIME +${bossBountyPercent(wins)} % XP",
                            color = Color(0xFF8FD6A8),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        bossMasteryNextMilestone(wins),
                        color = Muted,
                        fontSize = 9.sp
                    )
                    LinearProgressIndicator(
                        progress = { bossMasteryProgress(wins).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(3.dp),
                        color = Color(0xFFD5B47D),
                        trackColor = Color(0xFF343944)
                    )
                }
            }
        }
    }
}
