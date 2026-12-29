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

apply(from = rootDir.resolve("gradle/skiko-remap.gradle.kts"))

// read from the file rather than the root project, which keeps this project isolated
val modProperties = rootDir.resolve("stonecutter.properties.toml").readLines().takeWhile { !it.startsWith("[") }
    .mapNotNull { Regex("""^([\w.]+)\s*=\s*"(.*)"$""").find(it)?.destructured?.let { (key, value) -> key to value } }.toMap()

fun dep(name: String): String = modProperties.getValue("deps.$name")

group = modProperties.getValue("mod.group")
version = modProperties.getValue("mod.version")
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
            "-Xwarning-level=CAN_BE_VAL:disabled", // KT-90674
            "-Xreturn-value-checker=disable",
            // parameter checks stay on, because other mods call this API
            "-Xno-call-assertions",
            "-Xno-receiver-assertions",
        )
    }
    explicitApi()
    // KGP's ABI validation has no stable API yet
    @OptIn(ExperimentalAbiValidation::class)
    abiValidation {
        filters.exclude {
            annotatedWith.add("org.polyfrost.compose.InternalPolyComposeApi")
        }
    }
}

tasks.named("checkKotlinAbi") {
    // otherwise the compile finalizer fails the build before updateKotlinAbi gets to run
    mustRunAfter("updateKotlinAbi")
}

tasks.named<KotlinCompile>("compileKotlin") {
    finalizedBy("checkKotlinAbi")
    friendPaths.from(configurations.compileClasspath.map { classpath -> classpath.filter { it.name.startsWith("polycompose-compose-ui") } })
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
