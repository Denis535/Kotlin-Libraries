pluginManagement {
    this.includeBuild("../dokka-txt-plugin")
    this.repositories {
        this.gradlePluginPortal()
        this.mavenLocal()
        this.mavenCentral()
    }
}

dependencyResolutionManagement {
    this.repositoriesMode = RepositoriesMode.PREFER_PROJECT
    this.repositories {
        this.mavenCentral()
    }
}

plugins {
    this.id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "game-framework-pro-extensions"

includeBuild("../dokka-txt-plugin")
