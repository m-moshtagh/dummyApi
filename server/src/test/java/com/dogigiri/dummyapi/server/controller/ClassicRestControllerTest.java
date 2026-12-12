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
class ClassicRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void pingReturnsMessage() throws Exception {
        mockMvc.perform(get("/api/classic/ping"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.service").value("classic-mvc"))
                .andExpect(jsonPath("$.message").value("pong"));
    }

    @Test
    void itemsUseQueryParametersWithDefaults() throws Exception {
        mockMvc.perform(get("/api/classic/items")
                        .param("name", "widget")
                        .param("limit", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("widget-1"))
                .andExpect(jsonPath("$[1].name").value("widget-2"));
    }

    @Test
    void tagsAreBoundAsMultiValueQueryParameter() throws Exception {
        mockMvc.perform(get("/api/classic/items/tags").param("tags", "red", "blue"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[1].name").value("blue"));
    }

    @Test
    void pathVariableAndQueryParameterAreBothBound() throws Exception {
        mockMvc.perform(get("/api/classic/items/7").param("verbose", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.description").value("Verbose description for item 7"));
    }

    @Test
    void formPostIsAccepted() throws Exception {
        mockMvc.perform(post("/api/classic/items/form")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("name", "form-item")
                        .param("quantity", "5")
                        .param("tags", "a", "b"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("form-item"))
                .andExpect(jsonPath("$.quantity").value(5))
                .andExpect(jsonPath("$.tags.length()").value(2));
    }

    @Test
    void jsonPostIsAccepted() throws Exception {
        mockMvc.perform(post("/api/classic/items/json")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"json-item","description":"from json","quantity":3,"tags":["x"]}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("json-item"))
                .andExpect(jsonPath("$.quantity").value(3))
                .andExpect(jsonPath("$.tags[0]").value("x"));
    }

    @Test
    void jsonListPostIsAccepted() throws Exception {
        mockMvc.perform(post("/api/classic/items/json-list")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                [{"name":"one"},{"name":"two","quantity":2}]
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("one"))
                .andExpect(jsonPath("$[1].quantity").value(2));
    }

    @Test
    void headersAreBound() throws Exception {
        mockMvc.perform(get("/api/classic/headers").header("X-Client-Name", "junit"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Hello junit, requestId=<none>"));
    }
}
