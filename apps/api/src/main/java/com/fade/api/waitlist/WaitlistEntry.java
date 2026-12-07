package com.fade.api.waitlist;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * One row of {@code waitlist_entry} (created by Flyway V1).
 *
 * <p>{@code @Entity} tells Hibernate to map this class to a table: each field is a column, each
 * object is a row. With {@code ddl-auto: validate}, Hibernate checks at startup that the table
 * and columns really exist with compatible types.
 */
@Entity
@Table(name = "waitlist_entry")
class WaitlistEntry {

    // IDENTITY = the database generates the id (BIGSERIAL), Hibernate reads it back after INSERT.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    // created_at is filled by the database (DEFAULT now()), so Hibernate never writes it.
    // Not read by any code yet; it's kept here so the entity matches the whole table.
    @Column(name = "created_at", insertable = false, updatable = false)
    private Instant createdAt;

    // JPA needs a no-argument constructor to build objects from rows; protected so our own
    // code can't create an entry without an email.
    protected WaitlistEntry() {
    }

    WaitlistEntry(String email) {
        this.email = email;
    }

    Long getId() {
        return id;
    }

    String getEmail() {
        return email;
    }
}
