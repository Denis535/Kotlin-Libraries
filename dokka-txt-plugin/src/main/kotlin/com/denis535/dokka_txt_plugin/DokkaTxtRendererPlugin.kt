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
        when (node) {
            is ModulePageNode -> {
                if (depth > 0) this.append("  ".repeat(depth))
                this.append("module").append(" ").appendLine(node.name)
            }
            is PackagePageNode -> {
                if (depth > 0) this.append("  ".repeat(depth))
                this.append("package").append(" ").appendLine(node.name)
            }
            is MemberPageNode -> {
                when (val documentable = node.documentables.firstOrNull()) {
                    is DProperty -> {
                        if (depth > 0) this.append("  ".repeat(depth))
                        this.append("* ").append("property").append(" ").appendLine(documentable.name)
                    }
                    is DFunction -> {
                        if (documentable.isConstructor) {
                            if (depth > 0) this.append("  ".repeat(depth))
                            this.append("* ").append("constructor").append(" ").appendLine(documentable.name)
                        } else {
                            if (depth > 0) this.append("  ".repeat(depth))
                            this.append("* ").append("function").append(" ").appendLine(documentable.name)
                        }
                    }
                }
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
            is DObject -> documentable.copy(extra = PropertyContainer.empty())
            is DInterface -> documentable.copy(extra = PropertyContainer.empty())
            is DClass -> documentable.copy(constructors = emptyList(), extra = PropertyContainer.empty())
            is DAnnotation -> documentable.copy(constructors = emptyList(), extra = PropertyContainer.empty())
            is DEnum -> documentable.copy(constructors = emptyList(), extra = PropertyContainer.empty())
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
        if (node is MemberPageNode) {
            return when (val documentable = node.documentables.firstOrNull()) {
                is DProperty -> 0
                is DFunction -> if (documentable.isConstructor) 1 else 2
                else -> 3
            }
        }
        if (node is ClasslikePageNode) {
            return when (val documentable = node.documentables.firstOrNull()) {
                is DObject -> 10
                is DInterface -> {
                    val modifiers = documentable.modifier.values.map { it.name }
                    when {
                        "sealed" in modifiers -> 20
                        else -> 21
                    }
                }
                is DClass -> {
                    val modifiers = documentable.modifier.values.map { it.name }
                    val extras = documentable.extra[AdditionalModifiers]?.content?.values?.flatten().orEmpty()
                    when {
                        "abstract" in modifiers -> 30
                        "sealed" in modifiers -> 31
                        "open" in modifiers -> 32
                        else -> {
                            if (ExtraModifiers.KotlinOnlyModifiers.Value in extras) {
                                35
                            } else if (ExtraModifiers.KotlinOnlyModifiers.Data in extras) {
                                34
                            } else {
                                33
                            }
                        }
                    }
                }
                is DAnnotation -> 40
                is DEnum -> 50
                is DEnumEntry -> 60
                is DTypeAlias -> 70
                else -> 100
            }
        }
        return -1000
    }

}
