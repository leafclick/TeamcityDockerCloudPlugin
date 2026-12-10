import com.spotify.docker.client.DefaultDockerClient
import com.spotify.docker.client.DockerCertificates
import com.spotify.docker.client.DockerClient
import com.spotify.docker.client.messages.RegistryAuth
import java.nio.file.Paths

buildscript {
    repositories {
        mavenCentral()
    }

    dependencies {
        classpath("com.spotify:docker-client:8.16.0")
    }
}

val testImage = "tc_dk_cld_plugin_test_img:1.0"
val dockerHubTestRepo = "docker.test.hub.repo"
val dockerHubTestUser = "docker.test.hub.user"
val dockerHubTestPwd = "docker.test.hub.pwd"
val unixSocketInstanceProp = "docker.test.unix.socket"
val tcpInstance_1_12Prop = "docker_1_12.test.tcp.address"
val tcpInstanceLatestProp = "docker.test.tcp.address"
val tcpTlsInstanceProp = "docker.test.tcp.ssl.address"
val npipeInstanceProp = "docker.test.npipe.address"
val registryInstanceProp = "docker.test.registry.address"
val dockerCertPath = "docker.test.tcp.ssl.certpath"
val yarnExecPathProp = "yarn.exec.path"

val dockerTestInstancesProps = mutableMapOf<String, String>()
listOf(dockerHubTestRepo, dockerHubTestUser, dockerHubTestPwd, unixSocketInstanceProp, tcpInstance_1_12Prop,
        tcpInstanceLatestProp, tcpTlsInstanceProp, npipeInstanceProp, registryInstanceProp, dockerCertPath)
        .filter { project.hasProperty(it) }
        .forEach { dockerTestInstancesProps[it] = project.properties[it] as String }

val serverApiVersion = extra.get("serverApiVersion") as String

dependencies {
    "implementation"("com.kohlschutter.junixsocket:junixsocket-common:2.11.1")
    "implementation"("com.kohlschutter.junixsocket:junixsocket-native-common:2.11.1")
    "implementation"("org.apache.httpcomponents:httpclient:4.5.14")
    // Jersey 2.x is the last line using the javax.ws.rs namespace.
    "implementation"("org.glassfish.jersey.core:jersey-client:2.48")
    "implementation"("org.glassfish.jersey.inject:jersey-hk2:2.48")
    "implementation"("org.glassfish.jersey.media:jersey-media-json-jackson:2.48")
    "implementation"("org.glassfish.jersey.connectors:jersey-apache-connector:2.48")
    // Standalone JavaScript engine, used to run the image settings migration scripts (Nashorn was removed from the
    // JDK in Java 15).
    "implementation"("org.openjdk.nashorn:nashorn-core:15.7")
    "provided"("org.jetbrains.teamcity:cloud-interface:$serverApiVersion")
    "provided"("org.jetbrains.teamcity:server-api:$serverApiVersion")
    "provided"("org.jetbrains.teamcity:server-web-api:$serverApiVersion")
    "provided"("org.jetbrains.teamcity.internal:server:$serverApiVersion")
    "provided"("javax.websocket:javax.websocket-api:1.1")
    // Required for tests using the cloud API to process JSON structures.
    "testImplementation"("com.google.code.gson:gson:2.8.0")
}

val jsSrcDir: File = project.file("src/main/js")

tasks.named<ProcessResources>("processResources") {
    into("run/var/teamcity/cloud/docker") {
        from(jsSrcDir.resolve("lib_shared")) {
            include("*.js")
        }
    }
}

tasks.named<Jar>("jar") {
    archiveBaseName.set("docker-cloud-server")
    dependsOn("buildDockerCloudJS")
    into("buildServerResources") {
        from(jsSrcDir.resolve("dist"))
        from(jsSrcDir.resolve("static"))
        into("img") {
            from(jsSrcDir.resolve("img"))
        }
    }
}

tasks.register<Delete>("cleanDockerCloudJS") {
    delete(jsSrcDir.resolve("dist"))
    delete(jsSrcDir.resolve("node_modules"))
    delete(jsSrcDir.resolve("test-results"))
}

tasks.named("clean") {
    dependsOn("cleanDockerCloudJS")
}

val cpuCountForTest = Math.max(1, Runtime.getRuntime().availableProcessors() / 2)

tasks.named<Test>("test") {
    group = "Verification"
    description = "Standard test suite."

    useJUnit()

    maxParallelForks = cpuCountForTest

    include("run/var/teamcity/cloud/docker/test/StandardTestSuite.class")
}

val testSourceSet = the<SourceSetContainer>()["test"]

fun Test.useTestSourceSet() {
    testClassesDirs = testSourceSet.output.classesDirs
    classpath = testSourceSet.runtimeClasspath
}

