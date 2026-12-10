import org.apache.tools.ant.filters.ReplaceTokens

version = "0.6.0-SNAPSHOT"
group = "var.run.docker.cloud"
val commitId = gitCommitId()

val parsedVersion = "((?:[0-9]\\.)*[0-9])(-SNAPSHOT)?".toRegex().matchEntire(project.version.toString())!!
val baseVersion = parsedVersion.groups[1]!!.value
val snapshotVersion = parsedVersion.groups[2] != null

allprojects {
    group = rootProject.group
    version = rootProject.version

    project.extra.set("snapshotVersion", snapshotVersion)
}

subprojects {

    // TeamCity Open API version to compile against. The API artifacts are built for Java 21, which is thus also the
    // minimal Java version for both the server and the agent part of the plugin.
    project.extra.set("serverApiVersion", "2026.3")

    apply(plugin = "java")

    repositories {
        maven {
            url = uri("https://download.jetbrains.com/teamcity-repository")
        }
        mavenCentral()
    }

    // Dependencies provided at runtime by TeamCity itself: available at compile time and for tests, but not bundled
    // in the plugin archive.
    val provided = configurations.create("provided")
    configurations.named("compileOnly") { extendsFrom(provided) }
    configurations.named("testImplementation") { extendsFrom(provided) }

    dependencies {
        // Provides null-check annotations in the javax.annotation namespace.
        "provided"("com.google.code.findbugs:jsr305:3.0.2")
        "testImplementation"("junit:junit:4.13.2")
        "testImplementation"("org.assertj:assertj-core:3.27.3")
        "testImplementation"("io.takari.junit:takari-cpsuite:1.2.7")
    }

    tasks.withType<JavaCompile>().configureEach {
        options.release.set(21)
        options.compilerArgs.add("-Xlint:unchecked")
        options.compilerArgs.add("-Xlint:deprecation")
        options.encoding = "UTF-8"
    }
}

tasks.register<Zip>("tcdist") {
    dependsOn(":agent:tcdist")
    dependsOn(":server:jar")
    into("agent") {
        from(project(":agent").tasks.named("tcdist"))
    }
    into("server") {
        from(project(":server").tasks.named("jar"))
        from(project(":server").configurations.named("runtimeClasspath"))
    }
    var versionSuffix = project.version as String
    if (snapshotVersion) {
        versionSuffix += "_${commitId.substring(0, 7)}"
    }

    archiveFileName.set("docker-cloud_$versionSuffix.zip")
    destinationDirectory.set(layout.buildDirectory)

    // Apply filtering on the plugin descriptor.
    // The version field is especially important since it will be evaluated by the server to detect outdated plugins.
    // The exact format of the version number is however unspecified, especially when it comes to non-digit characters.
    // To be safe, we stick to digits separated by dots, and we add a timestamp as the last version token to force
    // older build for the same plugin version to be considered outdated.
    from("teamcity-plugin.xml") {
        filter<ReplaceTokens>("tokens" to mapOf(
                "version" to "$baseVersion.${System.currentTimeMillis()}",
                "buildInfo" to "build: $commitId, ${if (snapshotVersion) "SNAPSHOT" else "RELEASE"}"))
    }
}

tasks.register<Delete>("clean") {
    delete(layout.buildDirectory)
}

fun gitCommitId(): String {
    val head = project.file(".git/HEAD").readText().trim()
    val ref = "ref: (.*)".toRegex().find(head)?.groups?.get(1)?.value ?: return head
    val refFile = project.file(".git/$ref")
    if (refFile.exists()) {
        return refFile.readText().trim()
    }
    return "(.*) $ref".toRegex().find(project.file(".git/packed-refs").readText())?.groups?.get(1)?.value!!
}
