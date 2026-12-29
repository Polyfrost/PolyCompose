import dev.kikugie.loomx.LoomCompatProjectExtension
import net.fabricmc.loom.api.fabricapi.FabricApiExtension
import net.fabricmc.loom.build.nesting.NestableJarGenerationTask
import net.fabricmc.loom.task.NestJarsAction
import net.neoforged.moddevgradle.dsl.NeoForgeExtension
import net.neoforged.moddevgradle.tasks.JarJar
import org.gradle.api.artifacts.component.ModuleComponentIdentifier
import org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile
import java.nio.file.FileSystems
import java.nio.file.Files

plugins {
    id("org.polyfrost.mod")
    kotlin("jvm")
    kotlin("plugin.compose")
}

val mcVersion = sc.current.version
val loader = sc.current.project.substringAfterLast('-')
val isOrnithe = loader == "ornithe"
val isForgeLike = loader == "neoforge" || loader == "forge"

fun dep(name: String): String = polyfrost.prop("deps.$name")

val compose = dep("compose")
val twelvemonkeys = dep("twelvemonkeys")
val fabricLanguageKotlinVersion = dep("fabric_language_kotlin")
val controlifyVersion = polyfrost.propOrNull("deps.controlify")
val controlify4Version = polyfrost.propOrNull("deps.controlify4")

sc.constants["controlify"] = controlifyVersion != null && loader != "forge"
sc.constants["controlify4"] = controlify4Version != null && loader != "forge"

group = polyfrost.prop("mod.group")

polyfrost {
    fabricApi = false
    if (mcVersion != "1.20.1") javaSource = 21
    jarName = "{id}-{mc}-{loaderId}"
    jarVersion = "{version}"
    jarLicense = false
    buildInfo = false
    mixinConstraints()
    lint {
        ignoreLangKeys("polycompose.ui.disable")
    }
    modJson {
        property("flk_version", fabricLanguageKotlinVersion)
        optionalMixins("mixins.polycompose.optional.json")
        onlyOn("ornithe") {
            depends("osl-core", ">=0.10.0")
            depends("osl-resource-loader", ">=0.8.0")
            depends("pylon", ">=0.2.4")
            depends("osl-keybinds", ">=0.3.0")
            depends("osl-localization", ">=0.1.1")
        }
        onlyOn("fabric") {
            field("custom.modmenu")
        }
    }
    publishing {
        displayName = "{version}"
        rawChangelog = true
        maven = true
        mavenDependencies = true
        mavenPublication = "mavenJava"
        mavenRepositories("releases", "snapshots")
        if (!isOrnithe) {
            modrinth { requires("fabric-api") }
            curseforge { requires("fabric-api") }
        }
    }
}

configurations.configureEach {
    exclude(group = "org.jetbrains.skiko")
    if (name != "skikoUi") {
        exclude(group = "org.jetbrains.compose.ui", module = "ui-skiko")
        exclude(group = "org.jetbrains.compose.ui", module = "ui-skiko-desktop")
    }
    if (name != "composeBundle") {
        exclude(group = "org.jetbrains.compose.ui", module = "ui")
        exclude(group = "org.jetbrains.compose.ui", module = "ui-desktop")
    }
}

val stbNatives = configurations.create("stbNatives") { isTransitive = false }
val twelvemonkeysModules = listOf("imageio:imageio-webp", "imageio:imageio-bmp", "imageio:imageio-core", "imageio:imageio-metadata", "common:common-lang", "common:common-io", "common:common-image")
val library = if (isForgeLike) "compileOnlyApi" else "api"

interface Injected {
    @get:Inject val archives: ArchiveOperations
}

