package com.denis535.game_engine_pro

import com.denis535.game_engine_pro.audio.*
import com.denis535.game_engine_pro.display.*
import com.denis535.game_engine_pro.input.*
import com.denis535.game_engine_pro.utils.*
import com.denis535.game_engine_pro.video.*
import kotlinx.cinterop.*
import sdl.*

public open class ClientEngine : Engine {

    public val Cursor: Cursor
        get() {
            check(!this.IsClosed)
            return field
        }
    public var Window: Window? = null
        get() {
            check(!this.IsClosed)
            return field
        }
        set(value) {
            check(!this.IsClosed)
            field = value
        }

    public var Video: VideoEngine? = null
        get() {
            check(!this.IsClosed)
            return field
        }
        set(value) {
            check(!this.IsClosed)
            field = value
        }
    public var Audio: AudioEngine? = null
        get() {
            check(!this.IsClosed)
            return field
        }
        set(value) {
            check(!this.IsClosed)
            field = value
        }

    public var Touchscreen: Touchscreen? = null
        get() {
            check(!this.IsClosed)
            return field
        }
        set(value) {
            check(!this.IsClosed)
            field = value
        }
    public var Mouse: Mouse? = null
        get() {
            check(!this.IsClosed)
            return field
        }
        set(value) {
            check(!this.IsClosed)
            field = value
        }
    public var Keyboard: Keyboard? = null
        get() {
            check(!this.IsClosed)
            return field
        }
        set(value) {
            check(!this.IsClosed)
            field = value
        }
    public var Gamepads: List<Gamepad>? = null
        get() {
            check(!this.IsClosed)
            return field
        }
        set(value) {
            check(!this.IsClosed)
            field = value
        }

    public var Content: Content? = null
        get() {
            check(!this.IsClosed)
            return field
        }
        set(value) {
            check(!this.IsClosed)
            field = value
        }
    public var Storage: Storage? = null
        get() {
            check(!this.IsClosed)
            return field
        }
        set(value) {
            check(!this.IsClosed)
            field = value
        }

    @OptIn(ExperimentalForeignApi::class)
    public constructor(manifest: Manifest) : super(manifest) {
        SDL_Init(SDL_INIT_VIDEO or SDL_INIT_SENSOR or SDL_INIT_GAMEPAD).SDL_CheckSuccess()
        this.Cursor = Cursor()
        this.Window = null
        this.Video = null
        this.Audio = null
        this.Touchscreen = null
        this.Mouse = null
        this.Keyboard = null
        this.Gamepads = null
        this.Content = null
        this.Storage = null
    }

    public override fun close() {
        check(!this.IsClosed)
        check(!this.IsRunning)
        this.Storage?.close()
        this.Content?.close()
        this.Gamepads?.asReversed()?.forEach { it.close() }
        this.Keyboard?.close()
        this.Mouse?.close()
        this.Touchscreen?.close()
        this.Audio?.close()
        this.Video?.close()
        this.Window?.close()
        this.Cursor.close()
        super.close()
    }

    protected override fun OnStart() {
        super.OnStart()
        this.Video?.OnStart()
        this.Audio?.OnStart()
    }

    protected override fun OnStop() {
        this.Audio?.OnStop()
        this.Video?.OnStop()
        super.OnStop()
    }

    protected override fun OnFrameBegin() {
        super.OnFrameBegin()
        this.Video?.OnFrameBegin()
        this.Audio?.OnFrameBegin()
    }

