package sdl

import kotlinx.cinterop.*

public object SDL {

    @OptIn(ExperimentalForeignApi::class)
    public val Version: Triple<Int, Int, Int>
        get() {
            val version = SDL_GetVersion().SDL_CheckError()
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
    public fun GetError(): String? {
        val error = SDL_GetError()
        if (error != null && error[0] != 0.toByte()) {
            val error = error.toKString()
            SDL_ClearError()
            return error
        }
        return null
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun CheckError() {
        val error = SDL_GetError()
        if (error != null && error[0] != 0.toByte()) {
            val error = error.toKString()
            SDL_ClearError()
            error(error)
        }
    }

}

@OptIn(ExperimentalForeignApi::class)
public fun <T> T.SDL_CheckError(): T {
    val error = SDL_GetError()
    if (error != null && error[0] != 0.toByte()) {
        val error = error.toKString()
        SDL_ClearError()
        error(error)
    }
    return this
}
