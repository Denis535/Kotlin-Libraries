package com.denis535.game_engine_pro.display

import cnames.structs.*
import com.denis535.game_engine_pro.*
import kotlin.experimental.*
import kotlinx.cinterop.*
import sdl.*

public class Window : AutoCloseable {

    public var IsClosed: Boolean = false
        private set

    @OptIn(ExperimentalForeignApi::class)
    public val NativeWindow: CPointer<SDL_Window>
        get() {
            check(!this.IsClosed)
            return field
        }
    @OptIn(ExperimentalForeignApi::class)
    public val NativeWindowID: UInt
        get() {
            check(!this.IsClosed)
            return SDL_GetWindowID(this.NativeWindow).SDL_CheckSuccess()
        }

    @OptIn(ExperimentalForeignApi::class)
    public val Display: Display
        get() {
            check(!this.IsClosed)
            return Display(SDL_GetDisplayForWindow(this.NativeWindow).SDL_CheckSuccess())
        }

    @OptIn(ExperimentalForeignApi::class)
    public val IsHdrEnabled: Boolean
        get() {
            check(!this.IsClosed)
            val props = SDL_GetWindowProperties(this.NativeWindow).SDL_CheckSuccess()
            return SDL_GetBooleanProperty(props, SDL_PROP_WINDOW_HDR_ENABLED_BOOLEAN, false)
        }
    @OptIn(ExperimentalForeignApi::class)
    public val SdrWhite: Float
        get() {
            check(!this.IsClosed)
            val props = SDL_GetWindowProperties(this.NativeWindow).SDL_CheckSuccess()
            return SDL_GetFloatProperty(props, SDL_PROP_WINDOW_SDR_WHITE_LEVEL_FLOAT, 1.0f)
        }
    @OptIn(ExperimentalForeignApi::class)
    public val HdrHeadRoom: Float
        get() {
            check(!this.IsClosed)
            val props = SDL_GetWindowProperties(this.NativeWindow).SDL_CheckSuccess()
            return SDL_GetFloatProperty(props, SDL_PROP_WINDOW_HDR_HEADROOM_FLOAT, 1.0f)
        }

    @OptIn(ExperimentalForeignApi::class)
    public var Title: String
        get() {
            check(!this.IsClosed)
            return SDL_GetWindowTitle(this.NativeWindow).SDL_CheckSuccess().toKString()
        }
        set(value) {
            check(!this.IsClosed)
            SDL_SetWindowTitle(this.NativeWindow, value).SDL_CheckSuccess()
        }

    @OptIn(ExperimentalForeignApi::class)
    public var IsShown: Boolean
        get() {
            check(!this.IsClosed)
            val flags = SDL_GetWindowFlags(this.NativeWindow).SDL_CheckSuccess()
            return flags and SDL_WINDOW_HIDDEN == 0UL
        }
        set(value) {
            check(!this.IsClosed)
            if (value) SDL_ShowWindow(this.NativeWindow).SDL_CheckSuccess()
            else SDL_HideWindow(this.NativeWindow).SDL_CheckSuccess()
        }

    @OptIn(ExperimentalForeignApi::class)
    public var IsMinimized: Boolean
        get() {
            check(!this.IsClosed)
            val flags = SDL_GetWindowFlags(this.NativeWindow).SDL_CheckSuccess()
            return flags and SDL_WINDOW_MINIMIZED != 0UL
        }
        set(value) {
            check(!this.IsClosed)
            if (value) {
                SDL_MinimizeWindow(this.NativeWindow)
            } else {
                SDL_RestoreWindow(this.NativeWindow)
            }
        }
    @OptIn(ExperimentalForeignApi::class)
    public var IsMaximized: Boolean
        get() {
            check(!this.IsClosed)
            val flags = SDL_GetWindowFlags(this.NativeWindow).SDL_CheckSuccess()
            return flags and SDL_WINDOW_MAXIMIZED != 0UL
        }
        set(value) {
            check(!this.IsClosed)
            if (value) {
                SDL_MaximizeWindow(this.NativeWindow)
            } else {
                SDL_RestoreWindow(this.NativeWindow)
            }
        }

