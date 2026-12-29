plugins {
    this.id("org.jetbrains.kotlin.jvm") version "2.5.0" apply false
    this.id("org.jetbrains.kotlin.multiplatform") version "2.4.21" apply false
    this.id("org.jetbrains.dokka") version "2.3.1"
    this.id("base")
}

dependencies {
    this.dokka(this.project(":game-engine-pro"))
    this.dokka(this.project(":game-engine-pro-content"))
    this.dokka(this.project(":game-engine-pro-utility"))
}

// Task with path 'dokkaGeneratePublicationTxt' not found in root project 'game-engine-pro'
//val DokkaTask by tasks.registering {
//    this.dependsOn("dokkaGeneratePublicationTxt")
//}
//
//tasks.named("build") {
//    this.dependsOn(DokkaTask)
//}
