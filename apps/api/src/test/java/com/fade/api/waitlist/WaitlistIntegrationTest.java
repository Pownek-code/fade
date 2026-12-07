package com.fade.api.waitlist;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.IntStream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.fade.api.TestcontainersConfiguration;

/**
 * The full path: HTTP → controller → service → repository → real PostgreSQL (Testcontainers).
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class WaitlistIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private WaitlistService service;

    @Autowired
    private WaitlistRepository repository;

    @BeforeEach
    void emptyTheList() {
        repository.deleteAll();
    }

    @Test
    void joiningTwiceKeepsOneRowAndTheSamePosition() throws Exception {
        join("first@fade.test").andExpect(status().isCreated()).andExpect(jsonPath("$.position").value(1));
        join("second@fade.test").andExpect(status().isCreated()).andExpect(jsonPath("$.position").value(2));
        // Same email, different spelling: normalized, so it's the same person.
        join("  FIRST@fade.test ").andExpect(status().isOk()).andExpect(jsonPath("$.position").value(1));

        mvc.perform(get("/api/waitlist/count")).andExpect(jsonPath("$.count").value(2));
        assertThat(repository.findByEmail("first@fade.test")).isPresent();
    }

    @Test
    void simultaneousIdenticalRequestsCreateOneRow() throws Exception {
        int threads = 8;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch start = new CountDownLatch(1);

        // All threads wait at the latch, then call join() at the same moment.
        List<Callable<WaitlistService.JoinResult>> calls = IntStream.range(0, threads)
                .<Callable<WaitlistService.JoinResult>>mapToObj(i -> () -> {
                    start.await();
                    return service.join("race@fade.test");
                })
                .toList();
        List<Future<WaitlistService.JoinResult>> futures = calls.stream().map(pool::submit).toList();
        start.countDown();

        long created = 0;
        for (Future<WaitlistService.JoinResult> future : futures) {
            WaitlistService.JoinResult result = future.get();
            assertThat(result.position()).isEqualTo(1);
            if (result.created()) {
                created++;
            }
        }
        pool.shutdown();

        assertThat(created).isEqualTo(1);
        assertThat(repository.count()).isEqualTo(1);
    }

    private org.springframework.test.web.servlet.ResultActions join(String email) throws Exception {
        return mvc.perform(post("/api/waitlist")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\"}"));
    }
}
