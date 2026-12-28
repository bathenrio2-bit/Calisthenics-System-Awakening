package com.awakening.calisthenics

/**
 * Platform-neutral boundary implemented later by the version-matched Epic ASIS AAR adapter.
 * A SurfaceView/TextureView wrapper is passed as a handle; this layer never owns its lifetime.
 */
internal interface CombatSurfaceHandle

internal interface CombatRuntimeClient {
    interface Listener {
        fun onConnected()
        fun onDisconnected()
        fun onError(cause: String)
    }

    fun bind(listener: Listener)
    fun attachMainView(surface: CombatSurfaceHandle, width: Int, height: Int): Boolean
    fun resizeMainView(width: Int, height: Int): Boolean
    fun detachMainView()
    fun unbind()
}

/**
 * Coordinates the Android screen lifecycle with an ASIS adapter while keeping Filament
 * selected until an Unreal view is confirmed attached.
 */
internal class CombatRuntimeCoordinator(
    private val client: CombatRuntimeClient,
    private val lifecycle: CombatRuntimeLifecycle = CombatRuntimeLifecycle()
) : CombatRuntimeClient.Listener {

    val renderer: CombatRenderer
        get() = lifecycle.renderer

    val state: CombatRuntimeState
        get() = lifecycle.state

    fun start() {
        if (!lifecycle.onStart()) return
        runCatching { client.bind(this) }
            .onFailure { lifecycle.onFailure() }
    }

    fun onSurfaceAvailable(surface: CombatSurfaceHandle, width: Int, height: Int): Boolean {
        if (lifecycle.state != CombatRuntimeState.CONNECTED ||
            width <= 0 || height <= 0
        ) return false

        val attached = runCatching {
            client.attachMainView(surface, width, height)
        }.getOrDefault(false)

        if (!attached) {
            lifecycle.onFailure()
            runCatching { client.unbind() }
            return false
        }
        return lifecycle.onSurfaceAvailable(width, height)
    }

    fun onSurfaceResized(width: Int, height: Int): Boolean {
        if (lifecycle.state != CombatRuntimeState.SURFACE_ATTACHED ||
            width <= 0 || height <= 0
        ) return false

        val resized = runCatching { client.resizeMainView(width, height) }
            .getOrDefault(false)
        if (!resized) {
            detachAndFallback()
            return false
        }
        return lifecycle.onSurfaceResized(width, height)
    }

    fun onSurfaceDestroyed() {
        if (lifecycle.state == CombatRuntimeState.SURFACE_ATTACHED) {
            runCatching { client.detachMainView() }
            lifecycle.onSurfaceDestroyed()
        }
    }

    fun stop() {
        if (lifecycle.state == CombatRuntimeState.STOPPED) return
        if (lifecycle.state == CombatRuntimeState.SURFACE_ATTACHED) {
            runCatching { client.detachMainView() }
        }
        runCatching { client.unbind() }
        lifecycle.onStop()
    }

    override fun onConnected() {
        lifecycle.onServiceConnected()
    }

    override fun onDisconnected() {
        if (lifecycle.state == CombatRuntimeState.SURFACE_ATTACHED) {
            runCatching { client.detachMainView() }
        }
        lifecycle.onServiceDisconnected()
        runCatching { client.unbind() }
    }

    override fun onError(cause: String) {
        detachAndFallback()
    }

    private fun detachAndFallback() {
        if (lifecycle.state == CombatRuntimeState.SURFACE_ATTACHED) {
            runCatching { client.detachMainView() }
        }
        lifecycle.onFailure()
        runCatching { client.unbind() }
    }
}
