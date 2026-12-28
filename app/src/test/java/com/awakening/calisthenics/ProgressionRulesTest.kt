package com.awakening.calisthenics

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressionRulesTest {
    @Test fun specializationRankUsesExpectedThresholds() {
        assertEquals("APPRENTI", specializationRank(0).first)
        assertEquals("ÉVEILLÉ", specializationRank(10).first)
        assertEquals("CONFIRMÉ", specializationRank(25).first)
        assertEquals("MAÎTRISE", specializationRank(50).first)
    }

    @Test fun relicCollectionRankIsCappedAtThree() {
        assertEquals(0, relicCollectionRank(2))
        assertEquals(1, relicCollectionRank(3))
        assertEquals(2, relicCollectionRank(6))
        assertEquals(3, relicCollectionRank(10))
        assertEquals(3, relicCollectionRank(100))
    }

    @Test fun bossMasteryProgressionHasSixRanks() {
        assertEquals(0, bossMasteryRank(0))
        assertEquals(1, bossMasteryRank(1))
        assertEquals(2, bossMasteryRank(3))
        assertEquals(3, bossMasteryRank(5))
        assertEquals(4, bossMasteryRank(10))
        assertEquals(5, bossMasteryRank(20))
        assertEquals(1f, bossMasteryProgress(20), 0.0001f)
    }

    @Test fun bossCodexIgnoresMalformedAndZeroEntries() {
        assertEquals(listOf("Zeus" to 3, "Anubis" to 1), bossCodexEntries("Zeus=3|bad|Anubis=1|Hades=0"))
        assertEquals("INITIÉ DU BESTIAIRE", bossCodexTitle(1))
    }

    @Test fun performanceHistoryRejectsInvalidRowsAndSortsNewestFirst() {
        val entries = performanceHistoryEntries(
            "2026-01-01,10,20,30,4|invalid,1,2,3,4|2026-01-03,12,22,32,5"
        )
        assertEquals(2, entries.size)
        assertEquals("2026-01-03", entries.first()[0])
    }

    @Test fun adaptiveWorkoutTargetsUseSafeRoundedIncrements() {
        val targets = adaptiveWorkoutTargets("2026-01-01,24,36,60,5")
        assertEquals(listOf(26, 38, 65, 6), targets)
    }

    @Test fun classSpecializationProducesDistinctCombatBonuses() {
        val mage = specializationCombatBonus("Mage", "FORCE", 3)
        val thief = specializationCombatBonus("Voleur", "MOBILITÉ", 3)
        assertTrue(mage.damageMultiplier > 1f)
        assertTrue(thief.dodgeDistanceBonus > 0f)
        assertEquals(1f, specializationCombatBonus("unknown", "FORCE", 3).damageMultiplier)
    }

    @Test fun bossMasteryLabelsAndBountiesChangeAtExactMilestones() {
        assertEquals("INCONNU", bossMasteryLabel(0))
        assertEquals("INITIÉ", bossMasteryLabel(1))
        assertEquals("CONFIRMÉ", bossMasteryLabel(3))
        assertEquals("VÉTÉRAN", bossMasteryLabel(5))
        assertEquals("LÉGENDAIRE", bossMasteryLabel(10))
        assertEquals("FLÉAU", bossMasteryLabel(20))
        assertEquals(0, bossBountyPercent(2))
        assertEquals(5, bossBountyPercent(3))
        assertEquals(10, bossBountyPercent(5))
        assertEquals(15, bossBountyPercent(10))
        assertEquals(20, bossBountyPercent(20))
    }

    @Test fun bossMasteryProgressRemainsBoundedForNegativeAndLargeWinCounts() {
        assertEquals(0f, bossMasteryProgress(-5), 0.0001f)
        assertEquals(1f, bossMasteryProgress(20), 0.0001f)
        assertEquals(1f, bossMasteryProgress(200), 0.0001f)
        assertEquals("Maîtrise maximale atteinte", bossMasteryNextMilestone(20))
    }
}
