package com.example.rendering

import android.annotation.SuppressLint
import android.content.Context
import android.opengl.GLSurfaceView
import android.view.MotionEvent
import com.example.core.GameEngine
import com.example.core.GameSettings

@SuppressLint("ViewConstructor")
class ArenaGLSurfaceView(
    context: Context,
    private val gameEngine: GameEngine
) : GLSurfaceView(context) {

    val renderer3D = Renderer3D(gameEngine)
    private var activePointerId: Int = MotionEvent.INVALID_POINTER_ID

    init {
        setEGLContextClientVersion(3)
        preserveEGLContextOnPause = true
        setRenderer(renderer3D)
        renderMode = RENDERMODE_CONTINUOUSLY
    }

    fun updateSettings(settings: GameSettings) {
        renderer3D.currentSettings = settings
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                activePointerId = event.getPointerId(0)
                val worldPos = renderer3D.camera3D.screenToFieldWorld(event.x, event.y)
                if (worldPos != null) {
                    return gameEngine.onFieldTouchDown(worldPos)
                }
            }

            MotionEvent.ACTION_MOVE -> {
                if (activePointerId != MotionEvent.INVALID_POINTER_ID) {
                    val idx = event.findPointerIndex(activePointerId)
                    if (idx >= 0) {
                        val worldPos = renderer3D.camera3D.screenToFieldWorld(
                            event.getX(idx),
                            event.getY(idx)
                        )
                        if (worldPos != null) {
                            gameEngine.onFieldTouchMove(worldPos)
                            return true
                        }
                    }
                }
            }

            MotionEvent.ACTION_POINTER_UP -> {
                val pointerIdx = event.actionIndex
                if (event.getPointerId(pointerIdx) == activePointerId) {
                    activePointerId = MotionEvent.INVALID_POINTER_ID
                    gameEngine.onFieldTouchUp()
                    return true
                }
            }

            MotionEvent.ACTION_UP -> {
                if (activePointerId != MotionEvent.INVALID_POINTER_ID) {
                    activePointerId = MotionEvent.INVALID_POINTER_ID
                    gameEngine.onFieldTouchUp()
                    return true
                }
            }

            MotionEvent.ACTION_CANCEL -> {
                activePointerId = MotionEvent.INVALID_POINTER_ID
                gameEngine.onFieldTouchCancel()
                return true
            }
        }
        return super.onTouchEvent(event)
    }
}
