plugins {
    id("org.jetbrains.kotlin.jvm") version "2.5.0"
}

repositories {
    mavenCentral()
}

dependencies {
    compileOnly("org.jetbrains.dokka:dokka-core:2.3.1")
    compileOnly("org.jetbrains.dokka:dokka-base:2.3.1")
}

kotlin {
    jvmToolchain(21)
}
