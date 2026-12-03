package com.example.proj.news;

import com.example.proj.model.Node;
import java.util.List;

// o stire din lista, cu nodurile sugerate pentru ea
public record NewsItem(Node news, List<Node> suggestions) {}
