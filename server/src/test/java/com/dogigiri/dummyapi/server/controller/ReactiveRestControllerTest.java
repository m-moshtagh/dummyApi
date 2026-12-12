package com.dogigiri.dummyapi.server.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ReactiveRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void monoResponseCompletesAsynchronously() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/reactive/ping"))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(result))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.service").value("reactive"))
                .andExpect(jsonPath("$.message").value("pong"));
    }

    @Test
    void monoItemCompletesAsynchronously() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/reactive/items/5").param("verbose", "true"))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(result))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.description").value("Verbose description for item 5"));
    }

    @Test
    void fluxItemsAreWrittenAsJsonArray() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/reactive/items")
                        .param("name", "flux")
                        .param("limit", "2"))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(result))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("flux-1"))
                .andExpect(jsonPath("$[1].name").value("flux-2"));
    }

    @Test
    void fluxStreamIsWrittenAsNewlineDelimitedJson() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/reactive/stream").param("count", "2"))
                .andExpect(request().asyncStarted())
                .andReturn();

        String body = mockMvc.perform(asyncDispatch(result))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/x-ndjson"))
                .andReturn().getResponse().getContentAsString();

        assertThat(body).contains("item-1").contains("item-2");
        assertThat(body.lines().filter(line -> !line.isBlank()).count()).isGreaterThanOrEqualTo(2);
    }

    @Test
    void reactiveErrorIsMappedToApiError() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/reactive/error"))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(result))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }
}
