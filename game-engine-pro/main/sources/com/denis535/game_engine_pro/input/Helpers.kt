package com.denis535.game_engine_pro.input

import kotlinx.cinterop.*
import libs.sdl.*

// MouseButton
@OptIn(ExperimentalForeignApi::class)
internal fun MouseButton.Companion.FromNativeValue(value: Int): MouseButton? {
    return when (value) {
        SDL_BUTTON_LEFT -> MouseButton.Left
        SDL_BUTTON_RIGHT -> MouseButton.Right
        SDL_BUTTON_MIDDLE -> MouseButton.Middle
        SDL_BUTTON_X1 -> MouseButton.X1
        SDL_BUTTON_X2 -> MouseButton.X2
        else -> null
    }
}

@OptIn(ExperimentalForeignApi::class)
internal fun MouseButton.ToNativeValue(): Int {
    return when (this) {
        MouseButton.Left -> SDL_BUTTON_LEFT
        MouseButton.Right -> SDL_BUTTON_RIGHT
        MouseButton.Middle -> SDL_BUTTON_MIDDLE
        MouseButton.X1 -> SDL_BUTTON_X1
        MouseButton.X2 -> SDL_BUTTON_X2
    }
}

@OptIn(ExperimentalForeignApi::class)
internal fun MouseButton.ToNativeMask(): UInt {
    return when (this) {
        MouseButton.Left -> SDL_BUTTON_LMASK
        MouseButton.Right -> SDL_BUTTON_RMASK
        MouseButton.Middle -> SDL_BUTTON_MMASK
        MouseButton.X1 -> SDL_BUTTON_X1MASK
        MouseButton.X2 -> SDL_BUTTON_X2MASK
    }
}

