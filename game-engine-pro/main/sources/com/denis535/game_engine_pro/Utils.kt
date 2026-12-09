package com.denis535.game_engine_pro

import kotlinx.cinterop.*
import sdl.*

public object Utils {

    @OptIn(ExperimentalForeignApi::class)
    public val IsMainThread: Boolean
        get() = SDL_IsMainThread().SDL_CheckError()

    @OptIn(ExperimentalForeignApi::class)
    public val BasePath: String?
        get() = SDL_GetBasePath().SDL_CheckError()?.toKString()

    @OptIn(ExperimentalForeignApi::class)
    public fun CheckMainThread() {
        check(SDL_IsMainThread().SDL_CheckError())
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun Delay(durationMS: UInt) {
        SDL_Delay(durationMS).SDL_CheckError()
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun ShowInfoMessage(title: String?, message: String?) {
        SDL_ShowSimpleMessageBox(SDL_MESSAGEBOX_INFORMATION, title, message, null).SDL_CheckError()
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun ShowWarningMessage(title: String?, message: String?) {
        SDL_ShowSimpleMessageBox(SDL_MESSAGEBOX_WARNING, title, message, null).SDL_CheckError()
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun ShowErrorMessage(title: String?, message: String?) {
        SDL_ShowSimpleMessageBox(SDL_MESSAGEBOX_ERROR, title, message, null).SDL_CheckError()
    }

}

public data class Point2(public val X: Float, public val Y: Float)
public data class Point2I(public val X: Int, public val Y: Int)

public data class Delta2(public val X: Float, public val Y: Float)
public data class Delta2I(public val X: Int, public val Y: Int)

public data class Size2(public val Width: Float, public val Height: Float)
public data class Size2I(public val Width: Int, public val Height: Int)