dependencies {
    if (isOrnithe) {
        "modApi"("pl.tomgirl:pylon:${dep("pylon")}")
        "modCompileOnly"("dev.rdh:argentum:${dep("argentum")}") { isTransitive = false }
        val lwjglStb = "org.lwjgl:lwjgl-stb:3.4.3"
        api(lwjglStb) { isTransitive = false }
        "include"(lwjglStb)
        val stbPlatforms = listOf("linux", "linux-arm32", "linux-arm64", "linux-ppc64le", "linux-riscv64", "freebsd", "macos", "macos-arm64", "windows", "windows-x86", "windows-arm64")
        for (natives in stbPlatforms) {
            stbNatives("$lwjglStb:natives-$natives")
        }
        "modImplementation"("net.fabricmc:fabric-language-kotlin:$fabricLanguageKotlinVersion")
    } else if (isForgeLike) {
        if (loader == "neoforge") {
            controlify4Version?.let { compileOnly("maven.modrinth:DOUdJVEm:$it") { isTransitive = false } }
            controlifyVersion?.let { compileOnly("maven.modrinth:controlify:$it") { isTransitive = false } }
        }
    } else {
        api("net.fabricmc:fabric-language-kotlin:$fabricLanguageKotlinVersion") { isTransitive = false }
        val fabricApi = project.extensions.getByType<FabricApiExtension>()
        for (module in listOf("fabric-api-base", "fabric-resource-loader-${dep("fabric_resource_loader")}")) {
            // FabricApiExtension.module is marked @ApiStatus.Experimental
            @Suppress("UnstableApiUsage")
            val dependency = fabricApi.module(module, dep("fabric_api"))
            "modImplementation"(dependency)
            "include"(dependency)
        }
        // Both Controlify versions have a ControlifyApi class. The first one wins, and only the v4 code calls it.
        // The project ID stands in for the slug, so Gradle doesn't merge the two versions into one
        controlify4Version?.let { "modCompileOnly"("maven.modrinth:DOUdJVEm:$it") { isTransitive = false } }
        controlifyVersion?.let { "modCompileOnly"("maven.modrinth:controlify:$it") { isTransitive = false } }
    }

    library("org.jetbrains.compose.runtime:runtime-desktop:$compose")
    library("org.jetbrains.compose.foundation:foundation-desktop:$compose")
    library("org.jetbrains.compose.material:material-desktop:$compose")
    library(project(":compose-ui"))
    library("org.jetbrains.compose.ui:ui-util-desktop:$compose")
    library("org.jetbrains.compose.ui:ui-backhandler-desktop:$compose")
    compileOnly("androidx.navigationevent:navigationevent-compose-desktop:1.1.1")
    library("org.jetbrains.androidx.navigation:navigation-compose:${dep("compose_navigation")}")
    library("org.jetbrains.androidx.lifecycle:lifecycle-runtime-compose:${dep("lifecycle")}")
    library("org.jetbrains.androidx.lifecycle:lifecycle-viewmodel-compose:${dep("viewmodel")}")

    library(project(":core"))
    if (isForgeLike) {
        compileOnly(project(":nodes"))
    } else {
        implementation(project(":nodes"))
        "include"(project(":core"))
        "include"(project(":nodes"))
        for (module in twelvemonkeysModules) {
            "include"("com.twelvemonkeys.$module:$twelvemonkeys")
        }
    }
}

val composeBundle: Configuration = configurations.create("composeBundle") {
    isCanBeConsumed = false
    isTransitive = true
    exclude(group = "org.jetbrains.kotlin")
    exclude(group = "org.jetbrains.androidx.lifecycle")
    for (module in listOf("navigation-common", "navigation-runtime")) {
        exclude(group = "org.jetbrains.androidx.navigation", module = module)
        exclude(group = "org.jetbrains.androidx.navigation", module = "$module-desktop")
    }
    exclude(group = "org.jetbrains.kotlinx")
    exclude(group = "org.jetbrains", module = "annotations")
    exclude(group = "org.jetbrains.compose.runtime")
    // gradle/skiko-remap.gradle.kts registers the transform that produces this attribute
    attributes.attribute(Attribute.of("org.polyfrost.compose.skiko-remapped", Boolean::class.javaObjectType), true)
}

