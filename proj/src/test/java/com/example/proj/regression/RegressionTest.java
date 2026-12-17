package com.example.proj.regression;

import com.example.proj.HttpTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

// raspunsurile API-ului, care trebuie sa ramana la fel dupa mutarea bazei de date
@Tag("regresie")
class RegressionTest extends HttpTest {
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
}