    @OptIn(ExperimentalForeignApi::class)
    protected override fun OnEvent(event: CPointer<SDL_Event>) {
        super.OnEvent(event)
        when (event.pointed.type) {
            // Window
            SDL_EVENT_WINDOW_SHOWN -> {
                val evt = event.pointed.window
                val timestamp = Frame.Time
                val windowID = evt.windowID
                if (windowID == this.Window?.NativeWindowID) {
                    val event = WindowEvent(timestamp, windowID)
                    this.Window?.OnShownCallback?.invoke(event)
                }
            }
            SDL_EVENT_WINDOW_HIDDEN -> {
                val evt = event.pointed.window
                val timestamp = Frame.Time
                val windowID = evt.windowID
                if (windowID == this.Window?.NativeWindowID) {
                    val event = WindowEvent(timestamp, windowID)
                    this.Window?.OnHiddenCallback?.invoke(event)
                }
            }
            SDL_EVENT_WINDOW_MOVED -> {
                val evt = event.pointed.window
                val timestamp = Frame.Time
                val windowID = evt.windowID
                if (windowID == this.Window?.NativeWindowID) {
                    val event = WindowEvent(timestamp, windowID)
                    this.Window?.OnMovedCallback?.invoke(event)
                }
            }
            SDL_EVENT_WINDOW_RESIZED -> {
                val evt = event.pointed.window
                val timestamp = Frame.Time
                val windowID = evt.windowID
                if (windowID == this.Window?.NativeWindowID) {
                    val event = WindowEvent(timestamp, windowID)
                    this.Window?.OnResizedCallback?.invoke(event)
                }
            }
            SDL_EVENT_WINDOW_PIXEL_SIZE_CHANGED -> {
                val evt = event.pointed.window
                val timestamp = Frame.Time
                val windowID = evt.windowID
                if (windowID == this.Window?.NativeWindowID) {
                    val event = WindowEvent(timestamp, windowID)
                    this.Window?.OnPixelSizeChangedCallback?.invoke(event)
                }
            }
            SDL_EVENT_WINDOW_MINIMIZED -> {
                val evt = event.pointed.window
                val timestamp = Frame.Time
                val windowID = evt.windowID
                if (windowID == this.Window?.NativeWindowID) {
                    val event = WindowEvent(timestamp, windowID)
                    this.Window?.OnMinimizedCallback?.invoke(event)
                }
            }
            SDL_EVENT_WINDOW_MAXIMIZED -> {
                val evt = event.pointed.window
                val timestamp = Frame.Time
                val windowID = evt.windowID
                if (windowID == this.Window?.NativeWindowID) {
                    val event = WindowEvent(timestamp, windowID)
                    this.Window?.OnMaximizedCallback?.invoke(event)
                }
            }
            SDL_EVENT_WINDOW_RESTORED -> {
                val evt = event.pointed.window
                val timestamp = Frame.Time
                val windowID = evt.windowID
                if (windowID == this.Window?.NativeWindowID) {
                    val event = WindowEvent(timestamp, windowID)
                    this.Window?.OnRestoredCallback?.invoke(event)
                }
            }
            SDL_EVENT_WINDOW_EXPOSED -> {
                val evt = event.pointed.window
                val timestamp = Frame.Time
                val windowID = evt.windowID
                if (windowID == this.Window?.NativeWindowID) {
                    val event = WindowEvent(timestamp, windowID)
                    this.Window?.OnExposedCallback?.invoke(event)
                }
            }
            SDL_EVENT_WINDOW_OCCLUDED -> {
                val evt = event.pointed.window
                val timestamp = Frame.Time
                val windowID = evt.windowID
                if (windowID == this.Window?.NativeWindowID) {
                    val event = WindowEvent(timestamp, windowID)
                    this.Window?.OnOccludedCallback?.invoke(event)
                }
            }
            SDL_EVENT_WINDOW_ENTER_FULLSCREEN -> {
                val evt = event.pointed.window
                val timestamp = Frame.Time
                val windowID = evt.windowID
                if (windowID == this.Window?.NativeWindowID) {
                    val event = WindowEvent(timestamp, windowID)
                    this.Window?.OnEnterFullScreenCallback?.invoke(event)
                }
            }
            SDL_EVENT_WINDOW_LEAVE_FULLSCREEN -> {
                val evt = event.pointed.window
                val timestamp = Frame.Time
                val windowID = evt.windowID
                if (windowID == this.Window?.NativeWindowID) {
                    val event = WindowEvent(timestamp, windowID)
                    this.Window?.OnLeaveFullScreenCallback?.invoke(event)
                }
            }

            // Window
            SDL_EVENT_WINDOW_MOUSE_ENTER -> {
                val evt = event.pointed.window
                val timestamp = Frame.Time
                val windowID = evt.windowID
                if (windowID == this.Window?.NativeWindowID) {
                    val event = MouseFocusEvent(timestamp, windowID, true)
                    this.Window?.OnMouseFocusCallback?.invoke(event)
                }
            }
            SDL_EVENT_WINDOW_MOUSE_LEAVE -> {
                val evt = event.pointed.window
                val timestamp = Frame.Time
                val windowID = evt.windowID
                if (windowID == this.Window?.NativeWindowID) {
                    val event = MouseFocusEvent(timestamp, windowID, false)
                    this.Window?.OnMouseFocusCallback?.invoke(event)
                }
            }
            SDL_EVENT_WINDOW_FOCUS_GAINED -> {
                val evt = event.pointed.window
                val timestamp = Frame.Time
                val windowID = evt.windowID
                if (windowID == this.Window?.NativeWindowID) {
                    val event = InputFocusEvent(timestamp, windowID, true)
                    this.Window?.OnInputFocusCallback?.invoke(event)
                }
            }
            SDL_EVENT_WINDOW_FOCUS_LOST -> {
                val evt = event.pointed.window
                val timestamp = Frame.Time
                val windowID = evt.windowID
                if (windowID == this.Window?.NativeWindowID) {
                    val event = InputFocusEvent(timestamp, windowID, false)
                    this.Window?.OnInputFocusCallback?.invoke(event)
                }
            }

            // Window
            SDL_EVENT_WINDOW_CLOSE_REQUESTED -> {
                val evt = event.pointed.window
                val timestamp = Frame.Time
                val windowID = evt.windowID
                if (windowID == this.Window?.NativeWindowID) {
                    val event = WindowEvent(timestamp, windowID)
                    this.IsRunning = false
                    this.Window?.OnCloseRequestedCallback?.invoke(event)
                }
            }
            SDL_EVENT_WINDOW_DESTROYED -> {
                val evt = event.pointed.window
                val timestamp = Frame.Time
                val windowID = evt.windowID
                if (windowID == this.Window?.NativeWindowID) {
                    val event = WindowEvent(timestamp, windowID)
                    this.IsRunning = false
                    this.Window?.OnDestroyedCallback?.invoke(event)
                }
            }

            // Touchscreen
            SDL_EVENT_FINGER_DOWN -> {
                val evt = event.pointed.tfinger
                val timestamp = Frame.Time
                val windowID = evt.windowID
                val nativeDeviceID = evt.touchID
                val id = evt.fingerID
                val x = evt.x
                val y = evt.y
                val pressure = evt.pressure
                if (windowID == this.Window?.NativeWindowID) {
                    if (nativeDeviceID == this.Touchscreen?.NativeDeviceID) {
                        val event = TouchEvent(timestamp, windowID, nativeDeviceID, id, TouchState.Begin, Point2(x, y), Delta2(0f, 0f), pressure)
                        this.Touchscreen?.OnTouchCallback?.invoke(event)
                    }
                }
            }
            SDL_EVENT_FINGER_MOTION -> {
                val evt = event.pointed.tfinger
                val timestamp = Frame.Time
                val windowID = evt.windowID
                val nativeDeviceID = evt.touchID
                val id = evt.fingerID
                val x = evt.x
                val y = evt.y
                val deltaX = evt.dx
                val deltaY = evt.dy
                val pressure = evt.pressure
                if (windowID == this.Window?.NativeWindowID) {
                    if (nativeDeviceID == this.Touchscreen?.NativeDeviceID) {
                        val event = TouchEvent(timestamp, windowID, nativeDeviceID, id, TouchState.Changed, Point2(x, y), Delta2(deltaX, deltaY), pressure)
                        this.Touchscreen?.OnTouchCallback?.invoke(event)
                    }
                }
            }
            SDL_EVENT_FINGER_UP -> {
                val evt = event.pointed.tfinger
                val timestamp = Frame.Time
                val windowID = evt.windowID
                val nativeDeviceID = evt.touchID
                val id = evt.fingerID
                val x = evt.x
                val y = evt.y
                val pressure = evt.pressure
                if (windowID == this.Window?.NativeWindowID) {
                    if (nativeDeviceID == this.Touchscreen?.NativeDeviceID) {
                        val event = TouchEvent(timestamp, windowID, nativeDeviceID, id, TouchState.End, Point2(x, y), Delta2(0f, 0f), pressure)
                        this.Touchscreen?.OnTouchCallback?.invoke(event)
                    }
                }
            }
            SDL_EVENT_FINGER_CANCELED -> {
                val evt = event.pointed.tfinger
                val timestamp = Frame.Time
                val windowID = evt.windowID
                val nativeDeviceID = evt.touchID
                val id = evt.fingerID
                val x = evt.x
                val y = evt.y
                val pressure = evt.pressure
                if (windowID == this.Window?.NativeWindowID) {
                    if (nativeDeviceID == this.Touchscreen?.NativeDeviceID) {
                        val event = TouchEvent(timestamp, windowID, nativeDeviceID, id, TouchState.Canceled, Point2(x, y), Delta2(0f, 0f), pressure)
                        this.Touchscreen?.OnTouchCallback?.invoke(event)
                    }
                }
            }

            // Touchscreen
            SDL_EVENT_PINCH_BEGIN -> {
                val evt = event.pointed.pinch
                val timestamp = Frame.Time
                val windowID = evt.windowID
                val value = evt.scale
                if (windowID == this.Window?.NativeWindowID) {
                    val event = ZoomEvent(timestamp, windowID, ZoomState.Begin, value)
                    this.Touchscreen?.OnZoomCallback?.invoke(event)
                }
            }
            SDL_EVENT_PINCH_UPDATE -> {
                val evt = event.pointed.pinch
                val timestamp = Frame.Time
                val windowID = evt.windowID
                val value = evt.scale
                if (windowID == this.Window?.NativeWindowID) {
                    val event = ZoomEvent(timestamp, windowID, ZoomState.Changed, value)
                    this.Touchscreen?.OnZoomCallback?.invoke(event)
                }
            }
            SDL_EVENT_PINCH_END -> {
                val evt = event.pointed.pinch
                val timestamp = Frame.Time
                val windowID = evt.windowID
                val value = evt.scale
                if (windowID == this.Window?.NativeWindowID) {
                    val event = ZoomEvent(timestamp, windowID, ZoomState.End, value)
                    this.Touchscreen?.OnZoomCallback?.invoke(event)
                }
            }

            // Mouse
            SDL_EVENT_MOUSE_MOTION -> {
                val evt = event.pointed.motion
                val timestamp = Frame.Time
                val windowID = evt.windowID
                val nativeDeviceID = evt.which
                val x = evt.x
                val y = evt.y
                val deltaX = evt.xrel
                val deltaY = evt.yrel
                if (windowID == this.Window?.NativeWindowID) {
                    val event = MouseMoveEvent(timestamp, windowID, nativeDeviceID, Point2(x, y), Delta2(deltaX, deltaY))
                    this.Mouse?.OnMoveCallback?.invoke(event)
                }
            }
            SDL_EVENT_MOUSE_BUTTON_DOWN, SDL_EVENT_MOUSE_BUTTON_UP -> {
                val evt = event.pointed.button
                val timestamp = Frame.Time
                val windowID = evt.windowID
                val nativeDeviceID = evt.which
                val button = MouseButton.FromNativeValue(evt.button.toInt())
                val isPressed = evt.down
                val clickCount = evt.clicks.toInt()
                if (windowID == this.Window?.NativeWindowID) {
                    if (button != null) {
                        val event = MouseButtonEvent(timestamp, windowID, nativeDeviceID, button, isPressed, clickCount)
                        this.Mouse?.OnButtonCallback?.invoke(event)
                    }
                }
            }
            SDL_EVENT_MOUSE_WHEEL -> {
                val evt = event.pointed.wheel
                val timestamp = Frame.Time
                val windowID = evt.windowID
                val nativeDeviceID = evt.which
                val scrollX: Float
                val scrollY: Float
                val integerScrollX: Int
                val integerScrollY: Int
                if (evt.direction == SDL_MouseWheelDirection.SDL_MOUSEWHEEL_NORMAL) {
                    scrollX = evt.x
                    scrollY = evt.y
                    integerScrollX = evt.integer_x
                    integerScrollY = evt.integer_y
                } else {
                    scrollX = -evt.x
                    scrollY = -evt.y
                    integerScrollX = -evt.integer_x
                    integerScrollY = -evt.integer_y
                }
                if (windowID == this.Window?.NativeWindowID) {
                    val event = MouseScrollEvent(timestamp, windowID, nativeDeviceID, Delta2(scrollX, scrollY), Delta2I(integerScrollX, integerScrollY))
                    this.Mouse?.OnScrollCallback?.invoke(event)
                }
            }

            // Keyboard
            SDL_EVENT_KEY_DOWN, SDL_EVENT_KEY_UP -> {
                val evt = event.pointed.key
                val timestamp = Frame.Time
                val windowID = evt.windowID
                val nativeDeviceID = evt.which
                val key = Key.FromNativeValue(evt.scancode)
                val isPressed = evt.down
                val isRepeated = evt.repeat
                if (windowID == this.Window?.NativeWindowID) {
                    if (key != null) {
                        val event = KeyEvent(timestamp, windowID, nativeDeviceID, key, isPressed, isRepeated)
                        this.Keyboard?.OnKeyCallback?.invoke(event)
                    }
                }
            }
            SDL_EVENT_TEXT_INPUT -> {
                val evt = event.pointed.text
                val timestamp = Frame.Time
                val windowID = evt.windowID
                val value = evt.text?.toKString()
                if (windowID == this.Window?.NativeWindowID) {
                    if (value != null) {
                        val event = TextEvent(timestamp, windowID, value)
                        this.Keyboard?.OnTextCallback?.invoke(event)
                    }
                }
            }

            // Gamepad
            SDL_EVENT_GAMEPAD_ADDED -> {
                val evt = event.pointed.gdevice
                val nativeDeviceID = evt.which
                this.Gamepads?.also { gamepads ->
                    if (!gamepads.any { it.NativeDeviceID == nativeDeviceID }) {
                        val gamepad = gamepads.getOrNull(SDL_GetGamepadPlayerIndexForID(nativeDeviceID))?.takeIf { it.NativeDevice == null } ?: gamepads.firstOrNull { it.NativeDevice == null }
                        if (gamepad != null) {
                            val nativeDevice = SDL_OpenGamepad(nativeDeviceID)
                            if (nativeDevice != null) {
                                gamepad.NativeDevice = nativeDevice
                                SDL_SetGamepadPlayerIndex(nativeDevice, gamepads.indexOf(gamepad))
                            }
                        }
                    }
                }
            }
            SDL_EVENT_GAMEPAD_REMOVED -> {
                val evt = event.pointed.gdevice
                val nativeDeviceID = evt.which
                val gamepad = this.Gamepads?.firstOrNull { it.NativeDeviceID == nativeDeviceID }
                if (gamepad != null) {
                    SDL_CloseGamepad(gamepad.NativeDevice)
                    gamepad.NativeDevice = null
                }
            }

            // Gamepad
            SDL_EVENT_GAMEPAD_BUTTON_DOWN, SDL_EVENT_GAMEPAD_BUTTON_UP -> {
                val evt = event.pointed.gbutton
                val timestamp = Frame.Time
                val nativeDeviceID = evt.which
                val gamepad = this.Gamepads?.firstOrNull { it.NativeDeviceID == nativeDeviceID }
                val button = GamepadButton.FromNativeValue(evt.button.toInt())
                val isPressed = evt.down
                if (gamepad != null) {
                    if (button != null) {
                        val event = GamepadButtonEvent(timestamp, nativeDeviceID, button, isPressed)
                        gamepad.OnButtonCallback?.invoke(event)
                    }
                }
            }
            SDL_EVENT_GAMEPAD_AXIS_MOTION -> {
                val evt = event.pointed.gaxis
                val timestamp = Frame.Time
                val nativeDeviceID = evt.which
                val gamepad = this.Gamepads?.firstOrNull { it.NativeDeviceID == nativeDeviceID }
                val axis = GamepadAxis.FromNativeValue(evt.axis.toInt())
                val value = run {
                    val value = evt.value
                    if (value < 0) {
                        -value.toFloat() / SDL_JOYSTICK_AXIS_MIN.toFloat()
                    } else {
                        value.toFloat() / SDL_JOYSTICK_AXIS_MAX.toFloat()
                    }
                }
                if (gamepad != null) {
                    if (axis != null) {
                        val event = GamepadAxisEvent(timestamp, nativeDeviceID, axis, value)
                        gamepad.OnAxisCallback?.invoke(event)
                    }
                }
            }
        }
    }

    protected override fun OnFixedUpdate() {
        super.OnFixedUpdate()
    }

    protected override fun OnUpdate() {
        super.OnUpdate()
//        this.Content?.Process()
    }

    protected override fun OnFrameEnd() {
        this.Audio?.OnFrameEnd()
        this.Video?.OnFrameEnd()
        super.OnFrameEnd()
    }

}
