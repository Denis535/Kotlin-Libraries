package com.denis535.game_engine_pro

import kotlinx.cinterop.*
import sdl.*

public abstract class Engine : AutoCloseable {

    public var IsClosed: Boolean = false
        private set

    public val Manifest: Manifest
        get() {
            check(!this.IsClosed)
            return field
        }

    public var IsRealTime: Boolean = false
        get() {
            check(!this.IsClosed)
            return field
        }
        set(value) {
            check(!this.IsClosed)
            field = value
        }

    public var IsRunning: Boolean = false
        get() {
            check(!this.IsClosed)
            return field
        }
        set(value) {
            check(!this.IsClosed)
            field = value
        }

    public var OnStartCallback: (() -> Unit)? = null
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
    public var OnStopCallback: (() -> Unit)? = null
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

    public var OnFixedUpdateCallback: (() -> Unit)? = null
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
    public var OnUpdateCallback: (() -> Unit)? = null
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

    @OptIn(ExperimentalForeignApi::class)
    internal constructor(manifest: Manifest) {
        this.Manifest = manifest
        SDL_SetHint(SDL_HINT_STORAGE_USER_DRIVER, "generic").SDL_CheckError()
        SDL_Init(0U).SDL_CheckError()
        SDL_SetAppMetadata(manifest.Title, manifest.Version, manifest.FullName).SDL_CheckError()
        SDL_SetAppMetadataProperty(SDL_PROP_APP_METADATA_TYPE_STRING, "game").SDL_CheckError()
        SDL_SetAppMetadataProperty(SDL_PROP_APP_METADATA_CREATOR_STRING, manifest.Creator).SDL_CheckError()
        SDL_SetAppMetadataProperty(SDL_PROP_APP_METADATA_URL_STRING, manifest.Url).SDL_CheckError()
    }

    @OptIn(ExperimentalForeignApi::class)
    public override fun close() {
        check(!this.IsClosed)
        check(!this.IsRunning)
        SDL_Quit().SDL_CheckError()
        this.IsClosed = true
    }

    public fun Run(isRealTime: Boolean = false, fixedTimeStep: Float = 1.0f / 20.0f) {
        check(!this.IsClosed)
        check(!this.IsRunning)
        this.IsRealTime = isRealTime
        this.IsRunning = true
        this.OnStart()
        while (this.IsRunning) {
            this.RunFrame(fixedTimeStep)
        }
        this.OnStop()
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun RunFrame(fixedTimeStep: Float) {
        if (this@Engine.IsRealTime) {
            val startTime = SDL_GetTicks().SDL_CheckError()
            this.OnFrameBegin()
            memScoped {
                val event = this.alloc<SDL_Event>()
                while (SDL_PollEvent(event.ptr).SDL_CheckError()) {
                    this@Engine.OnEvent(event.ptr)
                }
            }
            run {
                while (FixedFrame.Number == 0U || FixedFrame.Time <= Frame.Time) {
                    this.OnFixedUpdate()
                    FixedFrame.Number++
                    FixedFrame.TimeStep = fixedTimeStep
                }
                this.OnUpdate()
            }
            this.OnFrameEnd()
            val endTime = SDL_GetTicks().SDL_CheckError()
            val deltaTime = (endTime - startTime).toFloat() / 1000f
            Frame.Number++
            Frame.Time += deltaTime
            Frame.TimeStep = deltaTime
        } else {
            this.OnFrameBegin()
            memScoped {
                val event = this.alloc<SDL_Event>()
                if (SDL_WaitEvent(event.ptr).SDL_CheckError()) {
                    this@Engine.OnEvent(event.ptr)
                    while (SDL_PollEvent(event.ptr).SDL_CheckError()) {
                        this@Engine.OnEvent(event.ptr)
                    }
                }
            }
            val startTime = SDL_GetTicks().SDL_CheckError()
            run {
                while (FixedFrame.Number == 0U || FixedFrame.Time <= Frame.Time) {
                    this.OnFixedUpdate()
                    FixedFrame.Number++
                    FixedFrame.TimeStep = fixedTimeStep
                }
                this.OnUpdate()
            }
            this.OnFrameEnd()
            val endTime = SDL_GetTicks().SDL_CheckError()
            val deltaTime = (endTime - startTime).toFloat() / 1000f
            Frame.Number++
            Frame.Time += deltaTime
            Frame.TimeStep = deltaTime
        }
    }

    protected open fun OnStart() {
        check(!this.IsClosed)
        this.OnStartCallback?.invoke()
    }

    protected open fun OnStop() {
        check(!this.IsClosed)
        this.OnStopCallback?.invoke()
    }

    protected open fun OnFrameBegin() {
        check(!this.IsClosed)
    }

    @OptIn(ExperimentalForeignApi::class)
    protected open fun OnEvent(event: CPointer<SDL_Event>) {
        check(!this.IsClosed)
        when (event.pointed.type) {
            SDL_EVENT_QUIT -> {
                this.IsRunning = false
            }
        }
    }

    protected open fun OnFixedUpdate() {
        check(!this.IsClosed)
        this.OnFixedUpdateCallback?.invoke()
    }

    protected open fun OnUpdate() {
        check(!this.IsClosed)
        this.OnUpdateCallback?.invoke()
    }

    protected open fun OnFrameEnd() {
        check(!this.IsClosed)
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun RequestQuit() {
        check(!this.IsClosed)
        memScoped {
            val event = this.alloc<SDL_Event>()
            event.type = SDL_EVENT_QUIT
            SDL_PushEvent(event.ptr).SDL_CheckError()
        }
    }

}

public data class Manifest(
    public val Title: String,
    public val Group: String,
    public val Name: String,
    public val Version: String? = null,
    public val Creator: String? = null,
    public val Url: String? = null,
) {
    public val FullName: String
        get() = "${this.Group}.${this.Name}"
}

public object Frame {

    public var Number: UInt = 0U
        internal set

    public var Time: Float = 0.0f
        internal set

    public var TimeStep: Float = 0.0f
        internal set

    public val Fps: Float?
        get() = if (this.TimeStep > 0.0f) 1.0f / this.TimeStep else null

    public override fun toString(): String {
        return "Frame: ${this.Number}"
    }

}

public object FixedFrame {

    public var Number: UInt = 0U
        internal set

    public val Time: Float
        get() = this.Number.toFloat() * this.TimeStep

    public var TimeStep: Float = 0.0f
        internal set

    public override fun toString(): String {
        return "FixedFrame: ${this.Number}"
    }

}
