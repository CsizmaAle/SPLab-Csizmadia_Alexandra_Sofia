package com.example.proj.summary;

import com.example.proj.model.Node;
import com.example.proj.model.NodeType;
import com.example.proj.tree.TestGraph;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Map;

import static com.example.proj.model.NodeType.*;
import static com.example.proj.tree.TestGraph.node;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("unit")
class SummaryVisitorTest {
    Node lazarus = node(1, GROUP, "Lazarus Group"), mimikatz = node(2, SOFTWARE, "Mimikatz"), wannaCry = node(3, SOFTWARE, "WannaCry"),
        technique = node(4, TECHNIQUE, "Data Encrypted for Impact");

    Node valued(long id, NodeType type, Double value) {
        Node n = node(id, type, "Pagube");
        n.setValue(value);
        return n;
    }

    Summary summary(Map<Long, List<Node>> links) {
        SummaryVisitor v = new SummaryVisitor();
        new TestGraph(links).subtree(lazarus).accept(v);
        return v.result();
    }

    @Test void countsUniqueNodesAndImpact() { // aceeasi tehnica, 2 software
        assertThat(summary(Map.of(1L, List.of(mimikatz, wannaCry), 2L, List.of(technique), 3L, List.of(technique, valued(5, IMPACT, 4e9)))))
            .isEqualTo(new Summary(1L, "Lazarus Group", Map.of(SOFTWARE, 2L, TECHNIQUE, 1L, IMPACT, 1L), 4e9));
    }

    @Test void rootSeenAgainInCycleIsNotCounted() {
        assertThat(summary(Map.of(1L, List.of(wannaCry), 3L, List.of(technique), 4L, List.of(lazarus))).counts())
            .isEqualTo(Map.of(SOFTWARE, 1L, TECHNIQUE, 1L));
    }

    @Test void impactTotalSumsOnlyImpactValues() {
        Summary s = summary(Map.of(
            1L, List.of(wannaCry, valued(5, IMPACT, 1.5), valued(6, NOTE, 7.0)), // valoare pe alt tip: nu intra in total
            3L, List.of(valued(7, IMPACT, null), valued(8, IMPACT, 2.0)))); // null se numara, dar nu adauga nimic
        assertThat(s.counts()).containsEntry(IMPACT, 3L).containsEntry(NOTE, 1L);
        assertThat(s.impactTotal()).isEqualTo(3.5);
    }
}