dependencies {
    composeBundle("androidx.compose.runtime:runtime-desktop:${dep("androidx_compose_runtime")}")
    composeBundle("androidx.compose.runtime:runtime-saveable-desktop:${dep("androidx_compose_runtime")}")
    composeBundle("org.jetbrains.compose.foundation:foundation-desktop:$compose")
    composeBundle("org.jetbrains.compose.material:material-desktop:$compose")
    composeBundle("org.jetbrains.compose.ui:ui-desktop:$compose")
    composeBundle("org.jetbrains.compose.ui:ui-util-desktop:$compose")
    composeBundle("org.jetbrains.compose.ui:ui-backhandler-desktop:$compose")
    composeBundle("org.jetbrains.compose.components:components-resources-desktop:$compose")
    composeBundle("org.jetbrains.androidx.navigation:navigation-compose:${dep("compose_navigation")}")
    composeBundle("androidx.navigation:navigation-runtime-desktop:${dep("compose_navigation")}")
    composeBundle("org.jetbrains.androidx.lifecycle:lifecycle-runtime-compose:${dep("lifecycle")}")
    composeBundle("org.jetbrains.androidx.lifecycle:lifecycle-viewmodel-compose:${dep("viewmodel")}")
}

apply(from = rootDir.resolve("gradle/skiko-remap.gradle.kts"))

val bundleArtifacts = composeBundle.incoming.artifacts.resolvedArtifacts

val supersededBundleJars = bundleArtifacts.map { artifacts ->
    fun rank(version: String): List<Long> {
        val numbers = version.substringBefore('-').split('.').map { it.toLongOrNull() ?: 0L }
        return numbers + (if ('-' in version) 0L else 1L)
    }

    fun isOlder(a: String, b: String): Boolean {
        val x = rank(a)
        val y = rank(b)
        for (i in 0 until maxOf(x.size, y.size)) {
            val l = x.getOrElse(i) { 0L }
            val r = y.getOrElse(i) { 0L }
            if (l != r) return l < r
        }
        return false
    }

    val modules = artifacts.mapNotNull { artifact -> (artifact.id.componentIdentifier as? ModuleComponentIdentifier)?.let { it to artifact.file } }
    val platformVersions = modules.filter { (id, _) -> id.group.startsWith("androidx.") }.associate { (id, _) -> id.module to id.version }
    modules.filter { (id, _) ->
        val platform = platformVersions[id.module]
        id.group.startsWith("org.jetbrains.androidx.") && platform != null && isOlder(id.version, platform)
    }.map { it.second.name }
}

fun bundleNestedLibraries() {
    val processComposeBundle = tasks.register<NestableJarGenerationTask>("processComposeBundle") {
        from(composeBundle)
        outputDirectory = layout.buildDirectory.dir(name)
        uncompressNestedJars = true

        val nestedVersionTag = 1
        val nestedJars = outputDirectory
        inputs.property("nestedVersionTag", nestedVersionTag)
        doLast {
            val versionField = Regex("\"version\"\\s*:\\s*\"([^\"]+)\"")
            fun tagged(version: String): String {
                val core = version.substringBefore('+')
                val build = version.substringAfter('+', "")
                val tagged = if ('-' in core) "$core.polycompose.$nestedVersionTag" else "$core.$nestedVersionTag+polycompose"
                val separator = if ('+' in tagged) "." else "+"
                return if (build.isEmpty()) tagged else "$tagged$separator$build"
            }
            for (jar in nestedJars.get().asFile.listFiles { file -> file.name.endsWith(".jar") }.orEmpty()) {
                FileSystems.newFileSystem(jar.toPath()).use { zip ->
                    val modJson = zip.getPath("fabric.mod.json")
                    if (!Files.exists(modJson)) return@use
                    val json = Files.readString(modJson)
                    if ("fabric-loom:generated" !in json) return@use
                    val version = checkNotNull(versionField.find(json)?.groups?.get(1)) { "No version in ${jar.name}!/fabric.mod.json" }
                    val modified = Files.getLastModifiedTime(modJson)
                    Files.writeString(modJson, json.replaceRange(version.range, tagged(version.value)))
                    Files.setLastModifiedTime(modJson, modified)
                }
            }
        }

        val supersededJars = supersededBundleJars
        val artifacts = bundleArtifacts
        doLast {
            for (name in supersededJars.get()) nestedJars.get().asFile.resolve(name).delete()
        }
        doFirst {
            val collisions = artifacts.get()
                .groupBy { it.file.name }
                .filterValues { it.size > 1 }
            check(collisions.isEmpty()) {
                "Nested jar filename collisions in the Compose bundle, exclude the redundant artifacts:\n" +
                    collisions.entries.joinToString("\n") { (name, artifacts) ->
                        "  $name -> ${artifacts.map { it.id.componentIdentifier.displayName }}"
                    }
            }
        }
    }

    the<LoomCompatProjectExtension>().modJar.configure {
        dependsOn(processComposeBundle, "verifySkikoRemap")
        NestJarsAction.addToTask(this, fileTree(processComposeBundle.flatMap { it.outputDirectory }).matching { include("*.jar") })
    }
}

