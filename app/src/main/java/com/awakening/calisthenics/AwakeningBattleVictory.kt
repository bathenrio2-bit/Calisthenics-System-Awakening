package com.awakening.calisthenics

import android.content.SharedPreferences

internal data class AwakeningBattleVictoryResult(
    val totalXpGained: Int,
    val rewardTitle: String,
    val rewardBody: String,
    val mythicRelics: String,
    val relicMastery: String,
    val bossCodex: String,
    val towerProgress: String,
    val divineSeals: String
)

internal fun processAwakeningBattleVictory(
    prefs: SharedPreferences,
    gainedXp: Int,
    relicName: String,
    bossName: String,
    selectedTowerId: String,
    selectedTowerFloor: Int,
    currentMythicRelics: String,
    equippedRelic: String,
    currentRelicMastery: String,
    currentBossCodex: String,
    currentTowerProgress: String,
    currentDivineSeals: String
): AwakeningBattleVictoryResult {
    var updatedTowerProgress = currentTowerProgress
    var updatedDivineSeals = currentDivineSeals
    var updatedMythicRelics = currentMythicRelics
    var updatedRelicMastery = currentRelicMastery
    var updatedBossCodex = currentBossCodex

    val previousBossWins = if (bossName.isNotBlank()) {
        bossCodexEntries(updatedBossCodex).firstOrNull { it.first == bossName }?.second ?: 0
    } else 0

    var towerBonusXp = 0
    var towerRewardMessage = ""
    if (selectedTowerId.isNotBlank()) {
        val key = "$selectedTowerId:$selectedTowerFloor"
        val previousFloorWins = towerWins(updatedTowerProgress, selectedTowerId, selectedTowerFloor)
        val updated = previousFloorWins + 1
        val entries = updatedTowerProgress.split("|")
            .filter { it.contains("=") && it.substringBefore("=") != key }
        updatedTowerProgress = (entries + "$key=$updated").joinToString("|")
        prefs.edit().putString("tower_progress", updatedTowerProgress).apply()

        if (previousFloorWins == 0) {
            towerBonusXp += 60
            towerRewardMessage = " Premier triomphe à cet étage : +60 XP."
            if (selectedTowerFloor == 12) {
                val towerTitle = mythicTowers.firstOrNull { it.id == selectedTowerId }?.name ?: "Tour mythique"
                val sealEntries = updatedDivineSeals.split("|")
                    .filter { it.isNotBlank() }.toMutableSet()
                if (sealEntries.add(selectedTowerId)) {
                    updatedDivineSeals = sealEntries.joinToString("|")
                    prefs.edit().putString("divine_seals", updatedDivineSeals).apply()
                    towerBonusXp += 150
                    towerRewardMessage += " SCEAU DIVIN OBTENU : $towerTitle (+150 XP)."
                    if (sealEntries.size == mythicTowers.size) {
                        towerBonusXp += 1500
                        towerRewardMessage += " PANTHÉON ABSOLU ! Les 12 sceaux sont réunis : +1500 XP."
                    }
                }
            }
        }

        val clearedBefore = towerClearedFloors(updatedTowerProgress, selectedTowerId)
        if (clearedBefore == 12 && previousFloorWins == 0) {
            towerBonusXp += 500
            towerRewardMessage += " TOUR CONQUISE ! Récompense de panthéon : +500 XP."
        }
    }

    val bountyPercent = bossBountyPercent(previousBossWins)
    val bountyXp = if (bossName.isNotBlank()) gainedXp * bountyPercent / 100 else 0
    val totalBattleXp = gainedXp + bountyXp + towerBonusXp

    if (relicName.isNotBlank() && !updatedMythicRelics.split("|").contains(relicName)) {
        updatedMythicRelics = listOf(updatedMythicRelics, relicName)
            .filter { it.isNotBlank() }.joinToString("|")
        prefs.edit().putString("mythic_relics", updatedMythicRelics).apply()
    }

    val masteryGain = if (relicName.isNotBlank() && equippedRelic.isNotBlank()) 1 else 0
    if (masteryGain > 0) {
        val updatedPoints = relicMasteryPoints(updatedRelicMastery, equippedRelic) + masteryGain
        val entries = updatedRelicMastery.split("|")
            .filter { it.contains("=") && it.substringBefore("=") != equippedRelic }
        updatedRelicMastery = (entries + "$equippedRelic=$updatedPoints").joinToString("|")
        prefs.edit().putString("relic_mastery", updatedRelicMastery).apply()
    }

    if (bossName.isNotBlank()) {
        val entries = bossCodexEntries(updatedBossCodex).toMutableList()
        entries.removeAll { it.first == bossName }
        entries.add(bossName to (previousBossWins + 1))
        updatedBossCodex = entries.joinToString("|") { "${it.first}=${it.second}" }
        prefs.edit().putString("boss_codex", updatedBossCodex).apply()
    }

    val bountyMessage = if (bountyXp > 0) {
        " Contrat de chasse : +$bountyXp XP supplémentaires (prime +$bountyPercent %)."
    } else if (bossName.isNotBlank()) {
        " Contrat de chasse enregistré : prochaine prime débloquée après 3 victoires contre ce boss."
    } else ""

    val rewardBody = if (relicName.isNotBlank()) {
        "Boss vaincu ! Tu as découvert : $relicName. Cette relique mythique est conservée dans ta collection. ${if (masteryGain > 0) "Ta relique équipée gagne 1 point de maîtrise." else "Équipe une relique pour faire progresser son pouvoir lors de tes prochaines victoires contre un boss."}$bountyMessage$towerRewardMessage Ton butin et ton expérience sont sauvegardés."
    } else {
        "Le combat est remporté. Ton équipement et tes pouvoirs continueront d’évoluer avec ton expérience.$bountyMessage$towerRewardMessage"
    }

    return AwakeningBattleVictoryResult(
        totalXpGained = totalBattleXp,
        rewardTitle = "MONSTRE VAINCU",
        rewardBody = rewardBody,
        mythicRelics = updatedMythicRelics,
        relicMastery = updatedRelicMastery,
        bossCodex = updatedBossCodex,
        towerProgress = updatedTowerProgress,
        divineSeals = updatedDivineSeals
    )
}
