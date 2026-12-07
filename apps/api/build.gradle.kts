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

    // OpenAPI: generates the API contract from the controllers (/v3/api-docs) + Swagger UI.
    // Not managed by Spring Boot's BOM, so the version is set here.
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:3.2.1")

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

// ./gradlew exportOpenApi — regenerate openapi.json from the code.
// It runs OpenApiContractTest in "write" mode; a normal `./gradlew test` runs the same test in
// "check" mode and fails if the committed file is out of date.
tasks.register<Test>("exportOpenApi") {
    description = "Writes the OpenAPI contract to openapi.json"
    group = "documentation"
    testClassesDirs = sourceSets.test.get().output.classesDirs
    classpath = sourceSets.test.get().runtimeClasspath
    useJUnitPlatform()
    filter { includeTestsMatching("com.fade.api.openapi.OpenApiContractTest") }
    systemProperty("openapi.export", "true")
    systemProperty("openapi.file", layout.projectDirectory.file("openapi.json").asFile.absolutePath)
    outputs.upToDateWhen { false } // always run when asked
}

tasks.test {
    systemProperty("openapi.file", layout.projectDirectory.file("openapi.json").asFile.absolutePath)
}

// A fixed jar name, so the Dockerfile doesn't depend on the version number.
tasks.bootJar {
    archiveFileName = "app.jar"
}
