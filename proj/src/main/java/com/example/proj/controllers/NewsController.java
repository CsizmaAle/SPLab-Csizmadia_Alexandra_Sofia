package com.example.proj.controllers;

import com.example.proj.commands.RequestTracker;
import com.example.proj.content.ContentProxy;
import com.example.proj.model.*;
import com.example.proj.news.NewsItem;
import com.example.proj.news.NewsScheduler;
import com.example.proj.observers.NewsSubject;
import com.example.proj.observers.SseObserver;
import com.example.proj.persistence.NodeContentRepository;
import com.example.proj.persistence.NodeRepository;
import com.example.proj.persistence.RelationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import static com.example.proj.controllers.Found.found;
import static java.util.stream.Collectors.*;

@RestController
public class NewsController {
    @Autowired private NewsScheduler scheduler;
    @Autowired private RequestTracker tracker;
    @Autowired private NodeRepository nodes;
    @Autowired private RelationRepository relations;
    @Autowired private NodeContentRepository contents;
    @Autowired private NewsSubject subject;

    // statusul se vede la GET /requests/{id}
    @PostMapping("/news/fetch") @ResponseStatus(HttpStatus.ACCEPTED)
    public Map<String, String> fetch() { return Map.of("requestId", tracker.track(scheduler.fetch())); }

    // ultimele 50 de stiri, cele mai noi primele, cu sugestiile lor
    @GetMapping("/news")
    public List<NewsItem> list() {
        List<Node> news = nodes.findTop50BySourceOrderByCreatedAtDesc(Source.FEED);
        Map<Long, List<Node>> suggestions = relations.findByChildren(news.stream().map(Node::getId).toList(), RelationKind.SUGGESTED).stream()
            .collect(groupingBy(r -> r.getChild().getId(), mapping(Relation::getParent, toList())));
        return news.stream().map(n -> new NewsItem(n, suggestions.getOrDefault(n.getId(), List.of()))).toList();
    }

    // ataseaza stirea la nod; a doua oara nu mai creeaza relatia
    @PostMapping("/news/{id}/save/{parentId}") @ResponseStatus(HttpStatus.NO_CONTENT) @Transactional
    public void save(@PathVariable Long id, @PathVariable Long parentId) {
        Node news = found(nodes.findById(id).filter(n -> n.getType() == NodeType.NEWS)), parent = found(nodes.findById(parentId));
        if (!relations.existsByParentIdAndChildIdAndKind(parentId, id, RelationKind.ATTACHED))
            relations.save(new Relation(parent, news, RelationKind.ATTACHED));
    }

    // continutul complet, incarcat la cerere prin ContentProxy
    @GetMapping(value = "/nodes/{id}/content", produces = MediaType.TEXT_PLAIN_VALUE)
    public String content(@PathVariable Long id) {
        try {
            return new ContentProxy(contents, id).body();
        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    // stirile noi, live; cele vechi le ia pagina din GET /news
    @GetMapping("/news/stream")
    public SseEmitter stream() throws IOException {
        SseEmitter emitter = new SseEmitter(0L); // 0 = conexiunea nu expira
        SseObserver o = new SseObserver(emitter);
        subject.attach(o);
        // clientul s-a deconectat: observerul e scos din lista
        emitter.onCompletion(() -> subject.detach(o));
        emitter.onTimeout(() -> subject.detach(o));
        emitter.onError(e -> subject.detach(o));
        emitter.send(SseEmitter.event().comment("ok")); // raspunde imediat, ca pagina sa stie ca e conectata
        return emitter;
    }
}
