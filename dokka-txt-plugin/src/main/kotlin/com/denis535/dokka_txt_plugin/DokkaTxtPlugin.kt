package com.denis535.dokka_txt_plugin

import org.jetbrains.dokka.gradle.formats.*
import org.jetbrains.dokka.gradle.internal.*
import java.io.*

@OptIn(InternalDokkaGradlePluginApi::class)
public abstract class DokkaTxtPlugin : DokkaFormatPlugin(formatName = "txt") {

    public override fun DokkaFormatPluginContext.configure() {
        this.project.dependencies.dokkaPlugin("io.github.denis535:dokka-txt-plugin:1.0.0")
    }

}
