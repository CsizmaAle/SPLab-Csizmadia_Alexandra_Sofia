package com.example.proj.observers;

import com.example.proj.model.Node;
import com.example.proj.model.NodeType;
import com.example.proj.model.Source;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@Tag("unit")
class NewsSubjectTest {
    @Test void notifiesAllAndDropsBrokenObservers() {
        NewsSubject subject = new NewsSubject();
        Observer broken = mock(Observer.class), ok = mock(Observer.class);
        doThrow(new RuntimeException("closed")).when(broken).update(any());
        subject.attach(broken); subject.attach(ok);

        Node first = new Node(NodeType.NEWS, "t1", Source.FEED), second = new Node(NodeType.NEWS, "t2", Source.FEED);
        subject.notifyObservers(first);
        subject.notifyObservers(second);

        verify(ok).update(first);
        verify(ok).update(second);
        verify(broken, times(1)).update(any()); // scos din lista dupa prima eroare
    }
}
