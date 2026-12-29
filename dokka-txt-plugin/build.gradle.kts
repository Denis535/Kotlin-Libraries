plugins {
    this.id("org.jetbrains.kotlin.jvm") version "2.5.0"
}

repositories {
    this.mavenCentral()
}

dependencies {
    this.compileOnly(gradleApi())
    this.compileOnly("org.jetbrains.dokka:dokka-core:2.3.1")
    this.compileOnly("org.jetbrains.dokka:dokka-base:2.3.1")
    this.compileOnly("org.jetbrains.dokka:dokka-gradle-plugin:2.3.1")
}

kotlin {
    this.jvmToolchain(21)
}
