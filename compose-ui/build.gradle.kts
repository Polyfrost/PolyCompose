plugins {
    `java-library`
    `maven-publish`
    id("org.polyfrost.quality")
}

apply(from = rootProject.file("gradle/skiko-remap.gradle.kts"))

// read from the file rather than the root project, which keeps this project isolated
val modProperties = rootProject.file("stonecutter.properties.toml").readLines().takeWhile { !it.startsWith("[") }
    .mapNotNull { Regex("""^([\w.]+)\s*=\s*"(.*)"$""").find(it)?.destructured?.let { (key, value) -> key to value } }.toMap()

fun dep(name: String): String = modProperties.getValue("deps.$name")

group = modProperties.getValue("mod.group")
version = modProperties.getValue("mod.version")
base.archivesName = "polycompose-compose-ui"

val stockUi = "org.jetbrains.compose.ui:ui-desktop:${dep("compose")}"
val stockOnly = setOf("stockUiJar")

configurations.configureEach {
    exclude(group = "org.jetbrains.skiko")
    exclude(group = "org.jetbrains.compose.ui", module = "ui-skiko")
    exclude(group = "org.jetbrains.compose.ui", module = "ui-skiko-desktop")
    if (name !in stockOnly) {
        exclude(group = "org.jetbrains.compose.ui", module = "ui")
        exclude(group = "org.jetbrains.compose.ui", module = "ui-desktop")
    }
}

val stockUiJar: Configuration = configurations.create("stockUiJar") {
    isCanBeConsumed = false
    isTransitive = false
    // gradle/skiko-remap.gradle.kts registers the transform that produces this attribute
    attributes.attribute(Attribute.of("org.polyfrost.compose.skiko-remapped", Boolean::class.javaObjectType), true)
}

dependencies {
    stockUiJar(stockUi)
}

val stockPom = configurations.detachedConfiguration(dependencies.create("$stockUi@pom")).singleFile.readText()
    .replace(Regex("<dependencyManagement>.*?</dependencyManagement>", RegexOption.DOT_MATCHES_ALL), "")

fun pomTag(block: String, tag: String): String? = Regex("<$tag>(.*?)</$tag>").find(block)?.groupValues?.get(1)?.trim()

for (block in Regex("<dependency>(.*?)</dependency>", RegexOption.DOT_MATCHES_ALL).findAll(stockPom).map { it.groupValues[1] }) {
    val group = pomTag(block, "groupId") ?: continue
    val artifact = pomTag(block, "artifactId") ?: continue
    val version = pomTag(block, "version") ?: continue
    if (group == "org.jetbrains.skiko" || artifact.startsWith("ui-skiko")) continue
    val configuration = if (pomTag(block, "scope") == "runtime") "runtimeOnly" else "api"
    dependencies.add(configuration, "$group:$artifact:$version")
}

interface Injected {
    @get:Inject val archives: ArchiveOperations
}

tasks.jar {
    val archives = objects.newInstance<Injected>().archives
    dependsOn(stockUiJar)
    from(stockUiJar.elements.map { jars -> jars.map { archives.zipTree(it) } }) {
        exclude("META-INF/*.SF", "META-INF/*.RSA", "META-INF/*.DSA", "META-INF/MANIFEST.MF")
    }
    manifest {
        attributes("Fabric-Loom-Remap" to false)
    }
}

configurations.matching { it.name == "apiElements" || it.name == "runtimeElements" }.configureEach {
    outgoing.variants.removeAll { true }
}

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

polyfrost {
    publishing { mavenRepositories("releases", "snapshots") }
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            from(components["java"])
            artifactId = "polycompose-compose-ui"
            suppressAllPomMetadataWarnings()
        }
    }
}
