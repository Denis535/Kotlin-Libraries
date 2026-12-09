package com.denis535.example

import com.denis535.game_engine_pro.*
import com.denis535.game_engine_pro.display.*
import com.denis535.game_engine_pro.input.*
import com.denis535.game_engine_pro.utils.*
import sdl.*

public fun Main(args: Array<String>) {
    println("SDL (Linked): " + SDL.Version)
    println("SDL (Compiled): " + SDL.VersionCompiled)
    ClientEngine(Manifest("Example", "com.denis535", "example")).apply {
        this.IsRealTime = true
        this.Window = Window("Example")
        this.Video = null
        this.Audio = null
        this.Touchscreen = Touchscreen()
        this.Mouse = Mouse()
        this.Keyboard = Keyboard()
        this.Gamepads = listOf(Gamepad(), Gamepad())
        this.Content = Content(null)
        this.Storage = Storage(this.Manifest.Group, this.Manifest.Name)

        this.OnStartCallback = {
            println("OnStart: " + Frame.FrameCount)
        }
        this.OnStopCallback = {
            println("OnStop: " + Frame.FrameCount)
        }

        this.Window!!.OnMouseFocusCallback = { event ->
//            println(event)
        }
        this.Window!!.OnInputFocusCallback = { event ->
//            println(event)
        }

        this.Mouse!!.OnMoveCallback = { event ->
//            println(event)
        }
        this.Mouse!!.OnButtonCallback = { event ->
//            println(event)
        }
        this.Mouse!!.OnScrollCallback = { event ->
//            println(event)
        }

        this.Keyboard!!.OnKeyCallback = { event ->
//            println(event)
            if (event.Key == Key.Enter && event.IsPressed && !event.IsRepeated && this.Keyboard!!.IsKeyPressed(Key.RightAlt)) {
                this.Window!!.IsFullScreen = !this.Window!!.IsFullScreen
            }
        }

        this.OnFixedUpdateCallback = {
            println(FixedFrame)
            Utils.Delay(10U)
        }
        this.OnUpdateCallback = {
            println(Frame)
            Utils.Delay(10U)
        }
    }.use {
        it.Window!!.ShowAndRaise()
        it.Run()
    }
}
