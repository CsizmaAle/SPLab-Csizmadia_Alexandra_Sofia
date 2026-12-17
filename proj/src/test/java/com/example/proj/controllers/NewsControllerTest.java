package com.example.proj.controllers;

import com.example.proj.ApiTest;
import com.example.proj.model.Node;
import com.example.proj.news.Article;
import com.example.proj.news.NewsPipeline;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import java.time.Instant;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class NewsControllerTest extends ApiTest {
    @Autowired NewsPipeline pipeline;

    @Test void fetchStartsAsyncRequest() throws Exception {
        mvc.perform(post("/news/fetch")).andExpect(status().isAccepted()).andExpect(jsonPath("$.requestId").exists());
    }

    @Test void listAndSave() throws Exception {
        Node n = pipeline.process(new Article("Lazarus Group news", "s", "https://x/1", Instant.now(), "full body")).orElseThrow();
        long lazarus = nodes.findByExternalId("G0032").orElseThrow().getId();
        mvc.perform(get("/news")).andExpect(jsonPath("$[0].news.name").value("Lazarus Group news"))
           .andExpect(jsonPath("$[0].suggestions[0].name").value("Lazarus Group"));
        mvc.perform(post("/news/" + n.getId() + "/save/" + lazarus)).andExpect(status().isNoContent());
        mvc.perform(post("/news/" + n.getId() + "/save/" + lazarus)).andExpect(status().isNoContent());
        mvc.perform(get("/tree/groups/" + lazarus + "/children")).andExpect(jsonPath("$[?(@.name == 'Lazarus Group news')]", hasSize(1)));
        mvc.perform(post("/news/999999/save/" + lazarus)).andExpect(status().isNotFound());
    }

    // fara un prim mesaj, browserul nu stie ca s-a conectat pana la prima stire
    @Test void streamAnswersImmediately() throws Exception {
        mvc.perform(get("/news/stream")).andExpect(status().isOk()).andExpect(content().string(":ok\n\n"));
    }

    @Test void contentEndpoint() throws Exception {
        Node n = pipeline.process(new Article("Some news", "s", "https://x/2", Instant.now(), "full body")).orElseThrow();
        mvc.perform(get("/nodes/" + n.getId() + "/content")).andExpect(status().isOk()).andExpect(content().string("full body"));
        mvc.perform(get("/nodes/" + nodes.findByExternalId("G0032").orElseThrow().getId() + "/content")).andExpect(status().isNotFound());
    }
}
