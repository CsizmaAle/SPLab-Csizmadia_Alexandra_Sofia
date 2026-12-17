package com.example.proj.regression;

import com.example.proj.HttpTest;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

// baza e la distanta: fiecare query in plus inseamna inca un drum prin retea
@Tag("regresie")
class QueryCountTest extends HttpTest {
    @Autowired EntityManagerFactory emf;

    long queries(String url) {
        Statistics s = emf.unwrap(SessionFactory.class).getStatistics();
        s.setStatisticsEnabled(true);
        s.clear();
        get(url);
        return s.getPrepareStatementCount();
    }

    @Test void summaryDoesNotQueryPerNode() {
        String url = "/nodes/" + id("G0032") + "/summary";
        long before = queries(url);
        for (int i = 0; i < 10; i++) add("/nodes/" + id("G0032") + "/children", Map.of("type", "NOTE", "name", "n" + i));
        assertThat(queries(url)).isEqualTo(before);
    }

    // unul pentru stiri, unul pentru toate sugestiile lor
    @Test void newsUseTwoQueries() {
        for (int i = 0; i < 5; i++) news("Lazarus Group WannaCry " + i, "https://x/" + i, "b");
        assertThat(queries("/news")).isEqualTo(2);
    }
}
