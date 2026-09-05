plugins {
    alias(libs.plugins.loom)
    alias(libs.plugins.shadow)
}

val shade: Configuration by configurations.creating

dependencies {
    minecraft(libs.minecraft)
    mappings(loom.officialMojangMappings())
    modImplementation(libs.fabric.loader)
    modImplementation(libs.fabric.api)
    api(project(":core"))
    shade(project(":core"))
}

tasks.shadowJar {
    archiveClassifier = "dev-all"
    configurations = listOf(shade)
    relocate("com.fasterxml.jackson", "gg.norisk.serverapi.libs.jackson")
    relocate("org.msgpack", "gg.norisk.serverapi.libs.msgpack")
}

tasks.remapJar {
    dependsOn(tasks.shadowJar)
    inputFile = tasks.shadowJar.flatMap { it.archiveFile }
}
