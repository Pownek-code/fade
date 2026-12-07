package com.fade.api.openapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import com.fade.api.TestcontainersConfiguration;

/**
 * Keeps apps/api/openapi.json equal to what the code generates.
 *
 * <ul>
 *   <li>{@code ./gradlew exportOpenApi} (system property openapi.export=true): writes the file.
 *   <li>{@code ./gradlew test}: fails if the committed file is out of date, so an API change can't
 *       be merged without its contract change showing up in the PR diff.
 * </ul>
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class OpenApiContractTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void committedContractMatchesTheCode() throws Exception {
        String generated = mvc.perform(get("/v3/api-docs"))
                .andReturn()
                .getResponse()
                .getContentAsString()
                + "\n";
        Path file = Path.of(System.getProperty("openapi.file", "openapi.json"));

        if (Boolean.getBoolean("openapi.export")) {
            Files.writeString(file, generated);
            return;
        }

        assertThat(file)
                .as("openapi.json is missing or out of date: run ./gradlew exportOpenApi and commit it")
                .exists();
        assertThat(Files.readString(file))
                .as("openapi.json is out of date: run ./gradlew exportOpenApi and commit it")
                .isEqualTo(generated);
    }
}
