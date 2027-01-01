package com.denis535.game_engine_pro

import kotlinx.cinterop.*
import libs.sdl.*

public abstract class Engine : AutoCloseable {

    public var IsClosed: Boolean = false
        private set

    public val Manifest: Manifest
        get() {
            check(!this.IsClosed)
            return field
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
    public var IsReactive: Boolean = false
        get() {
            check(!this.IsClosed)
            return field
        }
        set(value) {
            check(!this.IsClosed)
            field = value
        }
    public var WaitEventTimeoutMS: Int = 500
        get() {
            check(!this.IsClosed)
            return field
        }
        set(value) {
            check(!this.IsClosed)
            field = value
        }
    public var FixedTimeStep: Double = 1.0 / 20.0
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

    public var OnQuitCallback: (() -> Unit)? = null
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
        SDL_SetHint(SDL_HINT_QUIT_ON_LAST_WINDOW_CLOSE, "0").SDL_CheckSuccess()
        SDL_SetHint(SDL_HINT_STORAGE_USER_DRIVER, "generic").SDL_CheckSuccess()
        SDL_Init(0U or SDL_INIT_EVENTS).SDL_CheckSuccess()
        SDL_SetAppMetadata(this.Manifest.Title, this.Manifest.Version, this.Manifest.FullName).SDL_CheckSuccess()
        SDL_SetAppMetadataProperty(SDL_PROP_APP_METADATA_TYPE_STRING, "game").SDL_CheckSuccess()
        SDL_SetAppMetadataProperty(SDL_PROP_APP_METADATA_CREATOR_STRING, this.Manifest.Creator).SDL_CheckSuccess()
        SDL_SetAppMetadataProperty(SDL_PROP_APP_METADATA_URL_STRING, this.Manifest.Url).SDL_CheckSuccess()
    }

    @OptIn(ExperimentalForeignApi::class)
    public override fun close() {
        check(!this.IsClosed)
        check(!this.IsRunning)
        SDL_Quit()
        this.IsClosed = true
    }

    public fun Run() {
        check(!this.IsClosed)
        check(!this.IsRunning)
        this.IsRunning = true
        this.OnStart()
        while (this.IsRunning) {
            this.RunFrame()
        }
        this.OnStop()
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun RunFrame() {
        if (this@Engine.IsReactive) {
            this.OnFrameBegin()
            run {
                memScoped {
                    val event = this.alloc<SDL_Event>()
                    if (SDL_WaitEventTimeout(event.ptr, this@Engine.WaitEventTimeoutMS)) {
                        this@Engine.OnEvent(event.ptr)
                        while (SDL_PollEvent(event.ptr)) {
                            this@Engine.OnEvent(event.ptr)
                        }
                    }
                }
                this.OnUpdate()
            }
            this.OnFrameEnd()
            Time.Time += 0.0
            Time.TimeStep = 0.0
            Time.FrameCount++
        } else {
            val startTime = SDL_GetTicksNS()
            this.OnFrameBegin()
            run {
                memScoped {
                    val event = this.alloc<SDL_Event>()
                    while (SDL_PollEvent(event.ptr)) {
                        this@Engine.OnEvent(event.ptr)
                    }
                }
                while (FixedTime.Time <= Time.Time) {
                    this.OnFixedUpdate() // first OnFixedUpdate is called with TimeStep == 0.0
                    FixedTime.Time += this.FixedTimeStep
                    FixedTime.TimeStep = this.FixedTimeStep
                    FixedTime.FrameCount++
                }
                this.OnUpdate()
            }
            this.OnFrameEnd()
            val endTime = SDL_GetTicksNS()
            val deltaTime = minOf((endTime - startTime).toDouble() / 1000000000.0, 0.25)
            Time.Time += deltaTime
            Time.TimeStep = deltaTime
            Time.FrameCount++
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
                this.OnQuitCallback.also { callback ->
                    if (callback != null) {
                        callback.invoke()
                    } else {
                        this.IsRunning = false
                    }
                }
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
            SDL_PushEvent(event.ptr).SDL_CheckSuccess()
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

public object Time {

    public var Time: Double = 0.0
        internal set

    public var TimeStep: Double = 0.0
        internal set

    public var FrameCount: ULong = 0UL
        internal set

    public val Fps: Double?
        get() = if (this.TimeStep > 0.0) 1.0 / this.TimeStep else null

    public override fun toString(): String {
        return "Time: ${this.Time}"
    }

}

public object FixedTime {

    public var Time: Double = 0.0
        internal set

    public var TimeStep: Double = 0.0
        internal set

    public var FrameCount: ULong = 0UL
        internal set

    public override fun toString(): String {
        return "FixedTime: ${this.Time}"
    }

}