    @OptIn(ExperimentalForeignApi::class)
    public val IsOccluded: Boolean
        get() {
            check(!this.IsClosed)
            val flags = SDL_GetWindowFlags(this.NativeWindow)
            return flags and SDL_WINDOW_OCCLUDED != 0UL
        }

    @OptIn(ExperimentalForeignApi::class)
    public var IsFullScreen: Boolean
        get() {
            check(!this.IsClosed)
            val flags = SDL_GetWindowFlags(this.NativeWindow).SDL_CheckSuccess()
            return flags and SDL_WINDOW_FULLSCREEN != 0UL
        }
        set(value) {
            check(!this.IsClosed)
            SDL_SetWindowFullscreen(this.NativeWindow, value).SDL_CheckSuccess()
        }

    @OptIn(ExperimentalForeignApi::class)
    public var IsResizable: Boolean
        get() {
            check(!this.IsClosed)
            val flags = SDL_GetWindowFlags(this.NativeWindow).SDL_CheckSuccess()
            return flags and SDL_WINDOW_RESIZABLE != 0UL
        }
        set(value) {
            check(!this.IsClosed)
            SDL_SetWindowResizable(this.NativeWindow, value).SDL_CheckSuccess()
        }

    @OptIn(ExperimentalForeignApi::class)
    public val IsHighPixelDensity: Boolean
        get() {
            check(!this.IsClosed)
            val flags = SDL_GetWindowFlags(this.NativeWindow).SDL_CheckSuccess()
            return flags and SDL_WINDOW_HIGH_PIXEL_DENSITY != 0UL
        }
    @OptIn(ExperimentalForeignApi::class)
    public val PixelDensity: Float
        get() {
            check(!this.IsClosed)
            return SDL_GetWindowPixelDensity(this@Window.NativeWindow).SDL_CheckSuccess()
        }

    @OptIn(ExperimentalForeignApi::class)
    public var Position: Point2I
        get() {
            check(!this.IsClosed)
            memScoped {
                val x = this.alloc<IntVar>()
                val y = this.alloc<IntVar>()
                SDL_GetWindowPosition(this@Window.NativeWindow, x.ptr, y.ptr).SDL_CheckSuccess()
                return Point2I(x.value, y.value)
            }
        }
        set(value) {
            check(!this.IsClosed)
            SDL_SetWindowPosition(this.NativeWindow, value.X, value.Y).SDL_CheckSuccess()
        }
    @OptIn(ExperimentalForeignApi::class)
    public var Size: Size2I
        get() {
            check(!this.IsClosed)
            memScoped {
                val width = this.alloc<IntVar>()
                val height = this.alloc<IntVar>()
                SDL_GetWindowSize(this@Window.NativeWindow, width.ptr, height.ptr).SDL_CheckSuccess()
                return Size2I(width.value, height.value)
            }
        }
        set(value) {
            check(!this.IsClosed)
            SDL_SetWindowSize(this.NativeWindow, value.Width, value.Height).SDL_CheckSuccess()
        }
    @OptIn(ExperimentalForeignApi::class)
    public val PixelSize: Size2I
        get() {
            check(!this.IsClosed)
            memScoped {
                val width = this.alloc<IntVar>()
                val height = this.alloc<IntVar>()
                SDL_GetWindowSizeInPixels(this@Window.NativeWindow, width.ptr, height.ptr).SDL_CheckSuccess()
                return Size2I(width.value, height.value)
            }
        }

