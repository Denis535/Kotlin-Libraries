plugins {
    this.id("org.jetbrains.kotlin.multiplatform")
}

kotlin {
    this.mingwX64 {
        this.binaries {
            this.executable {
                this.baseName = "Example"
                this.entryPoint = "com.denis535.example.Main"
                this.linkerOpts(
//                    "-Wl,--verbose",
                    "-Wl,-subsystem,windows",
                )
            }
        }
    }
    this.linuxX64 {
        this.binaries {
            this.executable {
                this.baseName = "Example"
                this.entryPoint = "com.denis535.example.Main"
                this.linkerOpts(
                    "-L./.third-party/workspace/dist/x86_64-linux-gnu/SDL/lib",
                    "-lSDL3",
//                    "-Wl,--verbose",
                    "-Wl,-rpath,\$ORIGIN",
                    "-Wl,--allow-shlib-undefined",
                )
            }
        }
    }
    this.sourceSets {
        val commonMain by this.getting {
            this.kotlin.srcDir("sources")
            this.resources.srcDir("resources")
            this.dependencies {
//                this.implementation(this.project(":game-engine-pro"))
//                this.implementation(this.project(":game-engine-pro-content"))
//                this.implementation(this.project(":game-engine-pro-utility"))
                this.implementation("io.github.denis535:game-engine-pro:+")
                this.implementation("io.github.denis535:game-engine-pro-content:+")
                this.implementation("io.github.denis535:game-engine-pro-utility:+")
            }
        }
        val mingwX64Main by getting {}
        val linuxX64Main by getting {}
    }
}

val OperationSystem = System.getProperty("os.name")!!
if (OperationSystem.lowercase().contains("windows")) {
    tasks.register<Exec>("run") {
        val executable = kotlin.mingwX64().binaries.getExecutable("DEBUG")
        this.dependsOn(executable.linkTaskProvider)
        this.environment(
            "PATH", listOfNotNull(
                "../.third-party/workspace/dist/x86_64-w64-mingw32/SDL/lib",
                System.getenv("PATH")
            ).joinToString(";")
        )
        this.commandLine(executable.outputFile)
    }
} else if (OperationSystem.lowercase().contains("linux")) {
    tasks.register<Exec>("run") {
        val executable = kotlin.linuxX64().binaries.getExecutable("DEBUG")
        this.dependsOn(executable.linkTaskProvider)
        this.environment(
            "LD_LIBRARY_PATH", listOfNotNull(
                "../.third-party/workspace/dist/x86_64-linux-gnu/SDL/lib",
                System.getenv("LD_LIBRARY_PATH")
            ).joinToString(":")
        )
        this.commandLine(executable.outputFile)
    }
}
