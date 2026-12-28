package com.example.proj.news;

import com.example.proj.persistence.NodeRepository;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Instant;

import static org.mockito.Mockito.*;

@Tag("unit") @ExtendWith(MockitoExtension.class)
class DuplicateHandlerTest {
    @Mock NodeRepository nodes;
    @Mock NewsHandler next;
    @InjectMocks DuplicateHandler handler;

    @ParameterizedTest @CsvSource({"true, 0", "false, 1"})
    void stopsOnlyOnKnownUrl(boolean known, int calls) {
        when(nodes.existsByUrl("https://x/1")).thenReturn(known);
        NewsContext c = new NewsContext(new Article("t", "", "https://x/1", Instant.now(), ""));
        handler.setNext(next);
        handler.handle(c);
        verify(next, times(calls)).handle(c);
    }
}
