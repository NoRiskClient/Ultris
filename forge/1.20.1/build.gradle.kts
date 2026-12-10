plugins {
    alias(libs.plugins.legacyforge)
    alias(libs.plugins.shadow)
}

val shade = configurations.create("shade")

sourceSets.main { java.srcDir("../common/src/main/java") }

legacyForge {
    version = libs.versions.forge.mc1201.get()
}

dependencies {
    api(project(":core"))
    shade(project(":core"))
}

tasks.shadowJar {
    archiveClassifier = "dev-all"
    configurations = listOf(shade)
    relocate("com.fasterxml.jackson", "gg.norisk.ultris.libs.jackson")
    relocate("org.msgpack", "gg.norisk.ultris.libs.msgpack")
}

tasks.jar { archiveClassifier = "thin" }

val reobfShadowJar = obfuscation.reobfuscate(tasks.shadowJar, sourceSets.main.get()) {
    archiveClassifier = ""
}

tasks.assemble { dependsOn(reobfShadowJar) }
