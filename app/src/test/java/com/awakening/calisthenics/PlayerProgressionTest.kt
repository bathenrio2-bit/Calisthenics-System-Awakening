package com.awakening.calisthenics

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayerProgressionTest {
    @Test fun negativeXpIsClampedToZero() {
        val progression = playerProgression(-500)
        assertEquals(1, progression.level)
        assertEquals(0, progression.xpIntoLevel)
        assertEquals(0f, progression.progress, 0.0001f)
    }

    @Test fun levelUsesHistoricalFiveHundredXpScale() {
        assertEquals(1, playerProgression(499).level)
        assertEquals(2, playerProgression(500).level)
        assertEquals(3, playerProgression(1000).level)
    }

    @Test fun xpRemainderAndProgressStayWithinCurrentLevel() {
        val progression = playerProgression(1275)
        assertEquals(3, progression.level)
        assertEquals(275, progression.xpIntoLevel)
        assertEquals(500, progression.xpForNextLevel)
        assertEquals(0.55f, progression.progress, 0.0001f)
        assertTrue(progression.progress in 0f..1f)
    }

    @Test fun titleChangesAtExpectedMilestones() {
        assertEquals("NOVICE", playerProgression(0).title)
        assertEquals("COMBATTANT", playerProgression(500).title)
        assertEquals("ÉVEILLÉ", playerProgression(1500).title)
        assertEquals("CHASSEUR DE DIVINITÉS", playerProgression(3000).title)
        assertEquals("CHAMPION DES PANTHÉONS", playerProgression(5000).title)
        assertEquals("FLÉAU MYTHIQUE", playerProgression(7500).title)
        assertEquals("LÉGENDE VIVANTE", playerProgression(10000).title)
    }

    @Test fun combatBonusesIncreaseGraduallyWithLevel() {
        val novice = playerProgression(0)
        val intermediate = playerProgression(2500)
        assertTrue(intermediate.combatDamageMultiplier > novice.combatDamageMultiplier)
        assertTrue(intermediate.bonusMaxHealth > novice.bonusMaxHealth)
    }

    @Test fun combatBonusesAreCappedAfterMasteryLevel() {
        val mastery = playerProgression(10000)
        val beyondMastery = playerProgression(20000)
        assertEquals(1.05f, mastery.combatDamageMultiplier, 0.0001f)
        assertEquals(40, mastery.bonusMaxHealth)
        assertEquals(mastery.combatDamageMultiplier, beyondMastery.combatDamageMultiplier, 0.0001f)
        assertEquals(mastery.bonusMaxHealth, beyondMastery.bonusMaxHealth)
    }
}
