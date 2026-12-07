package com.fade.api.waitlist;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * Unit tests: no Spring, no database. The repository is a Mockito fake, so these test only the
 * service's rules, and run in milliseconds.
 */
class WaitlistServiceTest {

    private final WaitlistRepository repository = mock(WaitlistRepository.class);
    private final WaitlistService service = new WaitlistService(repository);

    @Test
    void normalizeTrimsAndLowerCases() {
        assertThat(WaitlistService.normalize("  A@B.Com ")).isEqualTo("a@b.com");
        assertThat(WaitlistService.normalize(null)).isNull();
    }

    @Test
    void newEmailIsSavedNormalizedAndCreated() {
        when(repository.findByEmail("a@b.com")).thenReturn(Optional.empty());
        when(repository.saveAndFlush(any())).thenReturn(entry(7L, "a@b.com"));
        when(repository.countByIdLessThanEqual(7L)).thenReturn(3L);

        var result = service.join(" A@B.com ");

        assertThat(result).isEqualTo(new WaitlistService.JoinResult(3, true));
        verify(repository).saveAndFlush(any());
    }

    @Test
    void existingEmailIsNotSavedAgain() {
        when(repository.findByEmail("a@b.com")).thenReturn(Optional.of(entry(2L, "a@b.com")));
        when(repository.countByIdLessThanEqual(2L)).thenReturn(2L);

        var result = service.join("a@b.com");

        assertThat(result).isEqualTo(new WaitlistService.JoinResult(2, false));
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void lostRaceReturnsTheWinnersPosition() {
        // First lookup: not there yet. INSERT: another request inserted it in between.
        // Second lookup: the winner's row.
        when(repository.findByEmail("a@b.com"))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(entry(5L, "a@b.com")));
        when(repository.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("duplicate key"));
        when(repository.countByIdLessThanEqual(5L)).thenReturn(5L);

        var result = service.join("a@b.com");

        assertThat(result).isEqualTo(new WaitlistService.JoinResult(5, false));
    }

    private static WaitlistEntry entry(long id, String email) {
        WaitlistEntry entry = new WaitlistEntry(email);
        // The id is normally set by Hibernate from the database; set it by hand for the test.
        ReflectionTestUtils.setField(entry, "id", id);
        return entry;
    }
}
