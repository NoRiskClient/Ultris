plugins {
    alias(libs.plugins.moddev)
    alias(libs.plugins.shadow)
}

val shade = configurations.create("shade")

sourceSets.main { java.srcDir("../common/src/main/java") }

neoForge {
    version = libs.versions.neoforge.mc12111.get()
}

dependencies {
    api(project(":core"))
    shade(project(":core"))
}

tasks.shadowJar {
    archiveClassifier = ""
    configurations = listOf(shade)
    relocate("com.fasterxml.jackson", "gg.norisk.ultris.libs.jackson")
    relocate("org.msgpack", "gg.norisk.ultris.libs.msgpack")
}

tasks.jar { archiveClassifier = "thin" }

tasks.assemble { dependsOn(tasks.shadowJar) }
