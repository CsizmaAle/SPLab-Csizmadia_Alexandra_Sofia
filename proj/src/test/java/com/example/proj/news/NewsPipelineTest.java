package com.example.proj.news;

import com.example.proj.mitre.MitreImportService;
import com.example.proj.model.*;
import com.example.proj.observers.NewsSubject;
import com.example.proj.observers.Observer;
import com.example.proj.persistence.NodeContentRepository;
import com.example.proj.persistence.NodeRepository;
import com.example.proj.persistence.RelationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest @Transactional
class NewsPipelineTest {
    @Autowired NewsPipeline pipeline;
    @Autowired SaveHandler save;
    @Autowired NodeRepository nodes;
    @Autowired RelationRepository relations;
    @Autowired NodeContentRepository contents;
    @Autowired MitreImportService importer;
    @Autowired NewsSubject subject;

    @BeforeEach void load() { importer.importFrom(getClass().getResourceAsStream("/stix-mini.json")); }
    Article art(String title, String url) { return new Article(title, "", url, Instant.now(), "body"); }
    Node ext(String id) { return nodes.findByExternalId(id).orElseThrow(); }

    @Test void savesNewsWithContent() {
        Node n = pipeline.process(art("Some news", "https://x/0")).orElseThrow();
        assertThat(n.getType()).isEqualTo(NodeType.NEWS);
        assertThat(n.getSource()).isEqualTo(Source.FEED);
        assertThat(contents.findByNodeId(n.getId())).get().extracting(NodeContent::getBody).isEqualTo("body");
    }

    @Test void saveHandlerCopiesFieldsSuggestsMatchesAndNotifies() {
        Instant published = Instant.parse("2026-11-25T10:30:00Z");
        NewsContext c = new NewsContext(new Article("Titlu", "rezumat", "https://x/s", published, "corp"));
        c.tag = "malware";
        c.matches.addAll(List.of(ext("G0032"), ext("S0366")));
        List<Node> notified = new ArrayList<>();
        Observer o = notified::add;
        subject.attach(o);
        save.handle(c);
        subject.detach(o);
        assertThat(notified).containsExactly(c.saved);
        assertThat(c.saved).extracting(Node::getName, Node::getText, Node::getUrl, Node::getTag, Node::getCreatedAt)
            .containsExactly("Titlu", "rezumat", "https://x/s", "malware", published);
        assertThat(relations.findByChildIdAndKind(c.saved.getId(), RelationKind.SUGGESTED))
            .extracting(r -> r.getParent().getExternalId()).containsExactlyInAnyOrder("G0032", "S0366");
    }

    @Test void longTitleIsCutAndLongUrlIsSkipped() {
        assertThat(pipeline.process(art("t".repeat(300), "https://x/long-title")).orElseThrow().getName()).hasSize(255);
        assertThat(pipeline.process(art("url lung", "https://x/" + "u".repeat(300)))).isEmpty();
    }

    @Test void skipsDuplicates() {
        assertThat(pipeline.process(art("a", "https://x/1"))).isPresent();
        long count = nodes.count();
        assertThat(pipeline.process(art("a again", "https://x/1"))).isEmpty();
        assertThat(nodes.count()).isEqualTo(count);
    }

    @Test void suggestsMatchingNodes() {
        Node n = pipeline.process(art("Lazarus Group ransomware attack", "https://x/3")).orElseThrow();
        assertThat(relations.findByChildIdAndKind(n.getId(), RelationKind.SUGGESTED))
            .extracting(r -> r.getParent().getName()).containsExactly("Lazarus Group");
    }
}
