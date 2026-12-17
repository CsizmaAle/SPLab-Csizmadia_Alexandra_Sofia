package com.example.proj.model;

import jakarta.persistence.*;
import org.hibernate.Length;

@Entity
public class NodeContent {
    @Id @GeneratedValue
    private Long id;
    @OneToOne
    private Node node;
    @Column(length = Length.LONG32) // nu @Lob: PostgreSQL l-ar citi doar in tranzactie
    private String body;

    protected NodeContent() {}

    public NodeContent(Node node, String body) {
        this.node = node;
        this.body = body;
    }

    public Long getId() { return id; }
    public Node getNode() { return node; }
    public String getBody() { return body; }
}
