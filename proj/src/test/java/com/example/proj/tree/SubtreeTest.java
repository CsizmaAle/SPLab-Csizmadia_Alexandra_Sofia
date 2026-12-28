package com.example.proj.tree;

import com.example.proj.model.Node;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Map;

import static com.example.proj.model.NodeType.*;
import static com.example.proj.tree.TestGraph.node;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("unit")
class SubtreeTest {
    Node lazarus = node(1, GROUP, "Lazarus Group"), mimikatz = node(2, SOFTWARE, "Mimikatz"), wannaCry = node(3, SOFTWARE, "WannaCry"),
        technique = node(4, TECHNIQUE, "Data Encrypted for Impact"), note = node(5, NOTE, "nota");

    TreeNode leaf(Node n) { return new TreeNode(n, List.of()); }

    @Test void subtreeStopsOnCycle() {
        TreeView view = new TestGraph(Map.of(1L, List.of(wannaCry), 3L, List.of(technique), 4L, List.of(lazarus)));
        assertThat(view.subtree(lazarus)).isEqualTo(new TreeNode(lazarus, List.of(
            new TreeNode(wannaCry, List.of(new TreeNode(technique, List.of(leaf(lazarus))))))));
    }

    @Test void sharedNodeIsExpandedOnlyOnce() {
        TreeView view = new TestGraph(Map.of(1L, List.of(mimikatz, wannaCry), 2L, List.of(technique), 3L, List.of(technique), 4L, List.of(note)));
        assertThat(view.subtree(lazarus).children()).containsExactly(
            new TreeNode(mimikatz, List.of(new TreeNode(technique, List.of(leaf(note))))),
            new TreeNode(wannaCry, List.of(leaf(technique))));
    }
}
