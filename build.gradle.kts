plugins {
    java
    id("com.gradleup.shadow") version "9.6.1"
}

group = "io.github.jackschultz"
version = "0.1.0" // Keep in sync with @Plugin in McDiscordLink.java

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    // Provided by the proxy at runtime
    compileOnly("com.velocitypowered:velocity-api:4.4.1")
    // Generates velocity-plugin.json from the @Plugin annotation
    annotationProcessor("com.velocitypowered:velocity-api:4.4.1")

    // Bundled into the plugin jar
    implementation("net.dv8tion:JDA:6.8.0") {
        exclude(module = "slf4j-api") // Velocity provides it
        // Only needed for voice
        exclude(module = "opus-java")
        exclude(module = "tink")
    }
}

tasks {
    withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
        options.release = 25 // Velocity 4 uses Java 25 and any newer JDK can build it
    }
    jar {
        enabled = false
    }
    shadowJar {
        archiveClassifier = ""
        duplicatesStrategy = DuplicatesStrategy.INCLUDE // Lets mergeServiceFiles see every copy
        mergeServiceFiles()
    }
    build {
        dependsOn(shadowJar)
    }
}
