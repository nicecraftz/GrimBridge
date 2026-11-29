repositories {
    maven("https://hub.spigotmc.org/nexus/content/repositories/snapshots/")
    maven("https://repo.grim.ac/snapshots")
}

dependencies {
    implementation(project(":common"))
    compileOnly("ac.grim.grimac:GrimAPI:1.6.0.13")
    compileOnly("org.spigotmc:spigot-api:26.1-R0.1-SNAPSHOT")
}

tasks.processResources {
    val props = mapOf("version" to project.version.toString())
    inputs.properties(props)
    filesMatching("plugin.yml") {
        expand(props)
    }
}
