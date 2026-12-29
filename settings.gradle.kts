pluginManagement {
    repositories {
        mavenCentral()
        exclusiveContent {
            forRepository { maven("https://repo.polyfrost.org/releases") { name = "PolyfrostReleases" } }
            filter { includeGroupAndSubgroups("org.polyfrost") }
        }
        exclusiveContent {
            forRepository { maven("https://maven.fabricmc.net/") { name = "FabricMC" } }
            filter { includeGroupAndSubgroups("net.fabricmc") }
        }
        exclusiveContent {
            forRepository { maven("https://maven.ornithemc.net/releases") { name = "OrnitheMC" } }
            filter {
                includeGroupAndSubgroups("net.ornithemc")
                includeGroup("io.github.gaming32")
            }
        }
        exclusiveContent {
            forRepository { maven("https://maven.kikugie.dev/releases") { name = "KikuGie" } }
            filter { includeGroup("dev.kikugie") }
        }
        exclusiveContent {
            forRepository { maven("https://maven.kikugie.dev/snapshots") { name = "KikuGieSnapshots" } }
            filter { includeGroup("dev.kikugie.fletching-table") }
        }
        exclusiveContent {
            forRepository { gradlePluginPortal() }
            filter {
                includeGroup("me.modmuss50")
                includeGroup("net.ltgt.gradle")
                includeGroup("org.jetbrains.intellij.plugins")
                includeGroup("org.gradle.toolchains")
                includeGroup("gradle.plugin.org.jetbrains.gradle.plugin.idea-ext")
            }
        }
    }
}

plugins {
    id("org.polyfrost.mod.settings") version "0.1.+"
}

polyfrost {
    versions(
        "1.8.9-ornithe",
        "1.20.1-fabric", "1.20.1-forge",
        "1.21.1-fabric", "1.21.1-neoforge",
        "1.21.11-fabric", "1.21.11-neoforge",
        "26.1-fabric", "26.1-neoforge",
        "26.2-fabric", "26.2-neoforge",
        "26.3-fabric", "26.3-neoforge",
        "26.4-fabric", "26.4-neoforge",
    )
    vcsVersion = "26.4-fabric"
}

include(":core")
include(":nodes")
include(":compose-ui")
