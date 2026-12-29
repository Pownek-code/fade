plugins {
    // Adds the task `run` and a start script. No Spring, no framework (ADR 0006).
    application
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    // Where Gradle downloads JUnit. The program itself has no dependencies.
    mavenCentral()
}

dependencies {
    // Tests only: JUnit never goes into the program.
    testImplementation(platform("org.junit:junit-bom:5.14.5"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

application {
    // The class that `./gradlew run` starts.
    mainClass = "com.fade.plain.Main"
}

tasks.test {
    useJUnitPlatform()
}
