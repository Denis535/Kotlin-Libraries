package com.denis535.dokka_txt_plugin

import org.jetbrains.dokka.*
import org.jetbrains.dokka.base.*
import org.jetbrains.dokka.gradle.internal.*
import org.jetbrains.dokka.pages.*
import org.jetbrains.dokka.plugability.*
import org.jetbrains.dokka.renderers.*
import java.io.*

@OptIn(InternalDokkaGradlePluginApi::class)
public class DokkaTxtRendererPlugin : DokkaPlugin() {

    public val Renderer by this.extending {
        CoreExtensions.renderer
            .providing { context -> TxtRenderer(context) }
            .override(this@DokkaTxtRendererPlugin.plugin<DokkaBase>().htmlRenderer)
    }

    @OptIn(DokkaPluginApiPreview::class)
    public override fun pluginApiPreviewAcknowledgement(): PluginApiPreviewAcknowledgement {
        return PluginApiPreviewAcknowledgement
    }

}

public class TxtRenderer(
    private val Context: DokkaContext,
) : Renderer {

    public override fun render(root: RootPageNode) {
//        val builder = StringBuilder()
//        for (child in root.children) {
//            this.AppendPage(builder, child, 0)
//        }
        File(this.Context.configuration.outputDir, "api.txt").writeText("Hello world !!!")
    }

    private fun AppendPage(builder: StringBuilder, page: PageNode, depth: Int) {
        if (page is ContentPage) {
            builder.appendLine(page.name)
            val content = page.content as ContentText?
            if (content != null) {
//                if (depth > 1) {
//                    builder.append("    ".repeat(depth - 1))
//                }
                builder.append("- ").appendLine(content.text)
            }
            builder.appendLine()
        }
        for (child in page.children) {
            this.AppendPage(builder, child, depth + 1)
        }
    }

}
