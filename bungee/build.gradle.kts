repositories {
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    implementation(project(":common"))
    compileOnly("net.md-5:bungeecord-api:26.1-R0.1-SNAPSHOT")
}

