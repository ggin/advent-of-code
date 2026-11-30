plugins {
    kotlin("jvm") version "1.9.20"
    `java-library`
}

group = "me.guillaumeginer.aoc"
version = "1.0"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
}
