package com.fade.api.waitlist;

import java.util.Locale;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

/**
 * The waitlist rules: normalize emails, never store a duplicate, compute positions.
 *
 * <p>No HTTP here (that's the controller's job) and no SQL (that's the repository's job).
 */
@Service
public class WaitlistService {

    private final WaitlistRepository repository;

    // Constructor injection: Spring sees the only constructor needs a WaitlistRepository, finds
    // that bean and passes it in. No @Autowired needed, the field can be final, and a unit test
    // can simply call `new WaitlistService(fakeRepository)`.
    WaitlistService(WaitlistRepository repository) {
        this.repository = repository;
    }

    /** {@code " A@B.com "} → {@code "a@b.com"}. Applied before validation and before storage. */
    public static String normalize(String email) {
        return email == null ? null : email.strip().toLowerCase(Locale.ROOT);
    }

    /**
     * Adds the email to the waitlist, or finds it if it's already there.
     *
     * <p>Deliberately NOT {@code @Transactional}: each repository call runs in its own short
     * transaction. If the INSERT fails on the UNIQUE constraint, PostgreSQL aborts that
     * transaction, and we need a fresh one to look up the existing row.
     */
    public JoinResult join(String rawEmail) {
        String email = normalize(rawEmail);

        // Fast path: already on the list.
        var existing = repository.findByEmail(email);
        if (existing.isPresent()) {
            return new JoinResult(positionOf(existing.get()), false);
        }

        try {
            // saveAndFlush sends the INSERT now (not at the end of a transaction), so a
            // constraint violation is thrown here, where we can handle it.
            WaitlistEntry saved = repository.saveAndFlush(new WaitlistEntry(email));
            return new JoinResult(positionOf(saved), true);
        } catch (DataIntegrityViolationException e) {
            // Race: two identical requests both passed the check above at the same moment.
            // The UNIQUE constraint let only one INSERT win, so this one reads the winner's row.
            // "Check then insert" alone can't prevent duplicates; the constraint can.
            WaitlistEntry winner = repository.findByEmail(email).orElseThrow(() -> e);
            return new JoinResult(positionOf(winner), false);
        }
    }

    public long count() {
        return repository.count();
    }

    /** Position = how many entries were created up to and including this one (1 = first). */
    private long positionOf(WaitlistEntry entry) {
        return repository.countByIdLessThanEqual(entry.getId());
    }

    /** @param created true if this call added the email, false if it was already there. */
    public record JoinResult(long position, boolean created) {
    }
}
