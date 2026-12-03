package com.example.proj.observers;

import com.example.proj.model.Node;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

// anunta observerii la fiecare stire noua
@Component
public class NewsSubject implements Subject {
    private final List<Observer> observers = new CopyOnWriteArrayList<>();

    @Override
    public void attach(Observer o) { observers.add(o); }

    @Override
    public void detach(Observer o) { observers.remove(o); }

    // un observer care arunca exceptie (ex. conexiune inchisa) e scos din lista
    @Override
    public void notifyObservers(Node news) {
        observers.forEach(o -> {
            try {
                o.update(news);
            } catch (RuntimeException e) {
                observers.remove(o);
            }
        });
    }
}
