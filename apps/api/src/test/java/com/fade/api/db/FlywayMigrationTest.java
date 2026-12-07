package com.fade.api.db;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

import com.fade.api.TestcontainersConfiguration;

/**
 * Starts the whole application against a real PostgreSQL (Testcontainers). Flyway runs the
 * migrations during startup, so by the time a test runs, the schema must exist.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class FlywayMigrationTest {

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void v1CreatesTheWaitlistTable() {
        List<String> columns = jdbc.queryForList(
                """
                SELECT column_name FROM information_schema.columns
                WHERE table_name = 'waitlist_entry'
                ORDER BY ordinal_position
                """,
                String.class);

        assertThat(columns).containsExactly("id", "email", "created_at");
    }

    @Test
    void flywayRecordsTheMigration() {
        List<String> applied = jdbc.queryForList(
                "SELECT version FROM flyway_schema_history WHERE success ORDER BY installed_rank",
                String.class);

        assertThat(applied).containsExactly("1");
    }

    @Test
    void emailIsUnique() {
        jdbc.update("INSERT INTO waitlist_entry (email) VALUES ('dup@fade.test')");

        // The database itself refuses the second row: this is the guarantee #19 relies on.
        assertThatThrownBy(
                        () -> jdbc.update("INSERT INTO waitlist_entry (email) VALUES ('dup@fade.test')"))
                .hasMessageContaining("duplicate key");

        jdbc.update("DELETE FROM waitlist_entry WHERE email = 'dup@fade.test'");
    }
}
