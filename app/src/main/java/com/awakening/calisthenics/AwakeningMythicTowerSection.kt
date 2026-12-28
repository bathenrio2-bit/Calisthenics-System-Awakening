package com.awakening.calisthenics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun AwakeningMythicTowerSection(
    onOpenTowers: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF171D2C)),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(18.dp)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Text(
                "LES TOURS MYTHIQUES",
                color = Color(0xFFD5B47D),
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.3.sp
            )
            Text(
                "12 mythologies • 12 divinités par tour • 144 défis",
                color = Muted,
                fontSize = 11.sp
            )
            Text(
                "Toutes les tours sont ouvertes dès maintenant, sans condition de niveau. Choisis librement une divinité à affronter.",
                color = Color(0xFFE0D6C7),
                fontSize = 12.sp
            )
            FilledTonalButton(
                onClick = onOpenTowers,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = Color(0xFF3B2C26),
                    contentColor = Color(0xFFE7C58F)
                )
            ) {
                Text("EXPLORER LES 12 TOURS", fontWeight = FontWeight.Black)
            }
        }
    }
}
