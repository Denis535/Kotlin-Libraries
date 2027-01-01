package com.denis535.game_engine_pro.input

import com.denis535.game_engine_pro.*
import kotlinx.cinterop.*
import libs.sdl.*

public class Touchscreen : AutoCloseable {

    public var IsClosed: Boolean = false
        private set

    internal val NativeDeviceID: ULong?

    @OptIn(ExperimentalForeignApi::class)
    public val Name: String?
        get() {
            check(!this.IsClosed)
            this@Touchscreen.NativeDeviceID?.also {
                return SDL_GetTouchDeviceName(it).SDL_CheckSuccess().toKString()
            }
            return null
        }

    public var OnTouchCallback: ((TouchEvent) -> Unit)? = null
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

    public var OnZoomCallback: ((ZoomEvent) -> Unit)? = null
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

    @OptIn(ExperimentalForeignApi::class)
    public constructor() {
        memScoped {
            val count = this.alloc<IntVar>()
            val devices = SDL_GetTouchDevices(count.ptr).SDL_CheckSuccess()
            try {
                this@Touchscreen.NativeDeviceID = (0 until count.value).asSequence()
                    .map { devices[it] }
                    .firstOrNull { SDL_GetTouchDeviceType(it) == SDL_TOUCH_DEVICE_DIRECT }
            } finally {
                SDL_free(devices)
            }
        }
    }

    public override fun close() {
        check(!this.IsClosed)
        this.IsClosed = true
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun GetTouches(): List<Touch>? {
        check(!this.IsClosed)
        memScoped {
            this@Touchscreen.NativeDeviceID?.also {
                val count = this.alloc<IntVar>()
                val touches = SDL_GetTouchFingers(it, count.ptr).SDL_CheckSuccess()
                try {
                    return List(count.value) { i ->
                        val touch = touches[i]!!
                        Touch(touch.pointed.id, Point2(touch.pointed.x, touch.pointed.y), touch.pointed.pressure)
                    }
                } finally {
                    SDL_free(touches)
                }
            }
        }
        return null
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun GetTouchCount(): Int? {
        check(!this.IsClosed)
        memScoped {
            this@Touchscreen.NativeDeviceID?.also {
                val count = this.alloc<IntVar>()
                val touches = SDL_GetTouchFingers(it, count.ptr).SDL_CheckSuccess()
                try {
                    return count.value
                } finally {
                    SDL_free(touches)
                }
            }
            return null
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun GetTouch(index: Int): Touch? {
        check(!this.IsClosed)
        memScoped {
            this@Touchscreen.NativeDeviceID?.also {
                val count = this.alloc<IntVar>()
                val touches = SDL_GetTouchFingers(it, count.ptr).SDL_CheckSuccess()
                try {
                    if (index < count.value) {
                        val touch = touches[index]!!
                        return Touch(touch.pointed.id, Point2(touch.pointed.x, touch.pointed.y), touch.pointed.pressure)
                    }
                } finally {
                    SDL_free(touches)
                }
            }
            return null
        }
    }

}

public data class TouchEvent(
    public val Timestamp: Double,
    public val WindowID: UInt,
    internal val NativeDeviceID: ULong,
    public val ID: ULong,
    public val State: TouchState,
    public val Point: Point2, // [0..1]
    public val Delta: Delta2, // [-1..1]
    public val Pressure: Float, // [0..1]
)

public data class ZoomEvent(
    public val Timestamp: Double,
    public val WindowID: UInt,
    public val State: ZoomState,
    public val Scalar: Float, // value <= 1 or value >= 1
)

public data class Touch(
    public val ID: ULong,
    public val Point: Point2, // [0..1]
    public val Pressure: Float, // [0..1]
)

public enum class TouchState {
    Begin,
    Changed,
    End,
    Canceled;
}

public enum class ZoomState {
    Begin,
    Changed,
    End;
}
