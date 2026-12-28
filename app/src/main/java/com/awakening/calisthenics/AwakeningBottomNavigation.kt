package com.awakening.calisthenics

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp

@Composable
internal fun AwakeningBottomNavigation(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    onOpenBestiary: () -> Unit
) {
    Box {
        NavigationBar(
            modifier = Modifier.align(Alignment.BottomCenter),
            containerColor = Color(0xFF0D1526),
            contentColor = Color.White
        ) {
            val destinations = listOf(
                Triple("Sanctuaire", "⌂", 0),
                Triple("Entraîner", "⚒", 1),
                Triple("Arsenal", "✦", 2),
                Triple("Tours", "♜", 3),
                Triple("Héritage", "♛", 4),
                Triple("Bestiaire", "☼", 5)
            )
            destinations.forEach { destination ->
                NavigationBarItem(
                    selected = selectedTab == destination.third,
                    onClick = {
                        if (destination.third == 5) onOpenBestiary()
                        else onTabSelected(destination.third)
                    },
                    icon = { Text(destination.second, fontSize = 17.sp) },
                    label = { Text(destination.first, fontSize = 9.sp, maxLines = 1) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF8FD6E8),
                        selectedTextColor = Color(0xFF8FD6E8),
                        indicatorColor = Color(0xFF20344F),
                        unselectedIconColor = Color(0xFF9AAAC5),
                        unselectedTextColor = Color(0xFF9AAAC5)
                    )
                )
            }
        }
    }
}