// Key
@OptIn(ExperimentalForeignApi::class)
internal fun Key.Companion.FromNativeValue(value: SDL_Scancode): Key? {
    return when (value) {
        SDL_SCANCODE_A -> Key.Letter_A
        SDL_SCANCODE_B -> Key.Letter_B
        SDL_SCANCODE_C -> Key.Letter_C
        SDL_SCANCODE_D -> Key.Letter_D
        SDL_SCANCODE_E -> Key.Letter_E
        SDL_SCANCODE_F -> Key.Letter_F
        SDL_SCANCODE_G -> Key.Letter_G
        SDL_SCANCODE_H -> Key.Letter_H
        SDL_SCANCODE_I -> Key.Letter_I
        SDL_SCANCODE_J -> Key.Letter_J
        SDL_SCANCODE_K -> Key.Letter_K
        SDL_SCANCODE_L -> Key.Letter_L
        SDL_SCANCODE_M -> Key.Letter_M
        SDL_SCANCODE_N -> Key.Letter_N
        SDL_SCANCODE_O -> Key.Letter_O
        SDL_SCANCODE_P -> Key.Letter_P
        SDL_SCANCODE_Q -> Key.Letter_Q
        SDL_SCANCODE_R -> Key.Letter_R
        SDL_SCANCODE_S -> Key.Letter_S
        SDL_SCANCODE_T -> Key.Letter_T
        SDL_SCANCODE_U -> Key.Letter_U
        SDL_SCANCODE_V -> Key.Letter_V
        SDL_SCANCODE_W -> Key.Letter_W
        SDL_SCANCODE_X -> Key.Letter_X
        SDL_SCANCODE_Y -> Key.Letter_Y
        SDL_SCANCODE_Z -> Key.Letter_Z

        SDL_SCANCODE_0 -> Key.Digit_0
        SDL_SCANCODE_1 -> Key.Digit_1
        SDL_SCANCODE_2 -> Key.Digit_2
        SDL_SCANCODE_3 -> Key.Digit_3
        SDL_SCANCODE_4 -> Key.Digit_4
        SDL_SCANCODE_5 -> Key.Digit_5
        SDL_SCANCODE_6 -> Key.Digit_6
        SDL_SCANCODE_7 -> Key.Digit_7
        SDL_SCANCODE_8 -> Key.Digit_8
        SDL_SCANCODE_9 -> Key.Digit_9

        SDL_SCANCODE_UP -> Key.Up
        SDL_SCANCODE_DOWN -> Key.Down
        SDL_SCANCODE_LEFT -> Key.Left
        SDL_SCANCODE_RIGHT -> Key.Right

        SDL_SCANCODE_SPACE -> Key.Space
        SDL_SCANCODE_BACKSPACE -> Key.Backspace
        SDL_SCANCODE_DELETE -> Key.Delete
        SDL_SCANCODE_RETURN -> Key.Enter
        SDL_SCANCODE_TAB -> Key.Tab
        SDL_SCANCODE_ESCAPE -> Key.Escape

        SDL_SCANCODE_LALT -> Key.LeftAlt
        SDL_SCANCODE_LCTRL -> Key.LeftControl
        SDL_SCANCODE_LSHIFT -> Key.LeftShift

        SDL_SCANCODE_RALT -> Key.RightAlt
        SDL_SCANCODE_RCTRL -> Key.RightControl
        SDL_SCANCODE_RSHIFT -> Key.RightShift

        SDL_SCANCODE_CAPSLOCK -> Key.CapsLock
        SDL_SCANCODE_NUMLOCKCLEAR -> Key.NumLock

        SDL_SCANCODE_F1 -> Key.F1
        SDL_SCANCODE_F2 -> Key.F2
        SDL_SCANCODE_F3 -> Key.F3
        SDL_SCANCODE_F4 -> Key.F4
        SDL_SCANCODE_F5 -> Key.F5
        SDL_SCANCODE_F6 -> Key.F6
        SDL_SCANCODE_F7 -> Key.F7
        SDL_SCANCODE_F8 -> Key.F8
        SDL_SCANCODE_F9 -> Key.F9
        SDL_SCANCODE_F10 -> Key.F10
        SDL_SCANCODE_F11 -> Key.F11
        SDL_SCANCODE_F12 -> Key.F12

        SDL_SCANCODE_KP_0 -> Key.Keypad_0
        SDL_SCANCODE_KP_1 -> Key.Keypad_1
        SDL_SCANCODE_KP_2 -> Key.Keypad_2
        SDL_SCANCODE_KP_3 -> Key.Keypad_3
        SDL_SCANCODE_KP_4 -> Key.Keypad_4
        SDL_SCANCODE_KP_5 -> Key.Keypad_5
        SDL_SCANCODE_KP_6 -> Key.Keypad_6
        SDL_SCANCODE_KP_7 -> Key.Keypad_7
        SDL_SCANCODE_KP_8 -> Key.Keypad_8
        SDL_SCANCODE_KP_9 -> Key.Keypad_9
        SDL_SCANCODE_KP_DECIMAL -> Key.Keypad_Decimal
        SDL_SCANCODE_KP_PLUS -> Key.Keypad_Plus
        SDL_SCANCODE_KP_MINUS -> Key.Keypad_Minus
        SDL_SCANCODE_KP_MULTIPLY -> Key.Keypad_Multiply
        SDL_SCANCODE_KP_DIVIDE -> Key.Keypad_Divide
        SDL_SCANCODE_KP_ENTER -> Key.Keypad_Enter

        else -> null
    }
}

