@file:OptIn(ExperimentalAbiValidation::class)

import org.gradle.api.tasks.testing.logging.TestExceptionFormat
import org.jetbrains.kotlin.gradle.dsl.ReturnValueCheckerMode
import org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    `java-library`
    `maven-publish`
    kotlin("jvm")
    kotlin("plugin.compose")
    id("org.polyfrost.quality")
}

apply(from = rootProject.file("gradle/skiko-remap.gradle.kts"))

fun dep(name: String): String = rootProject.property("deps.$name") as String

group = rootProject.property("mod.group") as String
version = rootProject.property("mod.version") as String
base.archivesName = "polycompose-core"

val compose = dep("compose")
val twelvemonkeys = dep("twelvemonkeys")

configurations.configureEach {
    exclude(group = "org.jetbrains.skiko")
    exclude(group = "org.jetbrains.compose.ui", module = "ui-skiko")
    exclude(group = "org.jetbrains.compose.ui", module = "ui-skiko-desktop")
    exclude(group = "org.jetbrains.compose.ui", module = "ui")
    exclude(group = "org.jetbrains.compose.ui", module = "ui-desktop")
}

dependencies {
    implementation("org.jetbrains:annotations:${dep("annotations")}")
    compileOnly("org.apache.logging.log4j:log4j-api:${dep("log4j_api")}")

    compileOnly("org.jetbrains.compose.runtime:runtime-desktop:$compose")
    compileOnly("org.jetbrains.kotlinx:kotlinx-coroutines-core:${dep("kotlinx_coroutines")}")
    compileOnly("com.ibm.icu:icu4j:${dep("icu4j")}")
    api("org.jetbrains.compose.foundation:foundation-desktop:$compose")
    api("org.jetbrains.compose.material:material-desktop:$compose")
    api(project(":compose-ui"))
    api("org.jetbrains.compose.ui:ui-util-desktop:$compose")
    for (module in listOf("imageio:imageio-webp", "imageio:imageio-bmp", "imageio:imageio-core", "imageio:imageio-metadata", "common:common-lang", "common:common-io", "common:common-image")) {
        implementation("com.twelvemonkeys.$module:$twelvemonkeys")
    }

    testImplementation(platform("org.junit:junit-bom:${dep("junit")}"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("org.apache.logging.log4j:log4j-core:${dep("log4j_core")}")
    testImplementation("org.jetbrains.compose.runtime:runtime-desktop:$compose")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:${dep("kotlinx_coroutines")}")
    testImplementation("com.ibm.icu:icu4j:${dep("icu4j")}")
}

java {
    withSourcesJar()
    withJavadocJar()
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

kotlin {
    jvmToolchain(21)
    compilerOptions {
        moduleName = "polycompose"
        returnValueCheckerMode.set(ReturnValueCheckerMode.Disabled)
        freeCompilerArgs.addAll(
            "-Xwarning-level=CAN_BE_VAL:disabled", // KT-90674
            "-Xwarning-level=REDUNDANT_VISIBILITY_MODIFIER:disabled",
        )
    }
    explicitApi()
    abiValidation {
        filters.exclude {
            annotatedWith.add("org.jetbrains.annotations.ApiStatus.Internal")
        }
    }
}

tasks.named("checkKotlinAbi") {
    // otherwise the compile finalizer fails the build before updateKotlinAbi gets to run
    mustRunAfter("updateKotlinAbi")
}

tasks.named<KotlinCompile>("compileKotlin") {
    finalizedBy("checkKotlinAbi")
}

tasks.named<KotlinCompile>("compileTestKotlin") {
    compilerOptions.freeCompilerArgs.add("-Xjspecify-annotations=ignore")
}

tasks.withType<Javadoc>().configureEach {
    (options as CoreJavadocOptions).addBooleanOption("Xdoclint:none", true)
}

tasks.named("check") {
    dependsOn("checkKotlinAbi")
}

tasks.named("checkKotlinAbi") {
    mustRunAfter("updateKotlinAbi")
}

tasks.test {
    useJUnitPlatform()
    outputs.upToDateWhen { false }
    testLogging {
        showStackTraces = true
        exceptionFormat = TestExceptionFormat.FULL
    }
}

tasks.jar {
    manifest {
        attributes("Fabric-Loom-Remap" to false)
    }
}

polyfrost {
    publishing { mavenRepositories("releases", "snapshots") }
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            from(components["java"])
            artifactId = "polycompose-core"
            suppressAllPomMetadataWarnings()
        }
    }
}
