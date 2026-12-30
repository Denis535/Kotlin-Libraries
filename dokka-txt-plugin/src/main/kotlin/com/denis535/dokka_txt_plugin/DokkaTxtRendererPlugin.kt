package com.denis535.dokka_txt_plugin

import java.io.*
import org.jetbrains.dokka.*
import org.jetbrains.dokka.base.*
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
        when (documentable) {
            is DClass -> {
                val visibility = documentable.visibility.values.firstOrNull()
                val modifiers = documentable.modifier.values
                val generics = documentable.generics
                val supertypes = documentable.supertypes.values.firstOrNull()
                run {
                    this.append(visibility?.name ?: "public").append(" ")
                    for (modifier in modifiers) {
                        if (modifier.name.isNotEmpty()) {
                            this.append(modifier.name).append(" ")
                        }
                    }
                    this.append("class").append(" ").append(documentable.name)
                    if (generics.isNotEmpty()) {
                        this.append("<").append(generics.joinToString(", ") { it.name }).append(">")
                    }
                    if (!supertypes.isNullOrEmpty()) {
                        this.append(" : ").append(
                            supertypes.joinToString(", ") { it.typeConstructor.dri.classNames ?: "Unknown" }
                        )
                    }
                    this.appendLine()
                }
            }
            is DInterface -> {
                val visibility = documentable.visibility.values.firstOrNull()
                val modifiers = documentable.modifier.values
                val generics = documentable.generics
                val supertypes = documentable.supertypes.values.firstOrNull()
                run {
                    this.append(visibility?.name ?: "public").append(" ")
                    for (modifier in modifiers) {
                        if (modifier.name.isNotEmpty()) {
                            this.append(modifier.name).append(" ")
                        }
                    }
                    this.append("interface").append(" ").append(documentable.name)
                    if (generics.isNotEmpty()) {
                        this.append("<").append(generics.joinToString(", ") { it.name }).append(">")
                    }
                    if (!supertypes.isNullOrEmpty()) {
                        this.append(" : ").append(
                            supertypes.joinToString(", ") { it.typeConstructor.dri.classNames ?: "Unknown" }
                        )
                    }
                    this.appendLine()
                }
            }
            is DEnum -> {
                val visibility = documentable.visibility.values.firstOrNull()
                val supertypes = documentable.supertypes.values.firstOrNull()
                run {
                    this.append(visibility?.name ?: "public").append(" ")
                    this.append("enum").append(" ").append(documentable.name)
                    if (!supertypes.isNullOrEmpty()) {
                        this.append(" : ").append(
                            supertypes.joinToString(", ") { it.typeConstructor.dri.classNames ?: "Unknown" }
                        )
                    }
                    this.appendLine()
                }
            }
            is DAnnotation -> {
                val visibility = documentable.visibility.values.firstOrNull()
                val generics = documentable.generics
                run {
                    this.append(visibility?.name ?: "public").append(" ")
                    this.append("annotation").append(" ").append(documentable.name)
                    if (generics.isNotEmpty()) {
                        this.append("<").append(generics.joinToString(", ") { it.name }).append(">")
                    }
                    this.appendLine()
                }
            }
            is DObject -> {
                val visibility = documentable.visibility.values.firstOrNull()
                val supertypes = documentable.supertypes.values.firstOrNull()
                run {
                    this.append(visibility?.name ?: "public").append(" ")
                    this.append("object").append(" ").append(documentable.name)
                    if (!supertypes.isNullOrEmpty()) {
                        this.append(" : ").append(
                            supertypes.joinToString(", ") { it.typeConstructor.dri.classNames ?: "Unknown" }
                        )
                    }
                    this.appendLine()
                }
            }
        }
    }

//    private fun StringBuilder.AppendMember(documentable: Documentable) {
//        when (documentable) {
//            is DProperty -> {
//            }
//            is DFunction -> {
//                if (documentable.isConstructor) {
//
//                } else {
//
//                }
//            }
//            else -> {
//
//            }
//        }
//    }

    private fun GetRank(node: PageNode): Int {
        if (node !is ClasslikePageNode) return -100
        return when (val documentable = node.documentables.firstOrNull()) {
            is DInterface -> {
                val modifiers = documentable.modifier.values.map { it.name }
                when {
                    "sealed" in modifiers -> 0
                    else -> 1
                }
            }
            is DClass -> {
                val modifiers = documentable.modifier.values.map { it.name }
                val extras = documentable.extra[AdditionalModifiers]?.content?.values?.flatten().orEmpty()
                when {
                    "abstract" in modifiers -> 10
                    "sealed" in modifiers -> 11
                    "open" in modifiers -> 12
                    else -> {
                        if (ExtraModifiers.KotlinOnlyModifiers.Value in extras) {
                            15
                        } else if (ExtraModifiers.KotlinOnlyModifiers.Data in extras) {
                            14
                        } else {
                            13
                        }
                    }
                }
            }
            is DObject -> 20
            is DAnnotation -> 30
            is DEnum -> 40
            is DTypeAlias -> 50
            else -> 100
        }
    }

}
