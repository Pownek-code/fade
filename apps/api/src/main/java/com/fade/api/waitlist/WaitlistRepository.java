package com.fade.api.waitlist;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Database access for waitlist entries.
 *
 * <p>There is no implementation class: at startup, Spring Data generates one (a proxy) for this
 * interface. {@code JpaRepository} brings save, findById, count… and the methods below are
 * turned into SQL from their names:
 *
 * <pre>
 * findByEmail(email)              → SELECT … FROM waitlist_entry WHERE email = ?
 * countByIdLessThanEqual(id)      → SELECT count(*) FROM waitlist_entry WHERE id <= ?
 * </pre>
 *
 * Every method runs in its own transaction unless the caller already started one.
 */
interface WaitlistRepository extends JpaRepository<WaitlistEntry, Long> {

    Optional<WaitlistEntry> findByEmail(String email);

    long countByIdLessThanEqual(Long id);
}
