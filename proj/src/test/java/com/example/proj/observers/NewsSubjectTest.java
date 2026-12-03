package com.example.proj.observers;

import com.example.proj.model.Node;
import com.example.proj.news.Article;
import com.example.proj.news.NewsPipeline;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest @Transactional
class NewsSubjectTest {
    @Autowired NewsSubject subject;
    @Autowired NewsPipeline pipeline;

    @Test void notifiesOnSaveAndDropsBrokenObservers() {
        List<Node> got = new ArrayList<>();
        Observer ok = got::add;
        Observer broken = n -> { throw new RuntimeException("closed"); };
        subject.attach(ok); subject.attach(broken);

        pipeline.process(new Article("t1", "", "https://x/1", Instant.now(), ""));
        pipeline.process(new Article("t2", "", "https://x/2", Instant.now(), ""));

        assertThat(got).extracting(Node::getName).containsExactly("t1", "t2");
        subject.detach(ok);
    }
}
