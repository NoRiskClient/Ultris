plugins {
    alias(libs.plugins.loom)
    alias(libs.plugins.shadow)
}

val shade = configurations.create("shade")

sourceSets.main { java.srcDir("../common/src/main/java") }

dependencies {
    minecraft(libs.minecraft.mc1201)
    mappings(loom.officialMojangMappings())
    modImplementation(libs.fabric.loader)
    modImplementation(libs.fabric.api.mc1201)
    api(project(":core"))
    shade(project(":core"))
}

tasks.shadowJar {
    archiveClassifier = "dev-all"
    configurations = listOf(shade)
    relocate("com.fasterxml.jackson", "gg.norisk.ultris.libs.jackson")
    relocate("org.msgpack", "gg.norisk.ultris.libs.msgpack")
}

tasks.remapJar {
    dependsOn(tasks.shadowJar)
    inputFile = tasks.shadowJar.flatMap { it.archiveFile }
}
