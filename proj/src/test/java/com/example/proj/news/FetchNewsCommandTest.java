package com.example.proj.news;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest @Transactional
class FetchNewsCommandTest {
    @Autowired NewsPipeline pipeline;

    @Test void brokenFeedDoesNotStopOthers() {
        NewsSource broken = () -> { throw new RuntimeException("down"); };
        NewsSource ok = new RssNewsSource(getClass().getResource("/rss-mini.xml").toString());
        assertThat(new FetchNewsCommand(List.of(broken, ok), pipeline).execute()).isEqualTo(2);
    }
}
