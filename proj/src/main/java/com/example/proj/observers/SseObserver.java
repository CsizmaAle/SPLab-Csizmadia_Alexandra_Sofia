package com.example.proj.observers;

import com.example.proj.model.Node;
import org.springframework.http.MediaType;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import java.io.IOException;
import java.io.UncheckedIOException;

// trimite stirea ca JSON catre browser prin Server-Sent Events
public record SseObserver(SseEmitter emitter) implements Observer {
    @Override
    public void update(Node news) {
        try {
            emitter.send(news, MediaType.APPLICATION_JSON);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
