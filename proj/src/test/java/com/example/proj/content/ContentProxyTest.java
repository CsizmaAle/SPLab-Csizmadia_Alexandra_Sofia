package com.example.proj.content;

import com.example.proj.model.NodeContent;
import com.example.proj.persistence.NodeContentRepository;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import java.util.Optional;

import static org.mockito.Mockito.*;

@Tag("unit")
class ContentProxyTest {
    @Test void loadsOnlyOnFirstCall() {
        NodeContentRepository repo = mock(NodeContentRepository.class);
        when(repo.findByNodeId(1L)).thenReturn(Optional.of(mock(NodeContent.class)));
        ContentProxy proxy = new ContentProxy(repo, 1L);
        verifyNoInteractions(repo);
        proxy.body();
        proxy.body();
        verify(repo, times(1)).findByNodeId(1L);
    }
}
