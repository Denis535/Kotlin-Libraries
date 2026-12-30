package com.denis535.dokka_txt_plugin

import java.io.*
import org.jetbrains.dokka.*
import org.jetbrains.dokka.base.*
import org.jetbrains.dokka.base.signatures.*
import org.jetbrains.dokka.gradle.internal.*
import org.jetbrains.dokka.model.*
import org.jetbrains.dokka.pages.*
import org.jetbrains.dokka.plugability.*
import org.jetbrains.dokka.renderers.*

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

    private val Signatures: SignatureProvider = this.Context.plugin<DokkaBase>().querySingle { this.signatureProvider }

    public override fun render(root: RootPageNode) {
        if (root is ModulePageNode) {
            val builder = StringBuilder().AppendNode(root, -1)
            File(this.Context.configuration.outputDir, "api.txt").writeText(builder.toString())
        }
    }

    private fun StringBuilder.AppendNode(node: PageNode, depth: Int): StringBuilder {
        when (node) {
            is ModulePageNode -> {
                if (depth > 0) this.append("  ".repeat(depth))
                this.append("module").append(" ").appendLine(node.name)
            }
            is PackagePageNode -> {
                if (depth > 0) this.append("  ".repeat(depth))
                this.append("package").append(" ").appendLine(node.name)
            }
            is ClasslikePageNode -> {
                when (val documentable = node.documentables.firstOrNull()) {
                    is DTypeAlias -> {
                        if (depth > 0) this.append("  ".repeat(depth))
                        this.append("- ").append("typealias").append(" ").appendLine(documentable.name)
                    }
                    is DClasslike -> {
                        if (depth > 0) this.append("  ".repeat(depth))
                        this.append("- ").AppendClasslike(documentable)
                    }
                    is DEnumEntry -> {
//                        if (depth > 0) this.append("  ".repeat(depth))
                    }
                }
            }
        }
        for (child in node.children.sortedWith(compareBy({ this@TxtRenderer.GetRank(it) }, { it.name }))) {
            this.AppendNode(child, depth + 1)
        }
        return this
    }

    private fun StringBuilder.AppendClasslike(documentable: DClasslike) {
        val documentable = when (documentable) {
            is DObject -> documentable
            is DInterface -> documentable
            is DClass -> documentable.copy(constructors = emptyList())
            is DAnnotation -> documentable.copy(constructors = emptyList())
            is DEnum -> documentable.copy(constructors = emptyList())
        }
        val content = this@TxtRenderer.Signatures.signature(documentable).firstOrNull()
        if (content != null) {
            val text = content.withDescendants().joinToString("") {
                when (it) {
                    is ContentText -> it.text
                    is ContentBreakLine -> " "
                    else -> ""
                }
            }.trim()
            this.appendLine(text)
        } else {
            this.appendLine(documentable.name.orEmpty())
        }
    }

    private fun GetRank(node: PageNode): Int {
        if (node !is ClasslikePageNode) return -100
        return when (val documentable = node.documentables.firstOrNull()) {
            is DObject -> 0
            is DInterface -> {
                val modifiers = documentable.modifier.values.map { it.name }
                when {
                    "sealed" in modifiers -> 10
                    else -> 11
                }
            }
            is DClass -> {
                val modifiers = documentable.modifier.values.map { it.name }
                val extras = documentable.extra[AdditionalModifiers]?.content?.values?.flatten().orEmpty()
                when {
                    "abstract" in modifiers -> 20
                    "sealed" in modifiers -> 21
                    "open" in modifiers -> 22
                    else -> {
                        if (ExtraModifiers.KotlinOnlyModifiers.Value in extras) {
                            25
                        } else if (ExtraModifiers.KotlinOnlyModifiers.Data in extras) {
                            24
                        } else {
                            23
                        }
                    }
                }
            }
            is DAnnotation -> 30
            is DEnum -> 40
            is DTypeAlias -> 50
            else -> 100
        }
    }

}
