package com.denis535.game_engine_pro.utils

import cnames.structs.*
import kotlinx.cinterop.*
import sdl.*

public class Storage : AutoCloseable {

    public var IsClosed: Boolean = false
        private set

    @OptIn(ExperimentalForeignApi::class)
    public val NativeStorage: CPointer<SDL_Storage>
        get() {
            check(!this.IsClosed)
            return field
        }

    @OptIn(ExperimentalForeignApi::class)
    public val IsReady: Boolean
        get() {
            check(!this.IsClosed)
            return SDL_StorageReady(this.NativeStorage)
        }

    @OptIn(ExperimentalForeignApi::class)
    public constructor(group: String, name: String) {
        val properties = SDL_CreateProperties().SDL_CheckSuccess()
        try {
            this.NativeStorage = SDL_OpenUserStorage(group, name, properties).SDL_CheckSuccess()
        } finally {
            SDL_DestroyProperties(properties)
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    public override fun close() {
        check(!this.IsClosed)
        try {
            SDL_CloseStorage(this.NativeStorage).SDL_CheckSuccess()
        } finally {
            this.IsClosed = true
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun IsExisting(path: String): Boolean {
        check(!this.IsClosed)
        check(SDL_StorageReady(this.NativeStorage)) { "Storage is not ready" }
        memScoped {
            val info = this.alloc<SDL_PathInfo>()
            return SDL_GetStoragePathInfo(this@Storage.NativeStorage, path, info.ptr)
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun IsFile(path: String): Boolean {
        check(!this.IsClosed)
        check(SDL_StorageReady(this.NativeStorage)) { "Storage is not ready" }
        memScoped {
            val info = this.alloc<SDL_PathInfo>()
            if (SDL_GetStoragePathInfo(this@Storage.NativeStorage, path, info.ptr)) {
                return info.type == SDL_PathType.SDL_PATHTYPE_FILE
            }
            return false
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun IsDirectory(path: String): Boolean {
        check(!this.IsClosed)
        check(SDL_StorageReady(this.NativeStorage)) { "Storage is not ready" }
        memScoped {
            val info = this.alloc<SDL_PathInfo>()
            if (SDL_GetStoragePathInfo(this@Storage.NativeStorage, path, info.ptr)) {
                return info.type == SDL_PathType.SDL_PATHTYPE_DIRECTORY
            }
            return false
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun GetContents(path: String): List<String> {
        check(!this.IsClosed)
        check(SDL_StorageReady(this.NativeStorage)) { "Storage is not ready" }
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
        check(!this.IsClosed)
        check(SDL_StorageReady(this.NativeStorage)) { "Storage is not ready" }
        memScoped {
            val length = this.alloc<ULongVar>()
            SDL_GetStorageFileSize(this@Storage.NativeStorage, path, length.ptr).SDL_CheckSuccess()
            if (length.value == 0UL) {
                return UByteArray(0)
            }
            if (length.value <= Int.MAX_VALUE.toULong()) {
                val data = UByteArray(length.value.toInt())
                data.usePinned { data ->
                    SDL_ReadStorageFile(this@Storage.NativeStorage, path, data.addressOf(0), length.value).SDL_CheckSuccess()
                }
                return data
            }
            error("Can not load file: $path")
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun SaveFile(path: String, data: UByteArray) {
        check(!this.IsClosed)
        check(SDL_StorageReady(this.NativeStorage)) { "Storage is not ready" }
        if (data.isEmpty()) {
            SDL_WriteStorageFile(this.NativeStorage, path, null, 0UL).SDL_CheckSuccess()
        } else {
            data.usePinned { data ->
                SDL_WriteStorageFile(this@Storage.NativeStorage, path, data.addressOf(0), data.get().size.toULong()).SDL_CheckSuccess()
            }
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun MakeDirectory(path: String) {
        check(!this.IsClosed)
        check(SDL_StorageReady(this.NativeStorage)) { "Storage is not ready" }
        SDL_CreateStorageDirectory(this.NativeStorage, path).SDL_CheckSuccess()
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun Rename(oldPath: String, newPath: String) {
        check(!this.IsClosed)
        check(SDL_StorageReady(this.NativeStorage)) { "Storage is not ready" }
        SDL_RenameStoragePath(this.NativeStorage, oldPath, newPath).SDL_CheckSuccess()
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun Delete(path: String) {
        check(!this.IsClosed)
        check(SDL_StorageReady(this.NativeStorage)) { "Storage is not ready" }
        SDL_RemoveStoragePath(this.NativeStorage, path).SDL_CheckSuccess()
    }

}
