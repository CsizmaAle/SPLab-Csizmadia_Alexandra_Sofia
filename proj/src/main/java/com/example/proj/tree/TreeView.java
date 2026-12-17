package com.example.proj.tree;

import com.example.proj.model.Node;
import java.util.*;

import static java.util.stream.Collectors.toSet;

public interface TreeView {
    List<Node> roots();
    List<Node> children(Node parent);
    // copiii mai multor noduri deodata; parintii fara copii lipsesc din rezultat
    Map<Long, List<Node>> childrenOf(Collection<Long> parentIds);

    // citeste graful pe niveluri (un query pe nivel), apoi construieste arborele in memorie
    default TreeNode subtree(Node root) {
        Map<Long, List<Node>> known = new HashMap<>();
        for (Set<Long> level = Set.of(root.getId()); !level.isEmpty(); ) {
            Map<Long, List<Node>> found = childrenOf(level);
            level.forEach(id -> known.put(id, found.getOrDefault(id, List.of())));
            level = found.values().stream().flatMap(List::stream).map(Node::getId).filter(id -> !known.containsKey(id)).collect(toSet());
        }
        return subtree(root, known, new HashSet<>());
    }

    // un nod deja vizitat apare ca frunza
    private static TreeNode subtree(Node n, Map<Long, List<Node>> known, Set<Long> visited) {
        return new TreeNode(n, visited.add(n.getId()) ? known.get(n.getId()).stream().map(c -> subtree(c, known, visited)).toList() : List.of());
    }
}