@OptIn(ExperimentalForeignApi::class)
internal fun Key.ToNativeValue(): SDL_Scancode {
    return when (this) {
        Key.Letter_A -> SDL_SCANCODE_A
        Key.Letter_B -> SDL_SCANCODE_B
        Key.Letter_C -> SDL_SCANCODE_C
        Key.Letter_D -> SDL_SCANCODE_D
        Key.Letter_E -> SDL_SCANCODE_E
        Key.Letter_F -> SDL_SCANCODE_F
        Key.Letter_G -> SDL_SCANCODE_G
        Key.Letter_H -> SDL_SCANCODE_H
        Key.Letter_I -> SDL_SCANCODE_I
        Key.Letter_J -> SDL_SCANCODE_J
        Key.Letter_K -> SDL_SCANCODE_K
        Key.Letter_L -> SDL_SCANCODE_L
        Key.Letter_M -> SDL_SCANCODE_M
        Key.Letter_N -> SDL_SCANCODE_N
        Key.Letter_O -> SDL_SCANCODE_O
        Key.Letter_P -> SDL_SCANCODE_P
        Key.Letter_Q -> SDL_SCANCODE_Q
        Key.Letter_R -> SDL_SCANCODE_R
        Key.Letter_S -> SDL_SCANCODE_S
        Key.Letter_T -> SDL_SCANCODE_T
        Key.Letter_U -> SDL_SCANCODE_U
        Key.Letter_V -> SDL_SCANCODE_V
        Key.Letter_W -> SDL_SCANCODE_W
        Key.Letter_X -> SDL_SCANCODE_X
        Key.Letter_Y -> SDL_SCANCODE_Y
        Key.Letter_Z -> SDL_SCANCODE_Z

        Key.Digit_0 -> SDL_SCANCODE_0
        Key.Digit_1 -> SDL_SCANCODE_1
        Key.Digit_2 -> SDL_SCANCODE_2
        Key.Digit_3 -> SDL_SCANCODE_3
        Key.Digit_4 -> SDL_SCANCODE_4
        Key.Digit_5 -> SDL_SCANCODE_5
        Key.Digit_6 -> SDL_SCANCODE_6
        Key.Digit_7 -> SDL_SCANCODE_7
        Key.Digit_8 -> SDL_SCANCODE_8
        Key.Digit_9 -> SDL_SCANCODE_9

        Key.Up -> SDL_SCANCODE_UP
        Key.Down -> SDL_SCANCODE_DOWN
        Key.Left -> SDL_SCANCODE_LEFT
        Key.Right -> SDL_SCANCODE_RIGHT

        Key.Space -> SDL_SCANCODE_SPACE
        Key.Backspace -> SDL_SCANCODE_BACKSPACE
        Key.Delete -> SDL_SCANCODE_DELETE
        Key.Enter -> SDL_SCANCODE_RETURN
        Key.Tab -> SDL_SCANCODE_TAB
        Key.Escape -> SDL_SCANCODE_ESCAPE

        Key.LeftAlt -> SDL_SCANCODE_LALT
        Key.LeftControl -> SDL_SCANCODE_LCTRL
        Key.LeftShift -> SDL_SCANCODE_LSHIFT

        Key.RightAlt -> SDL_SCANCODE_RALT
        Key.RightControl -> SDL_SCANCODE_RCTRL
        Key.RightShift -> SDL_SCANCODE_RSHIFT

        Key.CapsLock -> SDL_SCANCODE_CAPSLOCK
        Key.NumLock -> SDL_SCANCODE_NUMLOCKCLEAR

        Key.F1 -> SDL_SCANCODE_F1
        Key.F2 -> SDL_SCANCODE_F2
        Key.F3 -> SDL_SCANCODE_F3
        Key.F4 -> SDL_SCANCODE_F4
        Key.F5 -> SDL_SCANCODE_F5
        Key.F6 -> SDL_SCANCODE_F6
        Key.F7 -> SDL_SCANCODE_F7
        Key.F8 -> SDL_SCANCODE_F8
        Key.F9 -> SDL_SCANCODE_F9
        Key.F10 -> SDL_SCANCODE_F10
        Key.F11 -> SDL_SCANCODE_F11
        Key.F12 -> SDL_SCANCODE_F12

        Key.Keypad_0 -> SDL_SCANCODE_KP_0
        Key.Keypad_1 -> SDL_SCANCODE_KP_1
        Key.Keypad_2 -> SDL_SCANCODE_KP_2
        Key.Keypad_3 -> SDL_SCANCODE_KP_3
        Key.Keypad_4 -> SDL_SCANCODE_KP_4
        Key.Keypad_5 -> SDL_SCANCODE_KP_5
        Key.Keypad_6 -> SDL_SCANCODE_KP_6
        Key.Keypad_7 -> SDL_SCANCODE_KP_7
        Key.Keypad_8 -> SDL_SCANCODE_KP_8
        Key.Keypad_9 -> SDL_SCANCODE_KP_9
        Key.Keypad_Decimal -> SDL_SCANCODE_KP_DECIMAL
        Key.Keypad_Plus -> SDL_SCANCODE_KP_PLUS
        Key.Keypad_Minus -> SDL_SCANCODE_KP_MINUS
        Key.Keypad_Multiply -> SDL_SCANCODE_KP_MULTIPLY
        Key.Keypad_Divide -> SDL_SCANCODE_KP_DIVIDE
        Key.Keypad_Enter -> SDL_SCANCODE_KP_ENTER
    }
}

