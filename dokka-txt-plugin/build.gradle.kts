plugins {
    this.id("org.jetbrains.kotlin.jvm") version "2.5.0"
    this.id("java-gradle-plugin")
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

gradlePlugin {
    plugins {
        this.create("dokkaTxt") {
            this.id = "com.denis535.dokka-txt"
            this.implementationClass = "com.denis535.dokka_txt_plugin.DokkaTxtPlugin"
        }
    }
}
