package com.awakening.calisthenics

import android.content.Context
import android.util.AttributeSet
import android.view.SurfaceHolder
import android.view.SurfaceView

/**
 * Native Android rendering surface reserved for the Unreal ASIS client view.
 *
 * This view deliberately does not reference Epic classes: the version-matched ASIS
 * adapter will receive this handle and use its holder.surface once the generated
 * ASIS AARs are available. Filament remains the active renderer until then.
 */
internal class AwakeningCombatSurfaceView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : SurfaceView(context, attrs, defStyleAttr), CombatSurfaceHandle, SurfaceHolder.Callback {

    interface Listener {
        fun onSurfaceAvailable(surface: AwakeningCombatSurfaceView, width: Int, height: Int)
        fun onSurfaceResized(surface: AwakeningCombatSurfaceView, width: Int, height: Int)
        fun onSurfaceDestroyed(surface: AwakeningCombatSurfaceView)
    }

    private var listener: Listener? = null
    private var surfaceCreated = false
    private var surfaceReported = false

    init {
        holder.addCallback(this)
        isFocusable = true
        isFocusableInTouchMode = true
    }

    fun setSurfaceListener(newListener: Listener?) {
        listener = newListener
        reportAvailableIfReady()
    }

    val isRenderSurfaceValid: Boolean
        get() = surfaceCreated && holder.surface?.isValid == true && width > 0 && height > 0

    override fun surfaceCreated(holder: SurfaceHolder) {
        surfaceCreated = true
        surfaceReported = false
        reportAvailableIfReady()
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        if (!surfaceCreated || width <= 0 || height <= 0) return
        val currentListener = listener ?: return
        if (!surfaceReported) {
            surfaceReported = true
            currentListener.onSurfaceAvailable(this, width, height)
        } else {
            currentListener.onSurfaceResized(this, width, height)
        }
    }

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        surfaceCreated = false
        if (surfaceReported) listener?.onSurfaceDestroyed(this)
        surfaceReported = false
    }

    private fun reportAvailableIfReady() {
        val currentListener = listener ?: return
        if (!surfaceReported && isRenderSurfaceValid) {
            surfaceReported = true
            currentListener.onSurfaceAvailable(this, width, height)
        }
    }
}
