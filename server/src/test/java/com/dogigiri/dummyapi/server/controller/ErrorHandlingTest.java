package com.dogigiri.dummyapi.server.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ErrorHandlingTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void notFoundIsMappedToApiError() throws Exception {
        mockMvc.perform(get("/api/errors/not-found/42"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.code").value("NOT_FOUND"))
                .andExpect(jsonPath("$.path").value("/api/errors/not-found/42"));
    }

    @Test
    void badRequestIsMappedToApiError() throws Exception {
        mockMvc.perform(get("/api/errors/bad-request"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("DEMO_BAD_REQUEST"));
    }

    @Test
    void conflictIsMappedToApiError() throws Exception {
        mockMvc.perform(get("/api/errors/conflict"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DEMO_CONFLICT"));
    }

    @Test
    void unexpectedExceptionBecomesInternalErrorWithoutLeakingDetails() throws Exception {
        mockMvc.perform(get("/api/errors/boom"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value("INTERNAL_ERROR"))
                .andExpect(jsonPath("$.message").value("Unexpected server error"));
    }

    @Test
    void missingQueryParameterIsMappedToBadRequest() throws Exception {
        mockMvc.perform(get("/api/errors/missing-param"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("MISSING_PARAMETER"));
    }

    @Test
    void malformedJsonIsMappedToBadRequest() throws Exception {
        mockMvc.perform(post("/api/errors/malformed-json")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{not-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("UNREADABLE_BODY"));
    }
}
