import org.gradle.api.tasks.testing.logging.TestExceptionFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinVersion
import org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    `java-library`
    `maven-publish`
    kotlin("jvm")
    kotlin("plugin.compose")
    id("org.polyfrost.quality")
}

val modProperties = rootDir.resolve("stonecutter.properties.toml").readLines().takeWhile { !it.startsWith("[") }
    .mapNotNull { Regex("""^([\w.]+)\s*=\s*"(.*)"$""").find(it)?.destructured?.let { (key, value) -> key to value } }.toMap()

fun dep(name: String): String = modProperties.getValue("deps.$name")

group = modProperties.getValue("mod.group")
version = modProperties.getValue("mod.version")
base.archivesName = "polycompose-nodes"

val compose = dep("compose")

configurations.configureEach {
    exclude(group = "org.jetbrains.skiko")
    exclude(group = "org.jetbrains.compose.ui", module = "ui-skiko")
    exclude(group = "org.jetbrains.compose.ui", module = "ui-skiko-desktop")
    exclude(group = "org.jetbrains.compose.ui", module = "ui")
    exclude(group = "org.jetbrains.compose.ui", module = "ui-desktop")
}

dependencies {
    api(project(":core"))
    compileOnly("org.apache.logging.log4j:log4j-api:${dep("log4j_api")}")
    compileOnly("org.jetbrains.compose.runtime:runtime-desktop:$compose")
    compileOnly("org.jetbrains.kotlinx:kotlinx-coroutines-core:${dep("kotlinx_coroutines")}")

    testImplementation(platform("org.junit:junit-bom:${dep("junit")}"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("org.apache.logging.log4j:log4j-core:${dep("log4j_core")}")
    testImplementation("org.jetbrains.compose.runtime:runtime-desktop:$compose")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:${dep("kotlinx_coroutines")}")
}

java {
    withSourcesJar()
    withJavadocJar()
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

kotlin {
    jvmToolchain(21)
    compilerOptions {
        moduleName = "polycompose"
        jvmTarget = JvmTarget.JVM_17
        apiVersion = KotlinVersion.KOTLIN_2_4
        optIn.add("org.polyfrost.compose.InternalPolyComposeApi")
        freeCompilerArgs.addAll(
            "-Xjdk-release=17",
            "-Xwarning-level=CAN_BE_VAL:disabled",
            "-Xreturn-value-checker=disable",
            "-Xno-call-assertions",
            "-Xno-receiver-assertions",
        )
    }
    explicitApi()
    @OptIn(ExperimentalAbiValidation::class)
    abiValidation {
        filters.exclude {
            annotatedWith.add("org.polyfrost.compose.InternalPolyComposeApi")
        }
    }
}

tasks.named("checkKotlinAbi") {
    mustRunAfter("updateKotlinAbi")
}

tasks.named<KotlinCompile>("compileKotlin") {
    finalizedBy("checkKotlinAbi")
    friendPaths.from(configurations.compileClasspath.map { classpath -> classpath.filter { "/core/build/" in it.invariantSeparatorsPath } })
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

tasks.test {
    useJUnitPlatform()
    outputs.upToDateWhen { false }
    testLogging {
        showStackTraces = true
        exceptionFormat = TestExceptionFormat.FULL
    }
}

tasks.jar {
    rename("polycompose.kotlin_module", "polycompose-nodes.kotlin_module")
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
            artifactId = "polycompose-nodes"
            suppressAllPomMetadataWarnings()
        }
    }
}
