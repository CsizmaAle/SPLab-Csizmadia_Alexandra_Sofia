package com.example.proj.content;

import com.example.proj.persistence.NodeContentRepository;

// citeste continutul din DB chiar la creare; fara continut -> NoSuchElementException
public class RealContent implements Content {
    private final String body;

    public RealContent(NodeContentRepository repo, Long nodeId) { body = repo.findByNodeId(nodeId).orElseThrow().getBody(); }

    @Override
    public String body() { return body; }
}
