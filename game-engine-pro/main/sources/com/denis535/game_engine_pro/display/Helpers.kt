package com.denis535.game_engine_pro.display

import kotlinx.cinterop.*
import libs.sdl.*

// CursorStyle
@OptIn(ExperimentalForeignApi::class)
internal fun CursorStyle.Companion.FromNativeValue(value: SDL_SystemCursor): CursorStyle? {
    return when (value) {
        SDL_SystemCursor.SDL_SYSTEM_CURSOR_DEFAULT -> CursorStyle.Arrow
        SDL_SystemCursor.SDL_SYSTEM_CURSOR_TEXT -> CursorStyle.Text
        SDL_SystemCursor.SDL_SYSTEM_CURSOR_POINTER -> CursorStyle.Pointer
        SDL_SystemCursor.SDL_SYSTEM_CURSOR_CROSSHAIR -> CursorStyle.Crosshair
        SDL_SystemCursor.SDL_SYSTEM_CURSOR_PROGRESS -> CursorStyle.Progress
        SDL_SystemCursor.SDL_SYSTEM_CURSOR_WAIT -> CursorStyle.Wait
        SDL_SystemCursor.SDL_SYSTEM_CURSOR_NOT_ALLOWED -> CursorStyle.NotAllowed

        SDL_SystemCursor.SDL_SYSTEM_CURSOR_MOVE -> CursorStyle.Move

        SDL_SystemCursor.SDL_SYSTEM_CURSOR_N_RESIZE -> CursorStyle.SingleArrowResize_N
        SDL_SystemCursor.SDL_SYSTEM_CURSOR_S_RESIZE -> CursorStyle.SingleArrowResize_S
        SDL_SystemCursor.SDL_SYSTEM_CURSOR_W_RESIZE -> CursorStyle.SingleArrowResize_W
        SDL_SystemCursor.SDL_SYSTEM_CURSOR_E_RESIZE -> CursorStyle.SingleArrowResize_E

        SDL_SystemCursor.SDL_SYSTEM_CURSOR_NW_RESIZE -> CursorStyle.SingleArrowResize_N_W
        SDL_SystemCursor.SDL_SYSTEM_CURSOR_NE_RESIZE -> CursorStyle.SingleArrowResize_N_E
        SDL_SystemCursor.SDL_SYSTEM_CURSOR_SW_RESIZE -> CursorStyle.SingleArrowResize_S_W
        SDL_SystemCursor.SDL_SYSTEM_CURSOR_SE_RESIZE -> CursorStyle.SingleArrowResize_S_E

        SDL_SystemCursor.SDL_SYSTEM_CURSOR_NS_RESIZE -> CursorStyle.DoubleArrowResize_N_S
        SDL_SystemCursor.SDL_SYSTEM_CURSOR_EW_RESIZE -> CursorStyle.DoubleArrowResize_W_E

        SDL_SystemCursor.SDL_SYSTEM_CURSOR_NWSE_RESIZE -> CursorStyle.DoubleArrowResize_NW_SE
        SDL_SystemCursor.SDL_SYSTEM_CURSOR_NESW_RESIZE -> CursorStyle.DoubleArrowResize_NE_SW

        else -> null
    }
}

@OptIn(ExperimentalForeignApi::class)
internal fun CursorStyle.ToNativeValue(): SDL_SystemCursor {
    return when (this) {
        CursorStyle.Arrow -> SDL_SystemCursor.SDL_SYSTEM_CURSOR_DEFAULT
        CursorStyle.Text -> SDL_SystemCursor.SDL_SYSTEM_CURSOR_TEXT
        CursorStyle.Pointer -> SDL_SystemCursor.SDL_SYSTEM_CURSOR_POINTER
        CursorStyle.Crosshair -> SDL_SystemCursor.SDL_SYSTEM_CURSOR_CROSSHAIR
        CursorStyle.Progress -> SDL_SystemCursor.SDL_SYSTEM_CURSOR_PROGRESS
        CursorStyle.Wait -> SDL_SystemCursor.SDL_SYSTEM_CURSOR_WAIT
        CursorStyle.NotAllowed -> SDL_SystemCursor.SDL_SYSTEM_CURSOR_NOT_ALLOWED

        CursorStyle.Move -> SDL_SystemCursor.SDL_SYSTEM_CURSOR_MOVE

        CursorStyle.SingleArrowResize_N -> SDL_SystemCursor.SDL_SYSTEM_CURSOR_N_RESIZE
        CursorStyle.SingleArrowResize_S -> SDL_SystemCursor.SDL_SYSTEM_CURSOR_S_RESIZE
        CursorStyle.SingleArrowResize_W -> SDL_SystemCursor.SDL_SYSTEM_CURSOR_W_RESIZE
        CursorStyle.SingleArrowResize_E -> SDL_SystemCursor.SDL_SYSTEM_CURSOR_E_RESIZE

        CursorStyle.SingleArrowResize_N_W -> SDL_SystemCursor.SDL_SYSTEM_CURSOR_NW_RESIZE
        CursorStyle.SingleArrowResize_N_E -> SDL_SystemCursor.SDL_SYSTEM_CURSOR_NE_RESIZE
        CursorStyle.SingleArrowResize_S_W -> SDL_SystemCursor.SDL_SYSTEM_CURSOR_SW_RESIZE
        CursorStyle.SingleArrowResize_S_E -> SDL_SystemCursor.SDL_SYSTEM_CURSOR_SE_RESIZE

        CursorStyle.DoubleArrowResize_N_S -> SDL_SystemCursor.SDL_SYSTEM_CURSOR_NS_RESIZE
        CursorStyle.DoubleArrowResize_W_E -> SDL_SystemCursor.SDL_SYSTEM_CURSOR_EW_RESIZE

        CursorStyle.DoubleArrowResize_NW_SE -> SDL_SystemCursor.SDL_SYSTEM_CURSOR_NWSE_RESIZE
        CursorStyle.DoubleArrowResize_NE_SW -> SDL_SystemCursor.SDL_SYSTEM_CURSOR_NESW_RESIZE
    }
}
