plugins {
    java
    id("com.gradleup.shadow") version "9.6.1"
}

allprojects {
    apply(plugin = "java")

    repositories {
        mavenCentral()
    }

    extensions.configure<JavaPluginExtension> {
        toolchain.languageVersion = JavaLanguageVersion.of(25)
    }

    tasks.withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
        options.release = 25
    }
}

// The root project only bundles the platform modules into one jar that runs on Spigot, BungeeCord and Velocity.
dependencies {
    implementation(project(":common"))
    implementation(project(":spigot"))
    implementation(project(":bungee"))
    implementation(project(":velocity"))
}

tasks.jar {
    enabled = false
}

tasks.shadowJar {
    archiveBaseName = "GrimBridge"
    archiveClassifier = ""
}

tasks.assemble {
    dependsOn(tasks.shadowJar)
}
