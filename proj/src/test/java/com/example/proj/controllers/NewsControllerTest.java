package com.example.proj.controllers;

import com.example.proj.ApiTest;
import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class NewsControllerTest extends ApiTest {
    @Test void fetchStartsAsyncRequest() throws Exception {
        mvc.perform(post("/news/fetch")).andExpect(status().isAccepted()).andExpect(jsonPath("$.requestId").exists());
    }
}
