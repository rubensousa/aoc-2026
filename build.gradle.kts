plugins {
    kotlin("jvm") version "2.4.21"
}

group = "com.rubensousa"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(kotlin("test"))
    testImplementation("com.google.truth:truth:1.4.5")
    implementation("tools.aqua:z3-turnkey:4.14.1")
}

kotlin {
    jvmToolchain(21)
}

tasks.test {
    useJUnitPlatform()
}