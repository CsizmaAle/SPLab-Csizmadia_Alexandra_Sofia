package com.example.proj.tree;

import com.example.proj.model.Node;
import com.example.proj.model.NodeType;
import com.example.proj.model.RelationKind;
import com.example.proj.persistence.NodeRepository;
import com.example.proj.persistence.RelationRepository;
import com.example.proj.persistence.RelationRepository.ChildOf;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import static java.util.stream.Collectors.*;

abstract class RelationView implements TreeView {
    @Autowired private NodeRepository nodes;
    @Autowired private RelationRepository relations;
    private final NodeType rootType;
    private final List<RelationKind> kinds;

    RelationView(NodeType rootType, RelationKind... kinds) {
        this.rootType = rootType;
        this.kinds = List.of(kinds);
    }

    @Override public List<Node> roots() { return nodes.findByTypeOrderByName(rootType); }
    @Override public List<Node> children(Node parent) { return relations.findChildren(parent.getId(), kinds); }
    @Override public Map<Long, List<Node>> childrenOf(Collection<Long> parentIds) {
        return relations.findChildrenOf(parentIds, kinds).stream().collect(groupingBy(ChildOf::parentId, mapping(ChildOf::child, toList())));
    }
}