// GamepadButton
@OptIn(ExperimentalForeignApi::class)
internal fun GamepadButton.Companion.FromNativeValue(value: Int): GamepadButton? {
    return when (value) {
        SDL_GAMEPAD_BUTTON_DPAD_LEFT -> GamepadButton.Left
        SDL_GAMEPAD_BUTTON_DPAD_RIGHT -> GamepadButton.Right
        SDL_GAMEPAD_BUTTON_DPAD_UP -> GamepadButton.Up
        SDL_GAMEPAD_BUTTON_DPAD_DOWN -> GamepadButton.Down

        SDL_GAMEPAD_BUTTON_SOUTH -> GamepadButton.South
        SDL_GAMEPAD_BUTTON_EAST -> GamepadButton.East
        SDL_GAMEPAD_BUTTON_WEST -> GamepadButton.West
        SDL_GAMEPAD_BUTTON_NORTH -> GamepadButton.North

        SDL_GAMEPAD_BUTTON_LEFT_STICK -> GamepadButton.LeftStick
        SDL_GAMEPAD_BUTTON_RIGHT_STICK -> GamepadButton.RightStick

        SDL_GAMEPAD_BUTTON_LEFT_SHOULDER -> GamepadButton.LeftShoulder
        SDL_GAMEPAD_BUTTON_RIGHT_SHOULDER -> GamepadButton.RightShoulder

        SDL_GAMEPAD_BUTTON_LEFT_PADDLE1 -> GamepadButton.LeftPaddle_1
        SDL_GAMEPAD_BUTTON_RIGHT_PADDLE1 -> GamepadButton.RightPaddle_1
        SDL_GAMEPAD_BUTTON_LEFT_PADDLE2 -> GamepadButton.LeftPaddle_2
        SDL_GAMEPAD_BUTTON_RIGHT_PADDLE2 -> GamepadButton.RightPaddle_2

        SDL_GAMEPAD_BUTTON_START -> GamepadButton.Start
        SDL_GAMEPAD_BUTTON_BACK -> GamepadButton.Back
        SDL_GAMEPAD_BUTTON_GUIDE -> GamepadButton.Guide

        SDL_GAMEPAD_BUTTON_TOUCHPAD -> GamepadButton.Touchpad

        SDL_GAMEPAD_BUTTON_MISC1 -> GamepadButton.Misc_1
        SDL_GAMEPAD_BUTTON_MISC2 -> GamepadButton.Misc_2
        SDL_GAMEPAD_BUTTON_MISC3 -> GamepadButton.Misc_3
        SDL_GAMEPAD_BUTTON_MISC4 -> GamepadButton.Misc_4
        SDL_GAMEPAD_BUTTON_MISC5 -> GamepadButton.Misc_5
        SDL_GAMEPAD_BUTTON_MISC6 -> GamepadButton.Misc_6
        else -> null
    }
}

