plugins {
    java
    id("org.springframework.boot") version "4.1.1"
    id("io.spring.dependency-management") version "1.1.7"
}

group = "com.fade"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        // Gradle compiles and runs with Java 21 no matter which Java launched it.
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    // Bean Validation (Hibernate Validator): @NotBlank, @Email… checked by @Valid.
    implementation("org.springframework.boot:spring-boot-starter-validation")

    // Database: JPA/Hibernate (ORM) + HikariCP (connection pool) + JDBC.
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    // Flyway runs the SQL migrations in src/main/resources/db/migration at startup.
    implementation("org.springframework.boot:spring-boot-starter-flyway")
    implementation("org.flywaydb:flyway-database-postgresql")
    // The JDBC driver: only needed at runtime, our code never imports it.
    runtimeOnly("org.postgresql:postgresql")

    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testImplementation("org.springframework.boot:spring-boot-starter-actuator-test")
    // Testcontainers: start a real PostgreSQL in Docker for the tests.
    testImplementation("org.springframework.boot:spring-boot-testcontainers")
    testImplementation("org.testcontainers:testcontainers-junit-jupiter")
    testImplementation("org.testcontainers:testcontainers-postgresql")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}

// A fixed jar name, so the Dockerfile doesn't depend on the version number.
tasks.bootJar {
    archiveFileName = "app.jar"
}
