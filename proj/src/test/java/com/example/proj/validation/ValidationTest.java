package com.example.proj.validation;

import com.example.proj.HttpTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.springframework.test.context.TestPropertySource;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse.BodyHandlers;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

// cerintele din idee_proiect.txt, verificate prin API ca un utilizator: doar cu id-urile din raspunsuri
@Tag("validare")
@TestPropertySource(properties = {"news.feeds=classpath:rss-mini.xml", "news.initial-delay-ms=3600000",
    "server.shutdown=immediate", "spring.jpa.properties.hibernate.default_schema=validare"})
class ValidationTest extends HttpTest {
    // id-ul nodului cu numele dat dintr-o lista
    long find(String name, String url) {
        List<Number> ids = json("$[?(@.name == '" + name + "')].id", url);
        assertThat(ids).as(name + " in " + url).hasSize(1);
        return ids.getFirst().longValue();
    }

    String children(String view, long id) { return "/tree/" + view + "/" + id + "/children"; }
    long lazarus() { return find("Lazarus Group", "/tree/groups"); }
    long addToLazarus(Map<String, ?> node) { return add("/nodes/" + lazarus() + "/children", node); }
    long techniqueInGroups() { return find("Data Encrypted for Impact", children("groups", find("WannaCry", children("groups", lazarus())))); }

    @Test @DisplayName("Navighez Grupare -> Software -> Tehnica")
    void browseGroupsDownToTechnique() {
        assertThat(this.<String>json("$.type", "/nodes/" + techniqueInGroups())).isEqualTo("TECHNIQUE");
    }

    @Test @DisplayName("Aceeasi tehnica apare si in vederea pe tactici")
    void sameTechniqueInTacticsView() {
        assertThat(find("Data Encrypted for Impact", children("tactics", find("Impact", "/tree/tactics")))).isEqualTo(techniqueInGroups());
    }

    @Test @DisplayName("Notita si impactul adaugate apar in arbore si in summary")
    void notesAndImpactAppearInSummary() {
        addToLazarus(Map.of("type", "NOTE", "name", "De citit"));
        addToLazarus(Map.of("type", "IMPACT", "name", "Pagube", "value", 4e9));
        assertThat(this.<List<String>>json("$[*].name", children("groups", lazarus()))).containsExactlyInAnyOrder("De citit", "Pagube", "WannaCry");
        String summary = "/nodes/" + lazarus() + "/summary";
        assertThat(this.<Map<String, Integer>>json("$.counts", summary)).containsEntry("NOTE", 1).containsEntry("IMPACT", 1);
        assertThat(this.<Double>json("$.impactTotal", summary)).isEqualTo(4e9);
    }

    @Test @DisplayName("Search gaseste un cuvant din notita mea")
    void searchFindsMyNote() {
        long note = addToLazarus(Map.of("type", "NOTE", "name", "De citit", "text", "cum a fost oprit: kill switch"));
        assertThat(find("De citit", "/search?q=KILL")).isEqualTo(note);
    }

    @Test @DisplayName("Datele MITRE nu se pot sterge, notitele mele da")
    void mitreDataIsProtected() {
        long note = addToLazarus(Map.of("type", "NOTE", "name", "De citit"));
        http.delete().uri("/nodes/" + lazarus()).exchange().expectStatus().isBadRequest();
        http.delete().uri("/nodes/" + note).exchange().expectStatus().isNoContent();
        assertThat(this.<List<String>>json("$[*].name", children("groups", lazarus()))).containsExactly("WannaCry");
    }

    @Test @DisplayName("Notitele mele raman dupa un nou import MITRE")
    void reimportKeepsMyNotes() {
        long note = addToLazarus(Map.of("type", "NOTE", "name", "De citit"));
        run("/import/mitre");
        assertThat(find("De citit", children("groups", lazarus()))).isEqualTo(note);
    }

    @Test @DisplayName("O stire despre Lazarus are sugestia Lazarus; salvata acolo, apare in summary")
    void savedNewsAppearsInSummary() {
        run("/news/fetch");
        String title = "Lazarus Group hits crypto exchange";
        assertThat(this.<List<String>>json("$[?(@.news.name == '" + title + "')].suggestions[*].name", "/news")).containsExactly("Lazarus Group");
        long news = this.<List<Number>>json("$[?(@.news.name == '" + title + "')].news.id", "/news").getFirst().longValue();
        http.post().uri("/news/" + news + "/save/" + lazarus()).exchange().expectStatus().isNoContent();
        assertThat(find(title, children("groups", lazarus()))).isEqualTo(news);
        assertThat(this.<Integer>json("$.counts.NEWS", "/nodes/" + lazarus() + "/summary")).isEqualTo(1);
    }

    @Test @Timeout(20) @DisplayName("Stirile noi ajung live, fara refresh")
    void newsArrivesLive() throws Exception {
        HttpClient c = HttpClient.newHttpClient();
        try {
            var lines = c.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/news/stream")).build(), BodyHandlers.ofLines()).body();
            run("/news/fetch");
            assertThat(lines.anyMatch(l -> l.contains("Lazarus Group hits"))).isTrue();
        } finally { c.shutdownNow(); }
    }
}
