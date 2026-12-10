package com.denis535.game_engine_pro.utils

import cnames.structs.*
import kotlinx.cinterop.*
import sdl.*

public class Content : AutoCloseable {

    public var IsClosed: Boolean = false
        private set

    @OptIn(ExperimentalForeignApi::class)
    public val NativeStorage: CPointer<SDL_Storage>
        get() {
            check(!this.IsClosed)
            return field
        }

//    @OptIn(ExperimentalForeignApi::class)
//    private val NativeAsyncIOQueue: CPointer<SDL_AsyncIOQueue>
//        get() {
//            check(!this.IsClosed)
//            return field
//        }

    @OptIn(ExperimentalForeignApi::class)
    public val IsReady: Boolean
        get() {
            check(!this.IsClosed)
            return SDL_StorageReady(this.NativeStorage)
        }

    @OptIn(ExperimentalForeignApi::class)
    public constructor(path: String?) {
        val properties = SDL_CreateProperties().SDL_CheckSuccess()
        try {
            this.NativeStorage = SDL_OpenTitleStorage(path, properties).SDL_CheckSuccess()
        } finally {
            SDL_DestroyProperties(properties)
        }
//        this.NativeAsyncIOQueue = SDL_CreateAsyncIOQueue().SDL_CheckSuccess()
    }

    @OptIn(ExperimentalForeignApi::class)
    public override fun close() {
        check(!this.IsClosed)
        try {
//            SDL_DestroyAsyncIOQueue(this.NativeAsyncIOQueue)
            SDL_CloseStorage(this.NativeStorage).SDL_CheckSuccess()
        } finally {
            this.IsClosed = true
        }
    }

//    @OptIn(ExperimentalForeignApi::class)
//    internal fun Process() {
//        check(!this.IsClosed)
//        check(SDL_StorageReady(this.NativeStorage)) { "Storage is not ready" }
//        memScoped {
//            val outcome = this.alloc<SDL_AsyncIOOutcome>()
//            while (SDL_GetAsyncIOResult(this@Content.NativeAsyncIOQueue, outcome.ptr)) {
//                this@Content.Process(outcome)
//            }
//        }
//    }
//
//    @OptIn(ExperimentalForeignApi::class)
//    private fun Process(outcome: SDL_AsyncIOOutcome) {
//        check(!this.IsClosed)
//        check(SDL_StorageReady(this.NativeStorage)) { "Storage is not ready" }
//        if (outcome.type == SDL_AsyncIOTaskType.SDL_ASYNCIO_TASK_READ) {
//            val userDataStableRef = outcome.userdata!!.asStableRef<Pair<String, ((LoadAssetResultAsync) -> Unit)>>()
//            val userData = userDataStableRef.get()
//            val (path, callback) = userData
//            try {
//                when (outcome.result) {
//                    SDL_AsyncIOResult.SDL_ASYNCIO_COMPLETE -> {
//                        val data = outcome.buffer!!.readBytes(outcome.bytes_transferred.toInt()).asUByteArray()
//                        callback.invoke(LoadAssetResultAsync.Completed(path, data))
//                    }
//                    SDL_AsyncIOResult.SDL_ASYNCIO_FAILURE -> {
//                        val error = SDL.Error ?: "Unknown error"
//                        callback.invoke(LoadAssetResultAsync.Faulted(path, error))
//                    }
//                    SDL_AsyncIOResult.SDL_ASYNCIO_CANCELED -> {
//                        callback.invoke(LoadAssetResultAsync.Canceled(path))
//                    }
//                    else -> {
//                    }
//                }
//            } finally {
//                userDataStableRef.dispose()
//                SDL_free(outcome.buffer)
//            }
//        }
//    }

    @OptIn(ExperimentalForeignApi::class)
    public fun IsExisting(path: String): Boolean {
        check(!this.IsClosed)
        check(SDL_StorageReady(this.NativeStorage)) { "Storage is not ready" }
        memScoped {
            val info = this.alloc<SDL_PathInfo>()
            return SDL_GetStoragePathInfo(this@Content.NativeStorage, path, info.ptr)
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun IsAsset(path: String): Boolean {
        check(!this.IsClosed)
        check(SDL_StorageReady(this.NativeStorage)) { "Storage is not ready" }
        memScoped {
            val info = this.alloc<SDL_PathInfo>()
            if (SDL_GetStoragePathInfo(this@Content.NativeStorage, path, info.ptr)) {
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
            if (SDL_GetStoragePathInfo(this@Content.NativeStorage, path, info.ptr)) {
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
    public fun LoadAsset(path: String): LoadAssetResult {
        check(!this.IsClosed)
        check(SDL_StorageReady(this.NativeStorage)) { "Storage is not ready" }
        memScoped {
            val length = this.alloc<ULongVar>()
            SDL_GetStorageFileSize(this@Content.NativeStorage, path, length.ptr).SDL_CheckSuccess()
            if (length.value == 0UL) {
                return LoadAssetResult(path, UByteArray(0))
            }
            if (length.value <= Int.MAX_VALUE.toULong()) {
                val data = UByteArray(length.value.toInt())
                data.usePinned { data ->
                    SDL_ReadStorageFile(this@Content.NativeStorage, path, data.addressOf(0), length.value).SDL_CheckSuccess()
                }
                return LoadAssetResult(path, data)
            }
            error("Can not load asset: $path")
        }
    }

//    @OptIn(ExperimentalForeignApi::class)
//    public fun LoadAssetAsync(path: String, callback: (LoadAssetResultAsync) -> Unit) {
//        // todo: make it use NativeStorage
//        check(!this.IsClosed)
//        check(SDL_StorageReady(this.NativeStorage)) { "Storage is not ready" }
//        val userData = Pair(path, callback)
//        val userDataStableRef = StableRef.create(userData)
//        SDL_LoadFileAsync(path, this.NativeAsyncIOQueue, userDataStableRef.asCPointer()).SDL_CheckSuccess()
//    }

}

public data class LoadAssetResult(public val Path: String, public val Data: UByteArray)
//public sealed class LoadAssetResultAsync {
//    public data class Completed(public val Path: String, public val Data: UByteArray) : LoadAssetResultAsync()
//    public data class Faulted(public val Path: String, public val Error: String) : LoadAssetResultAsync()
//    public data class Canceled(public val Path: String) : LoadAssetResultAsync()
//}
