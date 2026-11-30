plugins {
    kotlin("jvm") version "1.9.20"
    application
}

group = "me.guillaumeginer"
version = "1.0"

repositories {
    mavenCentral()
}

dependencies {
    implementation("me.guillaumeginer.aoc:common")
    testImplementation(kotlin("test"))
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.1")
}

tasks.test {
    useJUnitPlatform()
}

application {
    mainClass.set("MainKt")
}
