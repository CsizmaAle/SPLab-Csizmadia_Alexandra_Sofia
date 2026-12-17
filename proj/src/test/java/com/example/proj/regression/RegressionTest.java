package com.example.proj.regression;

import com.example.proj.HttpTest;
import com.example.proj.model.Node;
import com.example.proj.news.Article;
import com.example.proj.news.NewsPipeline;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

// raspunsurile API-ului, care trebuie sa ramana la fel dupa mutarea bazei de date
@Tag("regresie")
class RegressionTest extends HttpTest {
    @Autowired NewsPipeline pipeline;

    Node news(String title, String url, String body) {
        return pipeline.process(new Article(title, "", url, Instant.now(), body)).orElseThrow();
    }

    @Test void tree() {
        assertThat(this.<List<String>>json("$[*].name", "/tree/groups")).containsExactly("Lazarus Group");
        assertThat(this.<List<String>>json("$[*].name", "/tree/tactics")).containsExactly("Execution", "Impact");
        assertThat(this.<List<String>>json("$[*].name", "/tree/groups/" + id("G0032") + "/children")).containsExactly("WannaCry");
        assertThat(this.<String>json("$.externalId", "/nodes/" + id("G0032"))).isEqualTo("G0032");
    }

    @Test void summaryCounts() {
        assertThat(this.<Map<String, Integer>>json("$.counts", "/nodes/" + id("G0032") + "/summary"))
            .isEqualTo(Map.of("SOFTWARE", 1, "TECHNIQUE", 1));
        assertThat(this.<Map<String, Integer>>json("$.counts", "/nodes/" + id("T1486") + "/summary")).isEmpty();
    }

    @Test void search() {
        assertThat(this.<List<String>>json("$[*].name", "/search?q=ransomware")).containsExactly("WannaCry");
        assertThat(this.<List<String>>json("$[*].name", "/search?q=a&type=TACTIC")).containsExactly("Execution", "Impact");
    }

    @Test void longContent() {
        String body = "ăîșț 🔒 ".repeat(10_000);
        assertThat(get("/nodes/" + news("t", "https://x/1", body).getId() + "/content")).isEqualTo(body);
    }

    @Test void newsList() {
        assertThat(this.<List<Object>>json("$", "/news")).isEmpty();
        news("Lazarus Group news", "https://x/1", "b");
        assertThat(this.<List<String>>json("$[0].suggestions[*].name", "/news")).containsExactly("Lazarus Group");
    }

    @Test void notesSurviveReimport() {
        long note = add("/nodes/" + id("G0032") + "/children", Map.of("type", "NOTE", "name", "Notiță 🔒"));
        run("/import/mitre");
        assertThat(this.<List<String>>json("$[*].name", "/tree/groups/" + id("G0032") + "/children")).containsExactly("Notiță 🔒", "WannaCry");
        http.delete().uri("/nodes/" + note).exchange().expectStatus().isNoContent();
        http.get().uri("/nodes/" + note).exchange().expectStatus().isNotFound();
        http.delete().uri("/nodes/" + id("G0032")).exchange().expectStatus().isBadRequest();
    }

    // PostgreSQL nu poate salva caracterul nul
    @Test void rejectsNullCharacter() {
        for (String field : List.of("name", "text", "url")) {
            Map<String, String> node = new HashMap<>(Map.of("type", "NOTE", "name", "x"));
            node.put(field, "a\0b");
            http.post().uri("/nodes/" + id("G0032") + "/children").body(node).exchange().expectStatus().isBadRequest();
        }
    }
}
