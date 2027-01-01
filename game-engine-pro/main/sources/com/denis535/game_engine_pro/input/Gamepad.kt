package com.denis535.game_engine_pro.input

import cnames.structs.*
import kotlinx.cinterop.*
import libs.sdl.*

public class Gamepad : AutoCloseable {

    public var IsClosed: Boolean = false
        private set

    @OptIn(ExperimentalForeignApi::class)
    public var NativeDevice: CPointer<SDL_Gamepad>? = null
        get() {
            check(!this.IsClosed)
            return field
        }
        internal set(value) {
            check(!this.IsClosed)
            if (field != null) {
                require(value == null)
            } else {
                require(value != null)
            }
            field = value
        }

    @OptIn(ExperimentalForeignApi::class)
    public val NativeDeviceID: UInt?
        get() {
            check(!this.IsClosed)
            this.NativeDevice?.also {
                return SDL_GetGamepadID(it)
            }
            return null
        }

    @OptIn(ExperimentalForeignApi::class)
    public val IsConnected: Boolean?
        get() {
            check(!this.IsClosed)
            this.NativeDevice?.also {
                return SDL_GamepadConnected(it)
            }
            return null
        }

    @OptIn(ExperimentalForeignApi::class)
    public val Name: String?
        get() {
            check(!this.IsClosed)
            this.NativeDevice?.also {
                return SDL_GetGamepadName(it)?.toKString()
            }
            return null
        }
    @OptIn(ExperimentalForeignApi::class)
    public val Vendor: UShort?
        get() {
            check(!this.IsClosed)
            this.NativeDevice?.also {
                return SDL_GetGamepadVendor(it)
            }
            return null
        }

    @OptIn(ExperimentalForeignApi::class)
    public val Product: UShort?
        get() {
            check(!this.IsClosed)
            this.NativeDevice?.also {
                return SDL_GetGamepadProduct(it)
            }
            return null
        }
    @OptIn(ExperimentalForeignApi::class)
    public val ProductVersion: UShort?
        get() {
            check(!this.IsClosed)
            this.NativeDevice?.also {
                return SDL_GetGamepadProductVersion(it)
            }
            return null
        }

    public var OnButtonCallback: ((GamepadButtonEvent) -> Unit)? = null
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
    public var OnAxisCallback: ((GamepadAxisEvent) -> Unit)? = null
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

    @OptIn(ExperimentalForeignApi::class)
    public override fun close() {
        check(!this.IsClosed)
        this.NativeDevice?.also {
            SDL_CloseGamepad(it)
        }
        this.IsClosed = true
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun IsButtonPressed(button: GamepadButton): Boolean? {
        check(!this.IsClosed)
        this.NativeDevice?.also {
            return SDL_GetGamepadButton(it, button.ToNativeValue())
        }
        return null
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun GetAxisValue(axis: GamepadAxis): Float? {
        check(!this.IsClosed)
        this.NativeDevice?.also {
            val value = SDL_GetGamepadAxis(it, axis.ToNativeValue())
            return if (value < 0) {
                -value.toFloat() / SDL_JOYSTICK_AXIS_MIN.toFloat()
            } else {
                value.toFloat() / SDL_JOYSTICK_AXIS_MAX.toFloat()
            }
        }
        return null
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun SetLedColor(red: Float, green: Float, blue: Float) {
        check(!this.IsClosed)
        this.NativeDevice?.also {
            val red = (red * 0xFF).toInt().coerceIn(0, 0xFF).toUByte()
            val green = (green * 0xFF).toInt().coerceIn(0, 0xFF).toUByte()
            val blue = (blue * 0xFF).toInt().coerceIn(0, 0xFF).toUByte()
            SDL_SetGamepadLED(it, red, green, blue).SDL_CheckSuccess()
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun SetRumble(lowFrequencyRumble: Float, highFrequencyRumble: Float, duration: Float) {
        check(!this.IsClosed)
        this.NativeDevice?.also {
            val lowFrequencyRumble = (lowFrequencyRumble * 0xFFFF).toInt().coerceIn(0, 0xFFFF).toUShort()
            val highFrequencyRumble = (highFrequencyRumble * 0xFFFF).toInt().coerceIn(0, 0xFFFF).toUShort()
            val durationMS = (duration * 1000).toUInt()
            SDL_RumbleGamepad(it, lowFrequencyRumble, highFrequencyRumble, durationMS).SDL_CheckSuccess()
        }
    }

}

public data class GamepadButtonEvent(
    public val Timestamp: Double,
    internal val NativeDeviceID: UInt,
    public val Button: GamepadButton,
    public val IsPressed: Boolean,
)

public data class GamepadAxisEvent(
    public val Timestamp: Double,
    internal val NativeDeviceID: UInt,
    public val Axis: GamepadAxis,
    public val Value: Float,
)

public enum class GamepadButton {
    Left,
    Right,
    Up,
    Down,

    South, // A / Cross
    East,  // B / Circle
    West,  // X / Square
    North, // Y / Triangle

    LeftStick,
    RightStick,

    LeftShoulder,
    RightShoulder,

    LeftPaddle_1,
    LeftPaddle_2,

    RightPaddle_1,
    RightPaddle_2,

    Start,
    Back,
    Guide,

    Touchpad,

    Misc_1,
    Misc_2,
    Misc_3,
    Misc_4,
    Misc_5,
    Misc_6;

    public companion object
}

public enum class GamepadAxis {
    LeftX,
    LeftY,

    RightX,
    RightY,

    LeftTrigger,
    RightTrigger;

    public companion object
}
