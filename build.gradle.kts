plugins {
    kotlin("jvm") version "+"
    kotlin("plugin.serialization") version "+"
    application
}

group = "br.com.dhionata"
version = "1.0.2"

dependencies {
    implementation("io.ktor:ktor-client-core:+")
    implementation("io.ktor:ktor-client-json:+")
    implementation("io.ktor:ktor-client-serialization:+")
    implementation("io.ktor:ktor-client-apache:+")
    implementation("io.ktor:ktor-serialization-kotlinx-json:+")
    implementation("io.ktor:ktor-client-content-negotiation:+")
    implementation("io.ktor:ktor-client-cio:+")

    // Ktor Server dependencies
    implementation("io.ktor:ktor-server-core:+")
    implementation("io.ktor:ktor-server-netty:+")
    implementation("io.ktor:ktor-server-content-negotiation:+")
    implementation("io.ktor:ktor-server-websockets:+") // Adicionado WebSockets
    implementation("io.ktor:ktor-server-cors:+")

    implementation("org.slf4j:slf4j-simple:+")
    implementation("commons-codec:commons-codec:+")
    implementation("org.apache.commons:commons-math3:+")
    implementation("org.apache.commons:commons-text:+")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:+")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:+")
    implementation("net.jthink:jaudiotagger:+")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5:+")
}

tasks.test {
    useJUnitPlatform()
}

tasks.jar {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    manifest {
        attributes["Main-Class"] = "MainKt"
    }

    configurations["runtimeClasspath"].forEach { file: File ->
        from(zipTree(file.absoluteFile))
    }
}

kotlin {
    jvmToolchain(21)
}

application {
    mainClass.set("MainKt")
}
