package com.example.proj.tree;

import com.example.proj.model.*;
import org.springframework.test.util.ReflectionTestUtils;
import java.util.*;

import static java.util.stream.Collectors.toMap;

// vedere cu graful in memorie, pt teste fara baza: id parinte -> copii
public record TestGraph(Map<Long, List<Node>> links) implements TreeView {
    public static Node node(long id, NodeType type, String name) {
        Node n = new Node(type, name, Source.CUSTOM);
        ReflectionTestUtils.setField(n, "id", id);
        return n;
    }

    @Override public List<Node> roots() { throw new UnsupportedOperationException(); }
    @Override public List<Node> children(Node parent) { return links.getOrDefault(parent.getId(), List.of()); }
    @Override public Map<Long, List<Node>> childrenOf(Collection<Long> parentIds) {
        return parentIds.stream().filter(links::containsKey).collect(toMap(id -> id, links::get));
    }
}
