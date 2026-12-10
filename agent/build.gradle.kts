val serverApiVersion = extra.get("serverApiVersion") as String

dependencies {
    "provided"("org.jetbrains.teamcity:agent-api:$serverApiVersion")
    "provided"("org.jetbrains.teamcity:cloud-shared:$serverApiVersion")
}

tasks.named<Jar>("jar") {
    archiveBaseName.set("docker-cloud-agent")
}

tasks.register<Zip>("tcdist") {
    archiveBaseName.set("docker-cloud-agent")

    into("lib") {
        from(tasks.named("jar"))
        from(configurations.named("runtimeClasspath"))
    }
    from("teamcity-plugin.xml")
}