    @OptIn(ExperimentalForeignApi::class)
    public val Api: GraphicsApi?
        get() {
            check(!this.IsClosed)
            val flags = SDL_GetWindowFlags(this@Window.NativeWindow).SDL_CheckSuccess()
            return if (flags and SDL_WINDOW_OPENGL != 0UL) {
                GraphicsApi.OpenGL
            } else if (flags and SDL_WINDOW_VULKAN != 0UL) {
                GraphicsApi.Vulkan
            } else {
                null
            }
        }

//    @OptIn(ExperimentalForeignApi::class)
//    public val IsHdr: Boolean
//        get() {
//            check(!this.IsClosed)
//            memScoped {
//                val stereo = this.alloc<IntVar>()
//                SDL_GL_GetAttribute(SDL_GLAttr.SDL_GL_FLOATBUFFERS, stereo.ptr).SDL_CheckSuccess()
//                return stereo.value != 0
//            }
//        }
//    @OptIn(ExperimentalForeignApi::class)
//    public val IsStereo: Boolean
//        get() {
//            check(!this.IsClosed)
//            memScoped {
//                val stereo = this.alloc<IntVar>()
//                SDL_GL_GetAttribute(SDL_GLAttr.SDL_GL_STEREO, stereo.ptr).SDL_CheckSuccess()
//                return stereo.value != 0
//            }
//        }

    @OptIn(ExperimentalForeignApi::class)
    public val IsMouseCaptured: Boolean
        get() {
            check(!this.IsClosed)
            val flags = SDL_GetWindowFlags(this.NativeWindow).SDL_CheckSuccess()
            return flags and SDL_WINDOW_MOUSE_CAPTURE != 0uL
        }
    @OptIn(ExperimentalForeignApi::class)
    public var IsMouseLocked: Boolean
        get() {
            check(!this.IsClosed)
            return SDL_GetWindowRelativeMouseMode(this.NativeWindow)
        }
        set(value) {
            check(!this.IsClosed)
            SDL_SetWindowRelativeMouseMode(this.NativeWindow, value).SDL_CheckSuccess()
        }
    @OptIn(ExperimentalForeignApi::class)
    public var IsMouseGrabbed: Boolean
        get() {
            check(!this.IsClosed)
            return SDL_GetWindowMouseGrab(this.NativeWindow)
        }
        set(value) {
            check(!this.IsClosed)
            SDL_SetWindowMouseGrab(this.NativeWindow, value).SDL_CheckSuccess()
        }
    @OptIn(ExperimentalForeignApi::class)
    public var IsKeyboardGrabbed: Boolean
        get() {
            check(!this.IsClosed)
            return SDL_GetWindowKeyboardGrab(this.NativeWindow)
        }
        set(value) {
            check(!this.IsClosed)
            SDL_SetWindowKeyboardGrab(this.NativeWindow, value).SDL_CheckSuccess()
        }

    @OptIn(ExperimentalForeignApi::class)
    public var IsTextInputEnabled: Boolean
        get() {
            check(!this.IsClosed)
            return SDL_TextInputActive(this.NativeWindow)
        }
        set(value) {
            check(!this.IsClosed)
            if (value) {
                SDL_StartTextInput(this.NativeWindow).SDL_CheckSuccess()
            } else {
                SDL_StopTextInput(this.NativeWindow).SDL_CheckSuccess()
            }
        }

    @OptIn(ExperimentalForeignApi::class)
    public val HasMouseFocus: Boolean
        get() {
            check(!this.IsClosed)
            val flags = SDL_GetWindowFlags(this.NativeWindow).SDL_CheckSuccess()
            return flags and SDL_WINDOW_MOUSE_FOCUS != 0UL
        }
    @OptIn(ExperimentalForeignApi::class)
    public val HasInputFocus: Boolean
        get() {
            check(!this.IsClosed)
            val flags = SDL_GetWindowFlags(this.NativeWindow).SDL_CheckSuccess()
            return flags and SDL_WINDOW_INPUT_FOCUS != 0UL
        }

    public var OnShownCallback: ((WindowEvent) -> Unit)? = null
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
    public var OnHiddenCallback: ((WindowEvent) -> Unit)? = null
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

    public var OnMinimizedCallback: ((WindowEvent) -> Unit)? = null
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
    public var OnMaximizedCallback: ((WindowEvent) -> Unit)? = null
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
    public var OnRestoredCallback: ((WindowEvent) -> Unit)? = null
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

