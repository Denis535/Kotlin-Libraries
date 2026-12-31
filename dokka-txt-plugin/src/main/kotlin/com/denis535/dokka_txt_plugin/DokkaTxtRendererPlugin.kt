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
            val builder = StringBuilder().AppendModuleNode(root, -1)
            File(this.Context.configuration.outputDir, "api.txt").writeText(builder.toString())
        }
    }

    private fun StringBuilder.AppendModuleNode(node: ModulePageNode, depth: Int): StringBuilder {
        val indent = "  ".repeat(depth.coerceAtLeast(0))
        this.append(indent).append("module ").appendLine(node.name)
        run {
            val children = node.children.filterIsInstance<PackagePageNode>().sortedWith(compareBy({ it.name }))
            for (child in children) {
                this.AppendPackageNode(child, depth + 1)
            }
        }
        return this
    }

    private fun StringBuilder.AppendPackageNode(node: PackagePageNode, depth: Int): StringBuilder {
        val indent = "  ".repeat(depth.coerceAtLeast(0))
        this.append(indent).append("package ").appendLine(node.name)
        run {
            val children = node.children.filterIsInstance<ClasslikePageNode>().sortedWith(compareBy({ this@TxtRenderer.GetRank(it) }))
            for (child in children) {
                this.AppendClasslikeNode(child, depth + 1)
            }
        }
        run {
            val children = node.children.filterIsInstance<MemberPageNode>().sortedWith(compareBy({ this@TxtRenderer.GetRank(it) }))
            for (child in children) {
                this.AppendMemberNode(child, depth + 1)
            }
        }
        return this
    }

    private fun StringBuilder.AppendClasslikeNode(node: ClasslikePageNode, depth: Int): StringBuilder {
        val indent = "  ".repeat(depth.coerceAtLeast(0))
        val documentables = node.documentables.sortedWith(compareBy({ this@TxtRenderer.GetRank(it) }))
        for (documentable in documentables) {
            if (documentable is DClasslike) {
                this.append(indent).append("- ").AppendClasslike(documentable)
            } else {
                this.append(indent).append("* ").AppendMember(documentable)
            }
        }
        run {
            val children = node.children.filterIsInstance<ClasslikePageNode>().sortedWith(compareBy({ this@TxtRenderer.GetRank(it) }))
            for (child in children) {
                this.AppendClasslikeNode(child, depth + 1)
            }
        }
        run {
            val children = node.children.filterIsInstance<MemberPageNode>().sortedWith(compareBy({ this@TxtRenderer.GetRank(it) }))
            for (child in children) {
                this.AppendMemberNode(child, depth + 1)
            }
        }
        return this
    }

    private fun StringBuilder.AppendMemberNode(node: MemberPageNode, depth: Int): StringBuilder {
        val indent = "  ".repeat(depth.coerceAtLeast(0))
        val documentables = node.documentables.sortedWith(compareBy({ this@TxtRenderer.GetRank(it) }))
        for (documentable in documentables) {
            this.append(indent).append("* ").AppendMember(documentable)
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
        return when (node) {
            is ClasslikePageNode -> node.documentables.minOf { this.GetRank(it) }
            is MemberPageNode -> node.documentables.minOf { this.GetRank(it) }
            else -> -1000
        }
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
            is DTypeAlias -> 50
            is DProperty -> 60
            is DFunction -> if (documentable.isConstructor) 70 else 71
            else -> 99
        }
    }

//    private fun GetSource(documentable: Documentable): DocumentableSource? {
//        return (documentable as? WithSources)?.sources?.values?.minByOrNull { it.path }
//    }
//
//    private fun GetPath(documentable: Documentable): String {
//        return this.GetSource(documentable)?.path.orEmpty()
//    }
//
//    private fun GetLine(documentable: Documentable): Int {
//        return this.GetSource(documentable)?.computeLineNumber() ?: Int.MAX_VALUE
//    }

}
