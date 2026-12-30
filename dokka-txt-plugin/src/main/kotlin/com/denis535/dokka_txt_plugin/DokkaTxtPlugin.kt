package com.denis535.dokka_txt_plugin

import org.jetbrains.dokka.gradle.formats.*
import org.jetbrains.dokka.gradle.internal.*

@OptIn(InternalDokkaGradlePluginApi::class)
public abstract class DokkaTxtPlugin : DokkaFormatPlugin(formatName = "txt") {

    public override fun DokkaFormatPluginContext.configure() {
        this.project.dependencies.dokkaPlugin("io.github.denis535:dokka-txt-plugin")
        this.formatDependencies
            .dokkaPublicationPluginClasspathApiOnly
            .dependencies
            .addLater(this.project.provider { this.project.dependencies.create("org.jetbrains.dokka:all-modules-page-plugin:2.3.1") })
    }

}
