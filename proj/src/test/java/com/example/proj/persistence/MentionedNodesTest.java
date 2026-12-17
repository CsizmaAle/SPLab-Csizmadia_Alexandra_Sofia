package com.example.proj.persistence;

import com.example.proj.model.Node;
import com.example.proj.model.NodeType;
import com.example.proj.model.Source;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

import static com.example.proj.model.NodeType.*;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest @Transactional
class MentionedNodesTest {
    @Autowired NodeRepository nodes;

    void save(NodeType type, String name) { nodes.save(new Node(type, name, Source.MITRE)); }

    @Test void findsOnlyNamesFromTextOfGivenTypes() {
        save(GROUP, "Lazarus Group");
        save(SOFTWARE, "WannaCry");
        save(TECHNIQUE, "PowerShell");
        assertThat(nodes.findMentioned("Lazarus Group uses PowerShell", List.of(GROUP, SOFTWARE)))
            .extracting(Node::getName).containsExactly("Lazarus Group");
    }
}
