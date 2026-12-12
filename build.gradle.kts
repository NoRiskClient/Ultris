plugins {
    `java-library`
    `maven-publish`
    alias(libs.plugins.shadow) apply false
    alias(libs.plugins.loom) apply false
    alias(libs.plugins.moddev) apply false
    alias(libs.plugins.legacyforge) apply false
    alias(libs.plugins.forgegradle) apply false
}

val java21Projects = setOf("fabric-1.20.5", "neoforge-1.21.1", "neoforge-1.21.11", "forge-1.21.10")
val lombok = libs.lombok
val ultrisVersion = libs.versions.ultris.get()

allprojects {
    group = "gg.norisk"
    version = ultrisVersion
}

tasks.jar { enabled = false }

subprojects {
    apply(plugin = "java-library")
    apply(plugin = "maven-publish")

    dependencies {
        compileOnly(lombok)
        annotationProcessor(lombok)
        testCompileOnly(lombok)
        testAnnotationProcessor(lombok)
    }

    repositories {
        mavenCentral {
            content {
                excludeGroupByRegex("net\\.fabricmc(\\..*)?")
                excludeGroupByRegex("net\\.neoforged(\\..*)?")
                excludeGroupByRegex("net\\.minecraftforge(\\..*)?")
                excludeGroupByRegex("com\\.mojang(\\..*)?")
                excludeGroupByRegex("io\\.papermc(\\..*)?")
                excludeGroup("com.velocitypowered")
                excludeGroup("net.md-5")
            }
        }
        maven("https://repo.papermc.io/repository/maven-public/")
        maven("https://central.sonatype.com/repository/maven-snapshots/") {
            mavenContent { snapshotsOnly() }
        }
        maven("https://maven.fabricmc.net/")
        maven("https://maven.neoforged.net/releases/")
        maven("https://maven.minecraftforge.net/")
    }

    java {
        toolchain.languageVersion = JavaLanguageVersion.of(21)
        withSourcesJar()
    }

    tasks.withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
        options.release = if (project.name in java21Projects) 21 else 17
    }

    base.archivesName = "${rootProject.name}-${project.name}"

    tasks.withType<ProcessResources>().configureEach {
        val props = mapOf("version" to project.version.toString())
        inputs.properties(props)
        filesMatching(listOf("*.yml", "*.json", "META-INF/*.toml")) { expand(props) }
    }

    publishing {
        publications.create<MavenPublication>("maven") {
            artifactId = "${rootProject.name}-${project.name}"
            if (project.name == "core") {
                from(components["java"])
            } else {
                artifact(layout.buildDirectory.file("libs/${rootProject.name}-${project.name}-${project.version}.jar")) {
                    builtBy(tasks.named("assemble"))
                }
            }
            pom {
                name = "${rootProject.name}-${project.name}"
                description = "Loader- and version-independent server API for the NoRisk Client"
                url = "https://github.com/NoRiskClient/Ultris"
                developers {
                    listOf("S42yt", "MrKavatch", "NoRiskClient").forEach { dev -> developer { id = dev; name = dev } }
                }
            }
        }
        repositories {
            maven {
                name = "norisk"
                url = uri("https://maven.norisk.gg/repository/maven-releases/")
                credentials {
                    username = System.getenv("NORISK_NEXUS_USERNAME") ?: project.findProperty("noriskMavenUsername")?.toString()
                    password = System.getenv("NORISK_NEXUS_PASSWORD") ?: project.findProperty("noriskMavenPassword")?.toString()
                }
            }
        }
    }

    tasks.withType<AbstractPublishToMaven>().configureEach {
        enabled = project.name != "example"
    }
}