fun bundleMergedLibraries() {
    val ownLibraries = configurations.create("ownLibraries") {
        isCanBeConsumed = false
        isTransitive = false
        attributes {
            attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage.JAVA_RUNTIME))
            attribute(Category.CATEGORY_ATTRIBUTE, objects.named(Category.LIBRARY))
            attribute(LibraryElements.LIBRARY_ELEMENTS_ATTRIBUTE, objects.named(LibraryElements.JAR))
        }
    }
    dependencies {
        ownLibraries(project(":core"))
        ownLibraries(project(":nodes"))
        ownLibraries("org.jetbrains.kotlinx:atomicfu-jvm:${dep("atomicfu")}")
    }

    extra["mergedLibraries"] = ownLibraries.elements.zip(composeBundle.elements) { own, compose -> own + compose }
        .zip(supersededBundleJars) { jars, superseded -> jars.filter { it.asFile.name !in superseded } }
    apply(from = rootDir.resolve("gradle/merge-libraries.gradle.kts"))

    val dispatcherClasses = "org/polyfrost/compose/dispatch/"
    tasks.named("mergeLibraries") {
        checkNotNull(property("skipped")).withGroovyBuilder { "add"("$dispatcherClasses.*") }
    }
    val archives = objects.newInstance<Injected>().archives
    val dispatcherJar = tasks.register<Jar>("dispatcherJar") {
        from(ownLibraries.elements.map { jars -> jars.map { archives.zipTree(it) } }) {
            include("$dispatcherClasses**", "META-INF/services/kotlinx.coroutines.internal.MainDispatcherFactory")
        }
        archiveBaseName = "polycompose-dispatcher"
        archiveClassifier = ""
        destinationDirectory = layout.buildDirectory.dir(name)
        manifest.attributes(
            "FMLModType" to "LIBRARY",
            "Automatic-Module-Name" to "org.polyfrost.polycompose.dispatcher",
            "Implementation-Version" to archiveVersion.get(),
        )
    }

    val mergedJar = files(tasks.named("mergeLibraries"))
    val runLibraries = JarJar.registerWithConfiguration(project, "runLibraries")
    val runLibrariesJar = tasks.register<Jar>("runLibrariesJar") {
        from(runLibraries)
        archiveClassifier = "run-libraries"
        destinationDirectory = layout.buildDirectory.dir(name)
        manifest.attributes("FMLModType" to "GAMELIBRARY", "Automatic-Module-Name" to "org.polyfrost.polycompose.runlibraries")
    }
    dependencies {
        runtimeOnly(mergedJar)
        runtimeOnly(files(dispatcherJar))
        runtimeOnly(files(runLibrariesJar))
        "jarJar"(mergedJar)
        "jarJar"(files(dispatcherJar))
        for (module in twelvemonkeysModules) {
            for (configuration in listOf("runLibraries", "jarJar")) {
                configuration("com.twelvemonkeys.$module:$twelvemonkeys") { isTransitive = false }
            }
        }
    }
}

