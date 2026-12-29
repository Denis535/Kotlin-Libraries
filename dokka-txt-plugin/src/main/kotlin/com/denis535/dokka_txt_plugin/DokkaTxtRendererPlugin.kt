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

    public val Renderer by extending {
        CoreExtensions.renderer
            .providing { context -> TxtRenderer(context) }
            .override(plugin<DokkaBase>().htmlRenderer)
    }

    public override fun pluginApiPreviewAcknowledgement(): PluginApiPreviewAcknowledgement {
        return PluginApiPreviewAcknowledgement
    }

}

public class TxtRenderer(
    private val Context: DokkaContext,
) : Renderer {

    public override fun render(root: RootPageNode) {
        val builder = StringBuilder()
        for (child in root.children) {
            this.AppendPage(builder, child, 0)
        }
        File(this.Context.configuration.outputDir, "Api.txt").writeText(builder.toString())
    }

    private fun AppendPage(builder: StringBuilder, page: PageNode, depth: Int) {
        if (page is ContentPage) {
            val content = this.GetText(page.content)
            if (content.isNotBlank()) {
                if (depth > 1) {
                    builder.append("    ".repeat(depth - 1))
                }
                builder.appendLine(page.name)
                builder.appendLine(content)
                builder.appendLine()
            }
        }
        for (child in page.children) {
            this.AppendPage(builder, child, depth + 1)
        }
    }

    private fun GetText(node: ContentNode): String {
        return when (node) {
            is ContentText -> node.text
            else -> node.children.map { this.GetText(it) }.filter { it.isNotBlank() }.joinToString(" ")
        }
    }

}
