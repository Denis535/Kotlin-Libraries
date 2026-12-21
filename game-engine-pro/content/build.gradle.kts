plugins {
    this.id("org.jetbrains.kotlin.multiplatform") version "2.4.21"
    this.id("signing")
    this.id("maven-publish")
}

kotlin {
    this.mingwX64 {
        this.compilations["main"].cinterops {
            val webp by creating {
                this.definitionFile = file("libs/webp.def")
            }
            val nestegg by creating {
                this.definitionFile = file("libs/nestegg.def")
            }
            val dav1d by creating {
                this.definitionFile = file("libs/dav1d.def")
            }
            val opus by creating {
                this.definitionFile = file("libs/opus.def")
            }
            val opusfile by creating {
                this.definitionFile = file("libs/opusfile.def")
            }
            val cgltf by creating {
                this.definitionFile = file("libs/cgltf.def")
            }
//            val freetype by creating {
//                this.definitionFile = file("libs/freetype.def")
//            }
            val harfbuzz by creating {
                this.definitionFile = file("libs/harfbuzz.def")
            }
        }
    }
    this.linuxX64 {
        this.compilations["main"].cinterops {
            val webp by creating {
                this.definitionFile = file("libs/webp.def")
            }
            val nestegg by creating {
                this.definitionFile = file("libs/nestegg.def")
            }
            val dav1d by creating {
                this.definitionFile = file("libs/dav1d.def")
            }
            val opus by creating {
                this.definitionFile = file("libs/opus.def")
            }
            val opusfile by creating {
                this.definitionFile = file("libs/opusfile.def")
            }
            val cgltf by creating {
                this.definitionFile = file("libs/cgltf.def")
            }
//            val freetype by creating {
//                this.definitionFile = file("libs/freetype.def")
//            }
            val harfbuzz by creating {
                this.definitionFile = file("libs/harfbuzz.def")
            }
        }
    }
    this.sourceSets {
        val commonMain by this.getting {
            this.kotlin.srcDir("sources")
            this.resources.srcDir("resources")
            this.dependencies {
                this.implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0")
            }
        }
        val mingwX64Main by getting {}
        val linuxX64Main by getting {}
    }
}

signing {
    this.useGpgCmd()
    this.sign(publishing.publications)
}

publishing {
    this.publications.withType<MavenPublication>().configureEach {
        this.pom {
            this.name = project.name
            this.description = project.description
            this.url = project.property("url").toString()
            this.licenses {
                this.license {
                    this.name = "MIT License"
                    this.url = "https://opensource.org/licenses/MIT"
                }
            }
            this.developers {
                this.developer {
                    this.id = project.property("developer.id").toString()
                    this.name = project.property("developer.name").toString()
                }
            }
            this.scm {
                this.url = project.property("scm.url").toString()
                this.connection = project.property("scm.connection").toString()
                this.developerConnection = project.property("scm.developerConnection").toString()
            }
        }
    }
    this.repositories {
        this.maven {
            this.name = "Local"
            this.url = uri("build/dist")
        }
    }
}
