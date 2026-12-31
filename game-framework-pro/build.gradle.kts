import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    this.id("org.jetbrains.kotlin.multiplatform") version "2.4.21"
    this.id("org.jetbrains.dokka") version "2.3.1"
    this.id("com.denis535.dokka-txt")
    this.id("signing")
    this.id("maven-publish")
//    this.id("io.github.gradle-nexus.publish-plugin") version "2.0.0"
}

kotlin {
    this.jvm {}
    this.jvmToolchain {
        this.languageVersion = JavaLanguageVersion.of(21)
    }
    this.js {
        this.browser()
        this.nodejs()
    }
    @OptIn(ExperimentalWasmDsl::class)
    this.wasmJs {
        this.browser()
        this.nodejs()
    }
    this.mingwX64()
    this.linuxX64()
    this.linuxArm64()
    this.androidNativeArm32()
    this.androidNativeArm64()
    this.androidNativeX86()
    this.androidNativeX64()
    this.sourceSets {
        val commonMain = this.getByName("commonMain") {
            this.dependencies {
                this.api("io.github.denis535:state-machine-pro:1.2.0")
                this.api("io.github.denis535:tree-machine-pro:1.2.0")
            }
        }
        val jvmTest = this.getByName("jvmTest") {
            this.dependencies {
                this.implementation(this.kotlin("test"))
                this.implementation("org.junit.jupiter:junit-jupiter:6.1.3")
            }
        }
    }
}

dokka {
    this.dokkaPublications.txt {
        this.outputDirectory = layout.projectDirectory.dir("api-reference")
    }
}

signing {
    this.useGpgCmd()
    this.sign(publishing.publications)
}

publishing {
    this.repositories {
        this.maven {
            this.name = "Local"
            this.url = uri("build/dist")
        }
    }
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
                this.connection = project.property("scm.connection").toString()
                this.developerConnection = project.property("scm.developerConnection").toString()
                this.url = project.property("scm.url").toString()
            }
        }
    }
}

//nexusPublishing {
//    this.repositories {
//        this.sonatype {
//            this.nexusUrl = uri("https://ossrh-staging-api.central.sonatype.com/service/local/")
//            this.snapshotRepositoryUrl = uri("https://ossrh-stage.sonatype.org/content/repositories/snapshots/")
//            this.username = System.getenv("SONATYPE_USERNAME")
//            this.password = System.getenv("SONATYPE_PASSWORD")
//        }
//    }
//}

tasks.named<Test>("jvmTest") {
    this.useJUnitPlatform()
}

tasks.register("test") {
    this.dependsOn("jvmTest")
    this.group = "verification"
    this.description = "Run all tests"
}
