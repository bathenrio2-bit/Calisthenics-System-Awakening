package com.awakening.calisthenics

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CombatBridgeProtocolTest {
    @Test fun existingLocalizedClassNamesMapToStableWireIds() {
        assertEquals(AwakeningCombatClass.MAGE, AwakeningCombatClass.fromExistingLabel("Mage"))
        assertEquals(AwakeningCombatClass.WARRIOR, AwakeningCombatClass.fromExistingLabel("Guerrier"))
        assertEquals(AwakeningCombatClass.DEATH_KNIGHT, AwakeningCombatClass.fromExistingLabel("Chevalier de la mort"))
        assertEquals(AwakeningCombatClass.THIEF, AwakeningCombatClass.fromExistingLabel("Voleur"))
        assertNull(AwakeningCombatClass.fromExistingLabel("Archer"))
    }

    @Test fun playerSnapshotRejectsInvalidProgressionValues() {
        val valid = CombatPlayerSnapshot(AwakeningCombatClass.WARRIOR, 4, 120, 3, 2, 1)
        val invalid = valid.copy(level = 0)
        assertTrue(valid.isValid())
        assertFalse(invalid.isValid())
    }

    @Test fun startRequestRejectsMissingEncounterIdentity() {
        val request = CombatStartRequest(
            encounterId = "",
            day = 1,
            player = CombatPlayerSnapshot(AwakeningCombatClass.MAGE, 1, 0, 0, 0, 0),
            towerId = "greek",
            floor = 1,
            deityId = "greek.zeus",
            displayName = "Zeus",
            assetPath = "models/deities/greek/zeus.glb",
            musicEnabled = true
        )
        assertNull(request.toProtocolJson("start-1"))
    }
}
