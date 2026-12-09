package com.denis535.game_engine_pro.utils

import cnames.structs.*
import kotlinx.cinterop.*
import sdl.*

public class Storage : AutoCloseable {

    @OptIn(ExperimentalForeignApi::class)
    private val NativeStorage: CPointer<SDL_Storage>

    @OptIn(ExperimentalForeignApi::class)
    public val IsReady: Boolean
        get() = SDL_StorageReady(this.NativeStorage).SDL_CheckError()

    @OptIn(ExperimentalForeignApi::class)
    public constructor(group: String, name: String) {
        this.NativeStorage = run {
            val properties = SDL_CreateProperties().SDL_CheckError()
            val result = SDL_OpenUserStorage(group, name, properties).SDL_CheckError()!!
            SDL_DestroyProperties(properties).SDL_CheckError()
            result
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    public override fun close() {
        SDL_CloseStorage(this.NativeStorage).SDL_CheckError()
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun IsFile(path: String): Boolean {
        memScoped {
            val info = this.alloc<SDL_PathInfo>()
            if (SDL_GetStoragePathInfo(this@Storage.NativeStorage, path, info.ptr).SDL_CheckError()) {
                return info.type == SDL_PathType.SDL_PATHTYPE_FILE
            }
        }
        return false
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun IsDirectory(path: String): Boolean {
        memScoped {
            val info = this.alloc<SDL_PathInfo>()
            if (SDL_GetStoragePathInfo(this@Storage.NativeStorage, path, info.ptr).SDL_CheckError()) {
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
        if (SDL_EnumerateStorageDirectory(this.NativeStorage, path, callback, resultStableRef.asCPointer()).SDL_CheckError()) {
            resultStableRef.dispose()
            return result
        } else {
            resultStableRef.dispose()
            error("Couldn't get contents: $path")
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun LoadFile(path: String): UByteArray {
        memScoped {
            val length = this.alloc<ULongVar>()
            if (SDL_GetStorageFileSize(this@Storage.NativeStorage, path, length.ptr).SDL_CheckError()) {
                if (length.value == 0UL) {
                    return UByteArray(0)
                }
                if (length.value <= Int.MAX_VALUE.toULong()) {
                    val data = UByteArray(length.value.toInt())
                    data.usePinned {
                        if (SDL_ReadStorageFile(this@Storage.NativeStorage, path, it.addressOf(0), length.value).SDL_CheckError()) {
                            return data
                        }
                    }
                }
            }
        }
        error("Couldn't load file: $path")
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun SaveFile(path: String, data: UByteArray) {
        data.usePinned {
            if (SDL_WriteStorageFile(this@Storage.NativeStorage, path, it.addressOf(0), it.get().size.toULong()).SDL_CheckError()) {
                return
            }
        }
        error("Couldn't save file: $path")
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun Delete(path: String) {
        if (SDL_RemoveStoragePath(this.NativeStorage, path).SDL_CheckError()) {
            return
        }
        error("Couldn't delete file or directory: $path")
    }

}
