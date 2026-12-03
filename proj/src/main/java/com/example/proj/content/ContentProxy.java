package com.example.proj.content;

import com.example.proj.persistence.NodeContentRepository;

// Proxy: RealContent se creeaza abia la primul body(), apoi e refolosit
public class ContentProxy implements Content {
    private final NodeContentRepository repo;
    private final Long nodeId;
    private RealContent real;

    public ContentProxy(NodeContentRepository repo, Long nodeId) {
        this.repo = repo;
        this.nodeId = nodeId;
    }

    @Override
    public String body() {
        if (real == null) real = new RealContent(repo, nodeId);
        return real.body();
    }
}
