pluginManagement {
    this.repositories {
        this.gradlePluginPortal()
        this.mavenCentral()
    }
}

dependencyResolutionManagement {
    this.repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    this.repositories {
        this.mavenCentral()
    }
}

plugins {
    this.id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "game-engine-pro"

include(":example")
include(":game-engine-pro")
include(":game-engine-pro-content")
include(":game-engine-pro-utility")
include(":dokka-txt-renderer")

project(":game-engine-pro").projectDir = File("main")
project(":game-engine-pro-content").projectDir = File("content")
project(":game-engine-pro-utility").projectDir = File("utility")
project(":dokka-txt-renderer").projectDir = File("../dokka-txt-renderer")
