package com.awakening.calisthenics

/**
 * Transport-neutral lifecycle for the native Android host.
 *
 * The real ASIS adapter will implement these transitions using Epic's generated
 * ASIS AARs. Until those artifacts are produced by the source-built UE project,
 * the host remains on Filament and never references guessed ASIS APIs.
 */
internal enum class CombatRuntimeState {
    STOPPED,
    BINDING,
    CONNECTED,
    SURFACE_ATTACHED,
    DISCONNECTING,
    FAILED
}

internal enum class CombatRenderer {
    FILAMENT,
    UNREAL
}

internal class CombatRuntimeLifecycle {
    var state: CombatRuntimeState = CombatRuntimeState.STOPPED
        private set

    var surfaceWidth: Int = 0
        private set

    var surfaceHeight: Int = 0
        private set

    val renderer: CombatRenderer
        get() = if (state == CombatRuntimeState.SURFACE_ATTACHED) {
            CombatRenderer.UNREAL
        } else {
            CombatRenderer.FILAMENT
        }

    fun onStart(): Boolean {
        if (state != CombatRuntimeState.STOPPED &&
            state != CombatRuntimeState.FAILED
        ) return false
        clearSurface()
        state = CombatRuntimeState.BINDING
        return true
    }

    fun onServiceConnected(): Boolean {
        if (state != CombatRuntimeState.BINDING) return false
        state = CombatRuntimeState.CONNECTED
        return true
    }

    fun onSurfaceAvailable(width: Int, height: Int): Boolean {
        if (state != CombatRuntimeState.CONNECTED ||
            width <= 0 || height <= 0
        ) return false
        surfaceWidth = width
        surfaceHeight = height
        state = CombatRuntimeState.SURFACE_ATTACHED
        return true
    }

    fun onSurfaceResized(width: Int, height: Int): Boolean {
        if (state != CombatRuntimeState.SURFACE_ATTACHED ||
            width <= 0 || height <= 0
        ) return false
        surfaceWidth = width
        surfaceHeight = height
        return true
    }

    fun onSurfaceDestroyed(): Boolean {
        if (state != CombatRuntimeState.SURFACE_ATTACHED) return false
        clearSurface()
        state = CombatRuntimeState.CONNECTED
        return true
    }

    fun onServiceDisconnected(): Boolean {
        if (state != CombatRuntimeState.BINDING &&
            state != CombatRuntimeState.CONNECTED &&
            state != CombatRuntimeState.SURFACE_ATTACHED
        ) return false
        clearSurface()
        state = CombatRuntimeState.FAILED
        return true
    }

    fun onStop(): Boolean {
        if (state == CombatRuntimeState.STOPPED) return false
        clearSurface()
        state = CombatRuntimeState.STOPPED
        return true
    }

    fun onFailure(): Boolean {
        if (state == CombatRuntimeState.STOPPED ||
            state == CombatRuntimeState.FAILED
        ) return false
        clearSurface()
        state = CombatRuntimeState.FAILED
        return true
    }

    private fun clearSurface() {
        surfaceWidth = 0
        surfaceHeight = 0
    }
}
