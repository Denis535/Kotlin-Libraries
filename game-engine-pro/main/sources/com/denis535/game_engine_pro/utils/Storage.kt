package com.denis535.game_engine_pro.utils

import cnames.structs.*
import kotlinx.cinterop.*
import sdl.*

public class Storage : AutoCloseable {

    @OptIn(ExperimentalForeignApi::class)
    private val NativeStorage: CPointer<SDL_Storage>

    @OptIn(ExperimentalForeignApi::class)
    public val IsReady: Boolean
        get() = SDL_StorageReady(this.NativeStorage)

    @OptIn(ExperimentalForeignApi::class)
    public constructor(group: String, name: String) {
        this.NativeStorage = run {
            val properties = SDL_CreateProperties().SDL_CheckSuccess()
            val result = SDL_OpenUserStorage(group, name, properties).SDL_CheckSuccess()
            SDL_DestroyProperties(properties)
            result
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    public override fun close() {
        SDL_CloseStorage(this.NativeStorage).SDL_CheckSuccess()
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun IsFile(path: String): Boolean {
        memScoped {
            val info = this.alloc<SDL_PathInfo>()
            if (SDL_GetStoragePathInfo(this@Storage.NativeStorage, path, info.ptr)) {
                return info.type == SDL_PathType.SDL_PATHTYPE_FILE
            }
        }
        return false
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun IsDirectory(path: String): Boolean {
        memScoped {
            val info = this.alloc<SDL_PathInfo>()
            if (SDL_GetStoragePathInfo(this@Storage.NativeStorage, path, info.ptr)) {
                return info.type == SDL_PathType.SDL_PATHTYPE_DIRECTORY
            }
        }
        return false
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun GetContents(path: String): List<String> {
        val callback = staticCFunction<COpaquePointer?, CPointer<ByteVar>?, CPointer<ByteVar>?, SDL_EnumerationResult> { userData, _, item ->
            val resultStableRef = userData!!.asStableRef<MutableList<String>>()
            val result = resultStableRef.get()
            result += item!!.toKString()
            SDL_EnumerationResult.SDL_ENUM_CONTINUE
        }
        val result = mutableListOf<String>()
        val resultStableRef = StableRef.create(result)
        try {
            SDL_EnumerateStorageDirectory(this.NativeStorage, path, callback, resultStableRef.asCPointer()).SDL_CheckSuccess()
            return result
        } finally {
            resultStableRef.dispose()
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun LoadFile(path: String): UByteArray {
        memScoped {
            val length = this.alloc<ULongVar>()
            SDL_GetStorageFileSize(this@Storage.NativeStorage, path, length.ptr).SDL_CheckSuccess()
            if (length.value > 0UL && length.value <= Int.MAX_VALUE.toULong()) {
                val data = UByteArray(length.value.toInt())
                data.usePinned { data ->
                    SDL_ReadStorageFile(this@Storage.NativeStorage, path, data.addressOf(0), length.value).SDL_CheckSuccess()
                }
                return data
            }
            return UByteArray(0)
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun SaveFile(path: String, data: UByteArray) {
        data.usePinned { data ->
            SDL_WriteStorageFile(this@Storage.NativeStorage, path, data.addressOf(0), data.get().size.toULong()).SDL_CheckSuccess()
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun Delete(path: String) {
        SDL_RemoveStoragePath(this.NativeStorage, path).SDL_CheckSuccess()
    }

}
