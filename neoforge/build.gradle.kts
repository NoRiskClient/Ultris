plugins {
    alias(libs.plugins.moddev)
    alias(libs.plugins.shadow)
}

val shade: Configuration by configurations.creating

neoForge {
    version = libs.versions.neoforge.get()
}

dependencies {
    api(project(":core"))
    shade(project(":core"))
}

tasks.shadowJar {
    archiveClassifier = ""
    configurations = listOf(shade)
    relocate("com.fasterxml.jackson", "gg.norisk.serverapi.libs.jackson")
    relocate("org.msgpack", "gg.norisk.serverapi.libs.msgpack")
}

tasks.jar { archiveClassifier = "thin" }

tasks.assemble { dependsOn(tasks.shadowJar) }
