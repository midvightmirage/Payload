var composeVersion = "1.13.0-rc01"

plugins {
    id("net.fabricmc.fabric-loom") version "1.17-SNAPSHOT"
    kotlin("jvm") version "2.4.21"
    kotlin("plugin.compose") version "2.4.21"
    id("org.jetbrains.compose") version "1.13.0-rc01"
}

repositories {
    mavenCentral()
    google()
}

dependencies {
    implementation("org.jetbrains.compose.ui:ui:$composeVersion")
    implementation("org.jetbrains.compose.foundation:foundation:$composeVersion")
    implementation("org.jetbrains.compose.material:material:$composeVersion")
    implementation("org.jetbrains.compose.material3:material3:$composeVersion")
    implementation("org.jetbrains.compose.material:material-icons-extended:1.7.3")
    implementation("dev.vicart:compose-material-symbols:1.1.6")

    implementation(project(":payload_common"))
    include(project(":payload_common"))
}