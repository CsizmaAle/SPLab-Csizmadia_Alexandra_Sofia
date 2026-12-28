package com.example.proj.news;

import com.example.proj.model.Node;
import com.example.proj.model.Source;
import com.example.proj.persistence.NodeRepository;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Instant;
import java.util.List;
import java.util.stream.Stream;

import static com.example.proj.model.NodeType.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@Tag("unit") @ExtendWith(MockitoExtension.class)
class MatchHandlerTest {
    @Mock NodeRepository nodes;
    @InjectMocks MatchHandler handler;

    // baza simulata intoarce mereu toate numele, deci aici se verifica doar regulile din handler
    List<String> matches(String title, String summary) {
        when(nodes.findMentioned(title + " " + summary, List.of(GROUP, SOFTWARE))).thenReturn(
            Stream.of("Ping", "Net", "WannaCry", "LAPSUS$", "Lazarus Group").map(n -> new Node(SOFTWARE, n, Source.MITRE)).toList());
        NewsContext c = new NewsContext(new Article(title, summary, "https://x/1", Instant.now(), ""));
        handler.handle(c);
        return c.matches.stream().map(Node::getName).toList();
    }

    @Test void matchRules() {
        assertThat(matches("Ping sweep, then WannaCry", "")).containsExactly("Ping", "WannaCry");
        assertThat(matches("Quiet title", "Lazarus Group again")).containsExactly("Lazarus Group");
        assertThat(matches("lazarus group and wannacry", "")).isEmpty();
        assertThat(matches("LAPSUS$ leaks code", "")).containsExactly("LAPSUS$");
        assertThat(matches("Net income grows", "")).isEmpty(); // sub 4 caractere
    }

    @Test void matchesWholeWordsOnly() {
        assertThat(matches("Pinging servers with new tricks", "")).isEmpty();
        assertThat(matches("ReWannaCry clone spotted", "")).isEmpty(); // lipit in stanga
    }
}
