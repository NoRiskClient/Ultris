plugins {
    alias(libs.plugins.shadow)
}

dependencies {
    api(project(":core"))
    compileOnly(libs.velocity)
    annotationProcessor(libs.velocity)
}

tasks.shadowJar {
    archiveClassifier = ""
    relocate("com.fasterxml.jackson", "gg.norisk.serverapi.libs.jackson")
    relocate("org.msgpack", "gg.norisk.serverapi.libs.msgpack")
}

tasks.jar { archiveClassifier = "thin" }

tasks.assemble { dependsOn(tasks.shadowJar) }
