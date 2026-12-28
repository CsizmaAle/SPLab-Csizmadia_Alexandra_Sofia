package com.example.proj.validation;

import com.example.proj.HttpTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

// cerintele din idee_proiect.txt, verificate prin API ca un utilizator: doar cu id-urile din raspunsuri
@Tag("validare")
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
}
