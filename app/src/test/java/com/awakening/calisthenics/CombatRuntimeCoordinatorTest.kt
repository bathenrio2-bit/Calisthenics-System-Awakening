package com.awakening.calisthenics

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CombatRuntimeCoordinatorTest {
    private class FakeSurface : CombatSurfaceHandle

    private class FakeClient : CombatRuntimeClient {
        lateinit var listener: CombatRuntimeClient.Listener
        var calls = mutableListOf<String>()
        var attachSucceeds = true
        var resizeSucceeds = true

        override fun bind(listener: CombatRuntimeClient.Listener) {
            calls += "bind"
            this.listener = listener
        }

        override fun attachMainView(surface: CombatSurfaceHandle, width: Int, height: Int): Boolean {
            calls += "attach:$width:$height"
            return attachSucceeds
        }

        override fun resizeMainView(width: Int, height: Int): Boolean {
            calls += "resize:$width:$height"
            return resizeSucceeds
        }

        override fun detachMainView() {
            calls += "detach"
        }

        override fun unbind() {
            calls += "unbind"
        }
    }

    @Test
    fun connectsAttachesResizesAndReleasesInOrder() {
        val client = FakeClient()
        val coordinator = CombatRuntimeCoordinator(client)
        coordinator.start()
        assertEquals(listOf("bind"), client.calls)
        client.listener.onConnected()
        assertEquals(CombatRenderer.FILAMENT, coordinator.renderer)

        assertTrue(coordinator.onSurfaceAvailable(FakeSurface(), 1080, 1920))
        assertEquals(CombatRenderer.UNREAL, coordinator.renderer)
        assertTrue(coordinator.onSurfaceResized(720, 1280))
        coordinator.onSurfaceDestroyed()
        assertEquals(CombatRenderer.FILAMENT, coordinator.renderer)
        coordinator.stop()
        assertEquals(
            listOf("bind", "attach:1080:1920", "resize:720:1280", "detach", "unbind"),
            client.calls
        )
    }

    @Test
    fun failedAttachKeepsFilamentAndUnbinds() {
        val client = FakeClient().apply { attachSucceeds = false }
        val coordinator = CombatRuntimeCoordinator(client)
        coordinator.start()
        client.listener.onConnected()

        assertFalse(coordinator.onSurfaceAvailable(FakeSurface(), 1080, 1920))
        assertEquals(CombatRenderer.FILAMENT, coordinator.renderer)
        assertEquals(CombatRuntimeState.FAILED, coordinator.state)
        assertEquals(listOf("bind", "attach:1080:1920", "unbind"), client.calls)
    }

    @Test
    fun resizeFailureDetachesAndFallsBack() {
        val client = FakeClient().apply { resizeSucceeds = false }
        val coordinator = CombatRuntimeCoordinator(client)
        coordinator.start()
        client.listener.onConnected()
        assertTrue(coordinator.onSurfaceAvailable(FakeSurface(), 1080, 1920))

        assertFalse(coordinator.onSurfaceResized(800, 1200))
        assertEquals(CombatRenderer.FILAMENT, coordinator.renderer)
        assertEquals(CombatRuntimeState.FAILED, coordinator.state)
        assertEquals("detach", client.calls[3])
        assertEquals("unbind", client.calls[4])
    }

    @Test
    fun serviceDeathImmediatelySelectsFilament() {
        val client = FakeClient()
        val coordinator = CombatRuntimeCoordinator(client)
        coordinator.start()
        client.listener.onConnected()
        coordinator.onSurfaceAvailable(FakeSurface(), 1080, 1920)

        client.listener.onDisconnected()
        assertEquals(CombatRenderer.FILAMENT, coordinator.renderer)
        assertEquals(CombatRuntimeState.FAILED, coordinator.state)
        assertEquals("detach", client.calls[2])
        assertEquals("unbind", client.calls[3])
    }

    @Test
    fun stoppingBeforeConnectionStillUnbindsCleanly() {
        val client = FakeClient()
        val coordinator = CombatRuntimeCoordinator(client)
        coordinator.start()
        coordinator.stop()
        assertEquals(CombatRuntimeState.STOPPED, coordinator.state)
        assertEquals(listOf("bind", "unbind"), client.calls)
    }
}
