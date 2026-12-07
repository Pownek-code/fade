package com.fade.api.waitlist;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Web-layer tests: only Spring MVC + this controller + the exception handler (no database, no
 * service logic). The service is replaced by a mock, so we test HTTP concerns: JSON in/out,
 * validation, status codes.
 */
@WebMvcTest(WaitlistController.class)
class WaitlistControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private WaitlistService service;

    @Test
    void newEmailAnswers201WithPosition() throws Exception {
        when(service.join("a@b.com")).thenReturn(new WaitlistService.JoinResult(42, true));

        mvc.perform(post("/api/waitlist").contentType(MediaType.APPLICATION_JSON).content("{\"email\":\" A@B.com \"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.position").value(42));
    }

    @Test
    void knownEmailAnswers200WithSamePosition() throws Exception {
        when(service.join("a@b.com")).thenReturn(new WaitlistService.JoinResult(17, false));

        mvc.perform(post("/api/waitlist").contentType(MediaType.APPLICATION_JSON).content("{\"email\":\"a@b.com\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.position").value(17));
    }

    @Test
    void invalidEmailAnswers400ProblemDetails() throws Exception {
        mvc.perform(post("/api/waitlist").contentType(MediaType.APPLICATION_JSON).content("{\"email\":\"not-an-email\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors[0].field").value("email"));

        verifyNoInteractions(service);
    }

    @Test
    void missingEmailAnswers400() throws Exception {
        mvc.perform(post("/api/waitlist").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void malformedJsonAnswers400ProblemDetails() throws Exception {
        mvc.perform(post("/api/waitlist").contentType(MediaType.APPLICATION_JSON).content("{oops"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void countAnswersTheTotal() throws Exception {
        when(service.count()).thenReturn(1204L);

        mvc.perform(get("/api/waitlist/count"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(1204));
    }
}
