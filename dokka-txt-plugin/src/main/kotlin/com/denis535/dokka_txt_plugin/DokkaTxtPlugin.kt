package com.denis535.dokka_txt_plugin

import org.jetbrains.dokka.gradle.formats.*
import org.jetbrains.dokka.gradle.internal.*

@OptIn(InternalDokkaGradlePluginApi::class)
public abstract class DokkaTxtPlugin : DokkaFormatPlugin(formatName = "txt") {

    public override fun DokkaFormatPluginContext.configure() {
    }

}
