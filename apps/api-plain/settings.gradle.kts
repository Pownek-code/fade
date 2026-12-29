plugins {
    // Lets Gradle download a JDK 21 when the computer has none (for example, the school PC).
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "fade-api-plain"
