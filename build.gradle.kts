plugins {
    java
    application
    id("org.javamodularity.moduleplugin") version "1.8.15"
    id("org.openjfx.javafxplugin") version "0.0.13"
    id("org.beryx.jlink") version "2.25.0"
}

group = "org.example"
version = "1.0.0"

repositories {
    mavenCentral()
}

val junitVersion = "5.12.1"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

application {
    mainModule.set("org.example.doggofetch")
    mainClass.set("org.example.doggofetch.HelloApplication")
}

javafx {
    version = "21.0.6"
    modules = listOf("javafx.controls")
}

dependencies {
    implementation("com.mysql:mysql-connector-j:9.4.0") // database connection point
    testImplementation("org.junit.jupiter:junit-jupiter-api:${junitVersion}")
    testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine:${junitVersion}")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.12.1")
    testImplementation("com.h2database:h2:2.3.232") // in-memory database for the DAO tests
}

tasks.withType<Test> {
    useJUnitPlatform()
    // tests only touch the data layer, so run them on the plain classpath (no JavaFX module setup needed)
    extensions.configure<org.javamodularity.moduleplugin.extensions.TestModuleOptions> {
        runOnClasspath = true
    }
    testLogging {
        events("passed", "skipped", "failed")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    }
}

jlink {
    imageZip.set(layout.buildDirectory.file("distributions/DogGoFetch-${javafx.platform.classifier}.zip"))
    options.set(listOf("--strip-debug", "--compress", "2", "--no-header-files", "--no-man-pages"))
    launcher {
        name = "DogGoFetch"
        noConsole = true // no black console window behind the app on Windows
    }
}