tasks.register<Test>("quickTest") {
    group = "Verification"
    description = "Standard test suite, excluding long running tests."

    useTestSourceSet()
    useJUnit()

    maxParallelForks = cpuCountForTest

    include("run/var/teamcity/cloud/docker/test/QuickTestSuite.class")
}

tasks.register<Test>("dockerIT") {
    group = "Verification"
    description = "Docker integration tests."

    useTestSourceSet()
    useJUnit()
    mustRunAfter(":server:setupTestImages")

    maxParallelForks = cpuCountForTest

    dockerTestInstancesProps.forEach { (k, v) -> systemProperty(k, v) }

    val certPath = dockerTestInstancesProps[dockerCertPath]
    if (certPath != null) {
        systemProperty("javax.net.ssl.keyStore", Paths.get(certPath, "client.jks").toString())
        systemProperty("javax.net.ssl.trustStore", Paths.get(certPath, "trustStore.jks").toString())
        systemProperty("javax.net.ssl.keyStorePassword", "fortestonly")
        systemProperty("javax.net.ssl.trustStorePassword", "fortestonly")
    }

    include("run/var/teamcity/cloud/docker/test/DockerTestSuite.class")
}

tasks.register<Test>("windowsDaemonTest") {
    group = "Verification"
    description = "Docker integration tests for the Windows daemon."

    useTestSourceSet()
    useJUnit()
    mustRunAfter(":server:setupTestImages")

    maxParallelForks = cpuCountForTest

    dockerTestInstancesProps.forEach { (k, v) -> systemProperty(k, v) }

    include("run/var/teamcity/cloud/docker/test/WindowsDaemonTestSuite.class")
}

val yarnExecPath: String = if (project.hasProperty(yarnExecPathProp)) project.properties[yarnExecPathProp]
        .toString() else "yarn"

val snapshotVersion = extra.get("snapshotVersion") as Boolean

tasks.register("installDockerCloudJS") {
    doFirst {
        run(jsSrcDir, yarnExecPath, "install", "--frozen-lockfile")
    }
}

tasks.register("testDockerCloudJS") {
    dependsOn("installDockerCloudJS")
    doFirst {
        run(jsSrcDir, yarnExecPath, "test")
    }
}

tasks.register("buildDockerCloudJS") {
    dependsOn("installDockerCloudJS")
    doFirst {
        val cmd = mutableListOf(yarnExecPath, "build")
        if (!snapshotVersion) {
            cmd.add("-p")
        }
        run(jsSrcDir, *cmd.toTypedArray())
    }
}

tasks.register("setupTestImages") {

    description = "Setup the Docker-In-Docker testbed."

    doLast {
        val unixInstance = dockerTestInstancesProps[unixSocketInstanceProp]
        if (unixInstance != null) {
            buildTestImage("unix://$unixInstance")
        }

        val tcpInstance1_12 = dockerTestInstancesProps[tcpInstance_1_12Prop]
        if (tcpInstance1_12 != null) {
            buildTestImage("http://$tcpInstance1_12")
        }

        val tcpInstanceLatest = dockerTestInstancesProps[tcpInstanceLatestProp]
        if (tcpInstanceLatest != null) {
            val dockerURI = "http://$tcpInstanceLatest"
            buildTestImage(dockerURI)

            val registry = dockerTestInstancesProps[registryInstanceProp]
            if (registry != null) {
                pushTestImageToRegistry(dockerURI, registry)
            }
        }

        val tcpTlsInstance = dockerTestInstancesProps[tcpTlsInstanceProp]
        if (tcpTlsInstance != null) {
            buildTestImage("https://$tcpTlsInstance", true)
        }
    }
}

fun run(wd: File = projectDir, vararg cmd: String) {
    val proc = ProcessBuilder(cmd.asList()).redirectErrorStream(true).directory(wd).start()
    proc.inputStream.reader().readLines().forEach { println(it) }
    val exitCode: Int = proc.waitFor()
    if (exitCode != 0) {
        throw RuntimeException("Command \"${cmd.joinToString(" ")}\" returned with non-zero exit code: $exitCode")
    }
}

fun buildTestImage(dockerURI: String, tls: Boolean = false) {
    val clientBuilder = DefaultDockerClient.builder().uri(dockerURI)

    if (tls) {
        clientBuilder.dockerCertificates(DockerCertificates(Paths.get(dockerTestInstancesProps[dockerCertPath]!!)))
    }

    val client = clientBuilder.build()

    client.use {
        it.build(project.file("client_test_image").toPath(), DockerClient.BuildParam.name(testImage))
    }
}

fun pushTestImageToRegistry(dockerURI: String, registry: String) {
    val client = DefaultDockerClient.builder().uri(dockerURI).build()

    val auth = RegistryAuth.builder().username("gradle").password("123").build()
    val target = "$registry/$testImage"
    client.use {
        it.tag(testImage, target)
        it.push(target, auth)
    }
}