if (isForgeLike) bundleMergedLibraries() else bundleNestedLibraries()

if (loader == "neoforge" && sc.eval(mcVersion, ">= 1.21.8")) {
    configure<NeoForgeExtension> { interfaceInjectionData.from(rootDir.resolve("gradle/interface-injections.json")) }
}

if (isForgeLike) {
    if (loader == "neoforge") configure<NeoForgeExtension> { addModdingDependenciesTo(sourceSets.test.get()) }
    dependencies { testRuntimeOnly("org.junit.platform:junit-platform-launcher:${dep("junit")}") }
    tasks.test {
        failOnNoDiscoveredTests = false
        // Scenes need the mixins, which only Fabric's test runner applies
        exclude("**/SceneFailureTest.class", "**/SceneDispatcherTest.class")
    }
}

kotlin {
    @OptIn(ExperimentalAbiValidation::class)
    abiValidation {
        referenceDumpDir = rootDir.resolve("api")
        filters.exclude {
            annotatedWith.add("org.polyfrost.compose.InternalPolyComposeApi")
            byNames.addAll("org.polyfrost.compose.minecraft.mixin.**", "org.polyfrost.compose.minecraft.PolyCompose*MixinPlugin")
        }
    }
}

tasks.named("checkKotlinAbi") {
    mustRunAfter("updateKotlinAbi")
}

tasks.named("check") {
    dependsOn("checkKotlinAbi")
}

tasks.withType<KotlinCompile>().configureEach {
    friendPaths.from(configurations.compileClasspath.map { classpath -> classpath.filter { "/core/build/" in it.invariantSeparatorsPath } })
    compilerOptions {
        optIn.add("org.polyfrost.compose.InternalPolyComposeApi")
        freeCompilerArgs.addAll(
            "-Xdont-warn-on-error-suppression",
            "-Xwarning-level=CAN_BE_VAL:disabled", // KT-90674
            "-Xreturn-value-checker=disable",
        )
        if (isForgeLike) freeCompilerArgs.add("-Xwarning-level=DEPRECATION:disabled")
    }
}

if (loader == "forge") {
    configurations.named("reobfApiElements") { extendsFrom(configurations.compileOnlyApi.get()) }
    tasks.compileJava { options.compilerArgs.add("-AMSG_MIXIN_SOFT_TARGET_IS_PUBLIC=note") }
}

tasks.processResources {
    if (isOrnithe) {
        val archives = objects.newInstance<Injected>().archives
        from(stbNatives.elements.map { jars -> jars.map { archives.zipTree(it) } }) {
            exclude("META-INF/MANIFEST.MF", "META-INF/INDEX.LIST", "META-INF/versions/**")
        }
    }
    if (isForgeLike) {
        val compiledAgainst = "\"[${polyfrost.prop("deps.$loader")},)\""
        val minimum = "\"[${polyfrost.prop("mod.min_loader")},)\""
        inputs.property("minimumLoader", minimum)
        filesMatching("META-INF/*mods.toml") {
            filter { it.replace(compiledAgainst, minimum) }
        }
    }
    if (sc.eval(mcVersion, ">= 26.4")) {
        // Stonecutter doesn't process JSON, and 26.4 renamed vanilla's fullscreen vertex shader
        filesMatching("assets/polycompose/post_effect/*.json") {
            filter { it.replace("minecraft:core/screenquad", "minecraft:core/screentriangle") }
        }
    }
    if (controlifyVersion == null) exclude("META-INF/services/dev.isxander.controlify.api.entrypoint.ControlifyEntrypoint")
    if (controlify4Version == null) exclude("META-INF/services/dev.isxander.controlify.api.ControlifyEntrypoint")
    if (sc.eval(mcVersion, "< 1.21.8")) {
        exclude("assets/polycompose/post_effect/**")
        exclude("assets/polycompose/shaders/core/**", "assets/polycompose/shaders/post/**")
    }
}

tasks.matching { it.name == "createMinecraftArtifacts" }.configureEach {
    dependsOn("stonecutterGenerate")
}
