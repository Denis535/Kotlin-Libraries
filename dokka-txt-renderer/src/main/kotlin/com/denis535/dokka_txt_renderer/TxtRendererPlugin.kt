package com.denis535.dokka_txt_renderer

import org.jetbrains.dokka.*
import org.jetbrains.dokka.base.*
import org.jetbrains.dokka.renderers.*
import org.jetbrains.dokka.pages.*
import org.jetbrains.dokka.plugability.*

public class TxtRendererPlugin : DokkaPlugin() {

    private val BasePlugin by lazy {
        this.plugin<DokkaBase>()
    }

    public val Renderer by extending {
        CoreExtensions.renderer
            .providing { context -> TxtRenderer(context) }
            .override(BasePlugin.htmlRenderer)
    }

    public override fun pluginApiPreviewAcknowledgement(): PluginApiPreviewAcknowledgement {
        return PluginApiPreviewAcknowledgement
    }
}

public class TxtRenderer(
    private val Context: DokkaContext,
) : Renderer {

    public override fun render(root: RootPageNode) {
        println("TXT Renderer")
    }

}
