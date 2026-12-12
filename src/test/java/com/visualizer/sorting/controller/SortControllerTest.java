package com.visualizer.sorting.controller;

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
class SortControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void servesIndexHtmlAtRoot() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk());
    }

    @Test
    void sortEndpointReturnsValidSortResponseForCaseInsensitiveAlgorithm() throws Exception {
        mockMvc.perform(post("/api/sort/Bubble")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"array\": [40, 10, 75, 20, 5]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.algorithm").value("bubble"))
                .andExpect(jsonPath("$.timeComplexity").value("O(n²)"))
                .andExpect(jsonPath("$.spaceComplexity").value("O(1)"))
                .andExpect(jsonPath("$.steps").isArray())
                .andExpect(jsonPath("$.steps[?(@.action == 'sorted')]").exists());
    }

    @Test
    void sortEndpointRejectsInvalidAlgorithmAndInvalidArray() throws Exception {
        mockMvc.perform(post("/api/sort/bogosort")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"array\": [10, 20, 30, 40, 50]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());

        mockMvc.perform(post("/api/sort/quick")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"array\": [10, 20, 30]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());

        mockMvc.perform(post("/api/sort/merge")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }
}
