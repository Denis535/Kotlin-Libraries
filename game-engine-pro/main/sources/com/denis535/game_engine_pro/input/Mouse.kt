package com.denis535.game_engine_pro.input

import com.denis535.game_engine_pro.*
import kotlinx.cinterop.*
import libs.sdl.*

public class Mouse : AutoCloseable {

    public var IsClosed: Boolean = false
        private set

    public var OnMoveCallback: ((MouseMoveEvent) -> Unit)? = null
        get() {
            check(!this.IsClosed)
            return field
        }
        set(value) {
            check(!this.IsClosed)
            if (field != null) {
                require(value == null)
            } else {
                require(value != null)
            }
            field = value
        }
    public var OnButtonCallback: ((MouseButtonEvent) -> Unit)? = null
        get() {
            check(!this.IsClosed)
            return field
        }
        set(value) {
            check(!this.IsClosed)
            if (field != null) {
                require(value == null)
            } else {
                require(value != null)
            }
            field = value
        }
    public var OnScrollCallback: ((MouseScrollEvent) -> Unit)? = null
        get() {
            check(!this.IsClosed)
            return field
        }
        set(value) {
            check(!this.IsClosed)
            if (field != null) {
                require(value == null)
            } else {
                require(value != null)
            }
            field = value
        }

    public constructor()

    public override fun close() {
        check(!this.IsClosed)
        this.IsClosed = true
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun IsButtonPressed(button: MouseButton): Boolean {
        check(!this.IsClosed)
        val state = SDL_GetMouseState(null, null)
        return state and button.ToNativeMask() != 0u
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun IsButtonPressedAndPoint(button: MouseButton): Pair<Boolean, Point2> {
        // if unlocked only
        check(!this.IsClosed)
        memScoped {
            val x = this.alloc<FloatVar>()
            val y = this.alloc<FloatVar>()
            val state = SDL_GetMouseState(x.ptr, y.ptr)
            val isPressed = state and button.ToNativeMask() != 0u
            val point = Point2(x.value, y.value)
            return Pair(isPressed, point)
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun IsButtonPressedAndDelta(button: MouseButton): Pair<Boolean, Delta2> {
        // if locked only
        check(!this.IsClosed)
        memScoped {
            val dx = this.alloc<FloatVar>()
            val dy = this.alloc<FloatVar>()
            val state = SDL_GetRelativeMouseState(dx.ptr, dy.ptr)
            val isPressed = state and button.ToNativeMask() != 0u
            val delta = Delta2(dx.value, dy.value)
            return Pair(isPressed, delta)
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun GetPoint(): Point2 {
        // if unlocked only
        check(!this.IsClosed)
        memScoped {
            val x = this.alloc<FloatVar>()
            val y = this.alloc<FloatVar>()
            val state = SDL_GetMouseState(x.ptr, y.ptr)
            return Point2(x.value, y.value)
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun GetDelta(): Delta2 {
        // if locked only
        check(!this.IsClosed)
        memScoped {
            val dx = this.alloc<FloatVar>()
            val dy = this.alloc<FloatVar>()
            val state = SDL_GetRelativeMouseState(dx.ptr, dy.ptr)
            return Delta2(dx.value, dy.value)
        }
    }

}

public data class MouseMoveEvent(
    public val Timestamp: Double,
    public val WindowID: UInt,
    internal val NativeDeviceID: UInt,
    public val Point: Point2, // if unlocked only
    public val Delta: Delta2, // if locked only
)

public data class MouseButtonEvent(
    public val Timestamp: Double,
    public val WindowID: UInt,
    internal val NativeDeviceID: UInt,
    public val Button: MouseButton,
    public val IsPressed: Boolean,
    public val ClickCount: Int,
)

public data class MouseScrollEvent(
    public val Timestamp: Double,
    public val WindowID: UInt,
    internal val NativeDeviceID: UInt,
    public val Delta: Delta2,
    public val IntegerDelta: Delta2I,
)

public enum class MouseButton {
    Left,
    Right,
    Middle,
    X1,
    X2;

    public companion object
}
