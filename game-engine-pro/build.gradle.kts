plugins {
    this.id("org.jetbrains.kotlin.multiplatform") version "2.4.21" apply false
    this.id("org.jetbrains.dokka") version "2.3.1"
    this.id("base")
}

dependencies {
    this.dokkaPlugin(this.project(":dokka-txt-renderer"))
    this.dokka(this.project(":game-engine-pro"))
    this.dokka(this.project(":game-engine-pro-content"))
    this.dokka(this.project(":game-engine-pro-utility"))
}

val DokkaTask by tasks.registering {
    this.dependsOn("dokkaGeneratePublicationHtml")
}

tasks.named("build") {
    this.dependsOn(DokkaTask)
}
