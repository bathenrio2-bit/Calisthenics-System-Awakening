package com.awakening.calisthenics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun AwakeningClassSelectionScreen(
    onClassSelected: (String) -> Unit
) {
    Box(
        Modifier.fillMaxSize().background(Color(0xFF08090D)).padding(22.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("CHOISIS TA CLASSE", color = Color(0xFFD5B47D), fontSize = 25.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
            Text("Ton choix façonnera ton style de combat.", color = Color(0xFFB7B0A5), fontSize = 12.sp)
            val classChoices = listOf(
                Triple("Mage", "✦", "Maîtrise arcanique • portée et puissance magique"),
                Triple("Guerrier", "⚔", "Force brute • dégâts élevés et équilibre"),
                Triple("Chevalier de la mort", "☠", "Magie sombre • résistance et vol de vie"),
                Triple("Voleur", "◆", "Agilité • esquives rapides et coups critiques")
            )
            classChoices.forEach { choice ->
                Card(
                    Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF151B29)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(choice.second + "  " + choice.first.uppercase(), color = Color(0xFFE5C58F), fontSize = 16.sp, fontWeight = FontWeight.Black)
                        Text(choice.third, color = Color(0xFFB7B0A5), fontSize = 11.sp)
                        Button(onClick = { onClassSelected(choice.first) }, modifier = Modifier.fillMaxWidth()) {
                            Text("CHOISIR " + choice.first.uppercase())
                        }
                    }
                }
            }
            Text("Ce choix est conservé sur ton appareil.", color = Color(0xFF858B96), fontSize = 10.sp)
        }
    }
}
