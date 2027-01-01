pluginManagement {
    this.includeBuild("../dokka-txt-plugin")
    this.repositories {
        this.mavenCentral()
        this.gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    this.repositories {
        this.exclusiveContent {
            this.forRepositories(
                this@repositories.maven {
                    this.url = uri("./main/build/dist")
                }
            )
            this.filter {
                this.includeModule("io.github.denis535", "game-engine-pro")
                this.includeModule("io.github.denis535", "game-engine-pro-linuxx64")
                this.includeModule("io.github.denis535", "game-engine-pro-mingwX64")
            }
        }
        this.exclusiveContent {
            this.forRepositories(
                this@repositories.maven {
                    this.url = uri("./content/build/dist")
                }
            )
            this.filter {
                this.includeModule("io.github.denis535", "game-engine-pro-content")
                this.includeModule("io.github.denis535", "game-engine-pro-content-linuxx64")
                this.includeModule("io.github.denis535", "game-engine-pro-content-mingwX64")
            }
        }
        this.exclusiveContent {
            this.forRepositories(
                this@repositories.maven {
                    this.url = uri("./utility/build/dist")
                }
            )
            this.filter {
                this.includeModule("io.github.denis535", "game-engine-pro-utility")
                this.includeModule("io.github.denis535", "game-engine-pro-utility-linuxx64")
                this.includeModule("io.github.denis535", "game-engine-pro-utility-mingwX64")
            }
        }
        this.mavenCentral()
    }
    this.repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
}

plugins {
    this.id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "game-engine-pro"

include(":example")
include(":game-engine-pro")
include(":game-engine-pro-content")
include(":game-engine-pro-utility")
includeBuild("../dokka-txt-plugin")

project(":game-engine-pro").projectDir = File("main")
project(":game-engine-pro-content").projectDir = File("content")
project(":game-engine-pro-utility").projectDir = File("utility")
