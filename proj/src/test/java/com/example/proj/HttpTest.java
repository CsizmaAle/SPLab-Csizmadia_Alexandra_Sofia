package com.example.proj;

import com.example.proj.model.Node;
import com.example.proj.news.Article;
import com.example.proj.news.NewsPipeline;
import com.example.proj.persistence.NodeContentRepository;
import com.example.proj.persistence.NodeRepository;
import com.example.proj.persistence.RelationRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.client.RestTestClient;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

// HTTP real, fara tranzactie in test: datele se salveaza definitiv, deci au schema lor si se sterg dupa fiecare test
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
    "mitre.url=classpath:stix-mini.json",
    "spring.jpa.properties.hibernate.default_schema=http",
    "spring.jpa.properties.hibernate.hbm2ddl.create_namespaces=true"})
public abstract class HttpTest {
    @Value("${local.server.port}") protected int port;
    @Autowired protected NodeRepository nodes;
    @Autowired protected RelationRepository relations;
    @Autowired protected NodeContentRepository contents;
    @Autowired protected NewsPipeline pipeline;
    protected RestTestClient http;

    @BeforeEach void importMitre() {
        http = RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build();
        run("/import/mitre");
    }

    @AfterEach void clean() {
        relations.deleteAllInBatch();
        contents.deleteAllInBatch();
        nodes.deleteAllInBatch();
    }

    protected String get(String url) { return body(http.get().uri(url).exchange().expectStatus().isOk()); }

    protected <T> T json(String path, String url) { return JsonPath.read(get(url), path); }

    // porneste o comanda async si asteapta sa se termine cu bine
    protected void run(String url) {
        String id = JsonPath.read(body(http.post().uri(url).exchange().expectStatus().isAccepted()), "$.requestId");
        await().atMost(Duration.ofSeconds(60))
            .untilAsserted(() -> assertThat(this.<String>json("$.status", "/requests/" + id)).isEqualTo("DONE"));
    }

    // creeaza un nod si intoarce id-ul lui
    protected long add(String url, Map<String, ?> node) {
        return JsonPath.<Number>read(body(http.post().uri(url).body(node).exchange().expectStatus().isCreated()), "$.id").longValue();
    }

    protected Node news(String title, String url, String body) {
        return pipeline.process(new Article(title, "", url, Instant.now(), body)).orElseThrow();
    }

    protected long id(String externalId) { return nodes.findByExternalId(externalId).orElseThrow().getId(); }

    private static String body(RestTestClient.ResponseSpec r) { return r.expectBody(String.class).returnResult().getResponseBody(); }
}
