package com.awakening.calisthenics

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CombatRuntimeLifecycleTest {
    @Test
    fun startsOnFilamentUntilServiceAndSurfaceAreReady() {
        val lifecycle = CombatRuntimeLifecycle()
        assertEquals(CombatRenderer.FILAMENT, lifecycle.renderer)
        assertTrue(lifecycle.onStart())
        assertEquals(CombatRuntimeState.BINDING, lifecycle.state)
        assertEquals(CombatRenderer.FILAMENT, lifecycle.renderer)
        assertTrue(lifecycle.onServiceConnected())
        assertEquals(CombatRenderer.FILAMENT, lifecycle.renderer)
        assertTrue(lifecycle.onSurfaceAvailable(1080, 1920))
        assertEquals(CombatRenderer.UNREAL, lifecycle.renderer)
    }

    @Test
    fun rejectsInvalidSurfaceAndResizeEvents() {
        val lifecycle = connectedLifecycle()
        assertFalse(lifecycle.onSurfaceAvailable(0, 1920))
        assertFalse(lifecycle.onSurfaceAvailable(1080, -1))
        assertEquals(CombatRuntimeState.CONNECTED, lifecycle.state)
        assertTrue(lifecycle.onSurfaceAvailable(1080, 1920))
        assertFalse(lifecycle.onSurfaceResized(0, 1920))
        assertTrue(lifecycle.onSurfaceResized(720, 1280))
        assertEquals(720, lifecycle.surfaceWidth)
        assertEquals(1280, lifecycle.surfaceHeight)
    }

    @Test
    fun surfaceDestructionReturnsSafelyToFilament() {
        val lifecycle = connectedLifecycle()
        assertTrue(lifecycle.onSurfaceAvailable(1080, 1920))
        assertTrue(lifecycle.onSurfaceDestroyed())
        assertEquals(CombatRenderer.FILAMENT, lifecycle.renderer)
        assertEquals(CombatRuntimeState.CONNECTED, lifecycle.state)
        assertEquals(0, lifecycle.surfaceWidth)
        assertEquals(0, lifecycle.surfaceHeight)
    }

    @Test
    fun serviceLossFallsBackAndCanBeStopped() {
        val lifecycle = connectedLifecycle()
        assertTrue(lifecycle.onSurfaceAvailable(1080, 1920))
        assertTrue(lifecycle.onServiceDisconnected())
        assertEquals(CombatRuntimeState.FAILED, lifecycle.state)
        assertEquals(CombatRenderer.FILAMENT, lifecycle.renderer)
        assertEquals(0, lifecycle.surfaceWidth)
        assertTrue(lifecycle.onStop())
        assertEquals(CombatRuntimeState.STOPPED, lifecycle.state)
    }

    @Test
    fun lifecycleRejectsDuplicateOrOutOfOrderEvents() {
        val lifecycle = CombatRuntimeLifecycle()
        assertFalse(lifecycle.onServiceConnected())
        assertTrue(lifecycle.onStart())
        assertFalse(lifecycle.onStart())
        assertFalse(lifecycle.onSurfaceAvailable(1080, 1920))
        assertTrue(lifecycle.onFailure())
        assertFalse(lifecycle.onServiceConnected())
        assertTrue(lifecycle.onStart())
    }

    private fun connectedLifecycle(): CombatRuntimeLifecycle {
        return CombatRuntimeLifecycle().also {
            assertTrue(it.onStart())
            assertTrue(it.onServiceConnected())
        }
    }
}
