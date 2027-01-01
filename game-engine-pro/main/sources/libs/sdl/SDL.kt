package libs.sdl

import kotlinx.cinterop.*

public object SDL {

    @OptIn(ExperimentalForeignApi::class)
    public val Version: Triple<Int, Int, Int>
        get() {
            val version = SDL_GetVersion()
            val major = ((version) / 1000000)
            val minor = (((version) / 1000) % 1000)
            val micro = ((version) % 1000)
            return Triple(major, minor, micro)
        }

    @OptIn(ExperimentalForeignApi::class)
    public val VersionCompiled: Triple<Int, Int, Int>
        get() {
            val version = SDL_VERSION
            val major = ((version) / 1000000)
            val minor = (((version) / 1000) % 1000)
            val micro = ((version) % 1000)
            return Triple(major, minor, micro)
        }

    @OptIn(ExperimentalForeignApi::class)
    public val Error: String?
        get() {
            val error = SDL_GetError()
            return error?.toKString()
        }

    @OptIn(ExperimentalForeignApi::class)
    public fun ThrowError(): Nothing {
        val error = SDL_GetError()?.toKString()
        throw SDLException(error ?: "Unknown SDL error")
    }

}

public class SDLException(message: String) : RuntimeException(message, null)

public fun Boolean.SDL_CheckSuccess() {
    if (!this) SDL.ThrowError()
}

public fun Int.SDL_CheckSuccess(): Int {
    if (this == 0) SDL.ThrowError()
    return this
}

public fun UInt.SDL_CheckSuccess(): UInt {
    if (this == 0U) SDL.ThrowError()
    return this
}

public fun Long.SDL_CheckSuccess(): Long {
    if (this == 0L) SDL.ThrowError()
    return this
}

public fun ULong.SDL_CheckSuccess(): ULong {
    if (this == 0UL) SDL.ThrowError()
    return this
}

public fun Float.SDL_CheckSuccess(): Float {
    if (this == 0.0f) SDL.ThrowError()
    return this
}

public fun Double.SDL_CheckSuccess(): Double {
    if (this == 0.0) SDL.ThrowError()
    return this
}

@OptIn(ExperimentalForeignApi::class)
public fun <T : CPointed> CPointer<T>?.SDL_CheckSuccess(): CPointer<T> {
    if (this == null) SDL.ThrowError()
    return this
}