    public var OnExposedCallback: ((WindowEvent) -> Unit)? = null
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
    public var OnOccludedCallback: ((WindowEvent) -> Unit)? = null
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

    public var OnEnterFullScreenCallback: ((WindowEvent) -> Unit)? = null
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
    public var OnLeaveFullScreenCallback: ((WindowEvent) -> Unit)? = null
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

    public var OnMovedCallback: ((WindowEvent) -> Unit)? = null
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
    public var OnResizedCallback: ((WindowEvent) -> Unit)? = null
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
    public var OnPixelSizeChangedCallback: ((WindowEvent) -> Unit)? = null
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

    public var OnMouseFocusCallback: ((MouseFocusEvent) -> Unit)? = null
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
    public var OnInputFocusCallback: ((InputFocusEvent) -> Unit)? = null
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

    public var OnCloseRequestedCallback: ((WindowEvent) -> Unit)? = null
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
    public var OnDestroyedCallback: ((WindowEvent) -> Unit)? = null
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

    @OptIn(ExperimentalForeignApi::class, ExperimentalNativeApi::class)
    public constructor(
        title: String,
        isFullScreen: Boolean = false,
        isResizable: Boolean = false,
        isHighPixelDensity: Boolean = false,
        width: Int? = 1280,
        height: Int? = 720,
        api: GraphicsApi = GraphicsApi.OpenGL,
        isHdr: Boolean = false,
        isStereo: Boolean = false,
    ) {
        val properties = run {
            val result = SDL_CreateProperties().SDL_CheckSuccess()
            SDL_SetStringProperty(result, SDL_PROP_WINDOW_CREATE_TITLE_STRING, title).SDL_CheckSuccess()
            SDL_SetBooleanProperty(result, SDL_PROP_WINDOW_CREATE_HIDDEN_BOOLEAN, true).SDL_CheckSuccess()
            SDL_SetBooleanProperty(result, SDL_PROP_WINDOW_CREATE_FULLSCREEN_BOOLEAN, isFullScreen).SDL_CheckSuccess()
            SDL_SetBooleanProperty(result, SDL_PROP_WINDOW_CREATE_RESIZABLE_BOOLEAN, isResizable).SDL_CheckSuccess()
            SDL_SetBooleanProperty(result, SDL_PROP_WINDOW_CREATE_HIGH_PIXEL_DENSITY_BOOLEAN, isHighPixelDensity).SDL_CheckSuccess()
            run {
                SDL_SetNumberProperty(result, SDL_PROP_WINDOW_CREATE_X_NUMBER, SDL_WINDOWPOS_CENTERED.toLong()).SDL_CheckSuccess()
                SDL_SetNumberProperty(result, SDL_PROP_WINDOW_CREATE_Y_NUMBER, SDL_WINDOWPOS_CENTERED.toLong()).SDL_CheckSuccess()
                if (width != null) SDL_SetNumberProperty(result, SDL_PROP_WINDOW_CREATE_WIDTH_NUMBER, width.toLong()).SDL_CheckSuccess()
                if (height != null) SDL_SetNumberProperty(result, SDL_PROP_WINDOW_CREATE_HEIGHT_NUMBER, height.toLong()).SDL_CheckSuccess()
            }
            when (api) {
                GraphicsApi.OpenGL -> {
                    SDL_SetBooleanProperty(result, SDL_PROP_WINDOW_CREATE_OPENGL_BOOLEAN, true).SDL_CheckSuccess()
                    SDL_GL_SetAttribute(SDL_GLAttr.SDL_GL_CONTEXT_MAJOR_VERSION, 4).SDL_CheckSuccess()
                    SDL_GL_SetAttribute(SDL_GLAttr.SDL_GL_CONTEXT_MINOR_VERSION, 6).SDL_CheckSuccess()
                    SDL_GL_SetAttribute(SDL_GLAttr.SDL_GL_CONTEXT_PROFILE_MASK, SDL_GL_CONTEXT_PROFILE_CORE).SDL_CheckSuccess()
                    if (isHdr) {
                        SDL_GL_SetAttribute(SDL_GLAttr.SDL_GL_RED_SIZE, 16).SDL_CheckSuccess()
                        SDL_GL_SetAttribute(SDL_GLAttr.SDL_GL_GREEN_SIZE, 16).SDL_CheckSuccess()
                        SDL_GL_SetAttribute(SDL_GLAttr.SDL_GL_BLUE_SIZE, 16).SDL_CheckSuccess()
                        SDL_GL_SetAttribute(SDL_GLAttr.SDL_GL_ALPHA_SIZE, 16).SDL_CheckSuccess()
                        SDL_GL_SetAttribute(SDL_GLAttr.SDL_GL_FLOATBUFFERS, 1).SDL_CheckSuccess()
                    } else {
                        SDL_GL_SetAttribute(SDL_GLAttr.SDL_GL_RED_SIZE, 8).SDL_CheckSuccess()
                        SDL_GL_SetAttribute(SDL_GLAttr.SDL_GL_GREEN_SIZE, 8).SDL_CheckSuccess()
                        SDL_GL_SetAttribute(SDL_GLAttr.SDL_GL_BLUE_SIZE, 8).SDL_CheckSuccess()
                        SDL_GL_SetAttribute(SDL_GLAttr.SDL_GL_ALPHA_SIZE, 0).SDL_CheckSuccess()
                        SDL_GL_SetAttribute(SDL_GLAttr.SDL_GL_FLOATBUFFERS, 0).SDL_CheckSuccess()
                    }
                    if (isStereo) {
                        SDL_GL_SetAttribute(SDL_GLAttr.SDL_GL_STEREO, 1).SDL_CheckSuccess()
                    } else {
                        SDL_GL_SetAttribute(SDL_GLAttr.SDL_GL_STEREO, 0).SDL_CheckSuccess()
                    }
                    if (Platform.isDebugBinary) {
                        SDL_GL_SetAttribute(SDL_GLAttr.SDL_GL_CONTEXT_FLAGS, SDL_GL_CONTEXT_DEBUG_FLAG).SDL_CheckSuccess()
                    }
                }
                GraphicsApi.Vulkan -> {
                    SDL_SetBooleanProperty(result, SDL_PROP_WINDOW_CREATE_VULKAN_BOOLEAN, true).SDL_CheckSuccess()
                }
            }
            result
        }
        try {
            this.NativeWindow = SDL_CreateWindowWithProperties(properties).SDL_CheckSuccess()
            SDL_SetWindowMinimumSize(this.NativeWindow, 320, 240).SDL_CheckSuccess()
        } finally {
            SDL_DestroyProperties(properties)
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    public override fun close() {
        check(!this.IsClosed)
        SDL_DestroyWindow(this.NativeWindow)
        this.IsClosed = true
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun ShowAndRaise() {
        check(!this.IsClosed)
        SDL_ShowWindow(this.NativeWindow).SDL_CheckSuccess()
        SDL_RaiseWindow(this.NativeWindow).SDL_CheckSuccess()
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun Hide() {
        check(!this.IsClosed)
        SDL_HideWindow(this.NativeWindow).SDL_CheckSuccess()
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun RequestClose() {
        check(!this.IsClosed)
        memScoped {
            val event = this.alloc<SDL_Event>()
            event.type = SDL_EVENT_WINDOW_CLOSE_REQUESTED
            event.window.windowID = this@Window.NativeWindowID
            SDL_PushEvent(event.ptr).SDL_CheckSuccess()
        }
    }

}

public enum class GraphicsApi {
    OpenGL,
    Vulkan;
}

public data class WindowEvent(
    public val Timestamp: Double,
    public val WindowID: UInt,
)

public data class MouseFocusEvent(
    public val Timestamp: Double,
    public val WindowID: UInt,
    public val IsFocusGained: Boolean,
)

public data class InputFocusEvent(
    public val Timestamp: Double,
    public val WindowID: UInt,
    public val IsFocusGained: Boolean,
)
