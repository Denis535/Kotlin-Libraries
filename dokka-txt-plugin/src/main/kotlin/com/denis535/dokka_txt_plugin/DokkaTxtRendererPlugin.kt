package com.denis535.dokka_txt_plugin

import java.io.*
import org.jetbrains.dokka.*
import org.jetbrains.dokka.base.*
import org.jetbrains.dokka.base.signatures.*
import org.jetbrains.dokka.gradle.internal.*
import org.jetbrains.dokka.model.*
import org.jetbrains.dokka.model.properties.*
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
        val indent = "  ".repeat(depth.coerceAtLeast(0))
        when (node) {
            is ModulePageNode -> this.append(indent).append("module ").appendLine(node.name)
            is PackagePageNode -> this.append(indent).append("package ").appendLine(node.name)
            is ClasslikePageNode -> {
                for (documentable in node.documentables) {
                    val marker = if (documentable is DClasslike) "- " else "* "
                    if (documentable is DClasslike) {
                        this.append(indent).append(marker).AppendClasslike(documentable)
                    } else {
                        this.append(indent).append(marker).AppendMember(documentable)
                    }
                }
            }
        }
        run {
            val items = node.children.filter { it !is MemberPageNode }.sortedWith(compareBy({ this@TxtRenderer.GetRank(it) }, { it.name }))
            for (item in items) {
                this.AppendNode(item, depth + 1)
            }
        }
        run {
            val indent = "  ".repeat((depth + 1).coerceAtLeast(0))
            val items = node.children
                .filterIsInstance<MemberPageNode>()
                .flatMap { it.documentables }
                .sortedWith(compareBy({ this@TxtRenderer.GetRank(it) }, { it.name }))
            for (item in items) {
                this.append(indent).append("* ").AppendMember(item)
            }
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

    private fun StringBuilder.AppendMember(documentable: Documentable) {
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
        if (node is ClasslikePageNode) {
            return node.documentables.map { this.GetRank(it) }.min()
        }
        return -1000
    }

    private fun GetRank(documentable: Documentable): Int {
        return when (documentable) {
            is DEnumEntry -> -1
            is DObject -> 0
            is DInterface -> {
                if (documentable.modifier.values.any { it.name == "sealed" })
                    10
                else
                    11
            }
            is DClass -> {
                val modifiers = documentable.modifier.values.map { it.name }
                val extras = documentable.extra[AdditionalModifiers]?.content?.values?.flatten().orEmpty()
                when {
                    "abstract" in modifiers -> 20
                    "sealed" in modifiers -> 21
                    "open" in modifiers -> 22
                    ExtraModifiers.KotlinOnlyModifiers.Value in extras -> 25
                    ExtraModifiers.KotlinOnlyModifiers.Data in extras -> 24
                    else -> 23
                }
            }
            is DAnnotation -> 30
            is DEnum -> 40
            is DTypeAlias -> 60
            is DProperty -> 100
            is DFunction -> if (documentable.isConstructor) 101 else 102
            else -> 103
        }
    }

}