@OptIn(ExperimentalForeignApi::class)
internal fun GamepadButton.ToNativeValue(): Int {
    return when (this) {
        GamepadButton.Left -> SDL_GAMEPAD_BUTTON_DPAD_LEFT
        GamepadButton.Right -> SDL_GAMEPAD_BUTTON_DPAD_RIGHT
        GamepadButton.Up -> SDL_GAMEPAD_BUTTON_DPAD_UP
        GamepadButton.Down -> SDL_GAMEPAD_BUTTON_DPAD_DOWN

        GamepadButton.South -> SDL_GAMEPAD_BUTTON_SOUTH
        GamepadButton.East -> SDL_GAMEPAD_BUTTON_EAST
        GamepadButton.West -> SDL_GAMEPAD_BUTTON_WEST
        GamepadButton.North -> SDL_GAMEPAD_BUTTON_NORTH

        GamepadButton.LeftStick -> SDL_GAMEPAD_BUTTON_LEFT_STICK
        GamepadButton.RightStick -> SDL_GAMEPAD_BUTTON_RIGHT_STICK

        GamepadButton.LeftShoulder -> SDL_GAMEPAD_BUTTON_LEFT_SHOULDER
        GamepadButton.RightShoulder -> SDL_GAMEPAD_BUTTON_RIGHT_SHOULDER

        GamepadButton.LeftPaddle_1 -> SDL_GAMEPAD_BUTTON_LEFT_PADDLE1
        GamepadButton.RightPaddle_1 -> SDL_GAMEPAD_BUTTON_RIGHT_PADDLE1
        GamepadButton.LeftPaddle_2 -> SDL_GAMEPAD_BUTTON_LEFT_PADDLE2
        GamepadButton.RightPaddle_2 -> SDL_GAMEPAD_BUTTON_RIGHT_PADDLE2

        GamepadButton.Start -> SDL_GAMEPAD_BUTTON_START
        GamepadButton.Back -> SDL_GAMEPAD_BUTTON_BACK
        GamepadButton.Guide -> SDL_GAMEPAD_BUTTON_GUIDE

        GamepadButton.Touchpad -> SDL_GAMEPAD_BUTTON_TOUCHPAD

        GamepadButton.Misc_1 -> SDL_GAMEPAD_BUTTON_MISC1
        GamepadButton.Misc_2 -> SDL_GAMEPAD_BUTTON_MISC2
        GamepadButton.Misc_3 -> SDL_GAMEPAD_BUTTON_MISC3
        GamepadButton.Misc_4 -> SDL_GAMEPAD_BUTTON_MISC4
        GamepadButton.Misc_5 -> SDL_GAMEPAD_BUTTON_MISC5
        GamepadButton.Misc_6 -> SDL_GAMEPAD_BUTTON_MISC6
    }
}

// GamepadAxis
@OptIn(ExperimentalForeignApi::class)
internal fun GamepadAxis.Companion.FromNativeValue(value: Int): GamepadAxis? {
    return when (value) {
        SDL_GAMEPAD_AXIS_LEFTX -> GamepadAxis.LeftX
        SDL_GAMEPAD_AXIS_LEFTY -> GamepadAxis.LeftY
        SDL_GAMEPAD_AXIS_RIGHTX -> GamepadAxis.RightX
        SDL_GAMEPAD_AXIS_RIGHTY -> GamepadAxis.RightY
        SDL_GAMEPAD_AXIS_LEFT_TRIGGER -> GamepadAxis.LeftTrigger
        SDL_GAMEPAD_AXIS_RIGHT_TRIGGER -> GamepadAxis.RightTrigger
        else -> null
    }
}

@OptIn(ExperimentalForeignApi::class)
internal fun GamepadAxis.ToNativeValue(): Int {
    return when (this) {
        GamepadAxis.LeftX -> SDL_GAMEPAD_AXIS_LEFTX
        GamepadAxis.LeftY -> SDL_GAMEPAD_AXIS_LEFTY
        GamepadAxis.RightX -> SDL_GAMEPAD_AXIS_RIGHTX
        GamepadAxis.RightY -> SDL_GAMEPAD_AXIS_RIGHTY
        GamepadAxis.LeftTrigger -> SDL_GAMEPAD_AXIS_LEFT_TRIGGER
        GamepadAxis.RightTrigger -> SDL_GAMEPAD_AXIS_RIGHT_TRIGGER
    }
}
