package com.awakening.calisthenics

import androidx.compose.runtime.Composable

@Composable
internal fun AwakeningPerformanceDialogs(
    showHistory: Boolean,
    showEntry: Boolean,
    history: String,
    onDismissHistory: () -> Unit,
    onDismissEntry: () -> Unit,
    onSave: (Int, Int, Int, Int) -> Unit
) {
    if (showHistory) {
        PerformanceHistoryDialog(
            history = history,
            onDismiss = onDismissHistory
        )
    }
    if (showEntry) {
        PerformanceEntryDialog(
            onDismiss = onDismissEntry,
            onSave = onSave
        )
    }
}
